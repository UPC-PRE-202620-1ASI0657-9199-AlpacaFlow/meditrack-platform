package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.monitoring.application.internal.outboundservices.acl.ExternalDeviceService;
import com.alpacaflow.meditrackplatform.monitoring.application.internal.outboundservices.acl.ExternalNotificationService;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.aggregates.Alert;
import com.alpacaflow.meditrackplatform.monitoring.infrastructure.persistence.jpa.repositories.AlertRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Step definitions of monitoring.feature (TS23, TS24, US39).
 */
public class MonitoringSteps {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private ExternalDeviceService externalDeviceService;

    @Autowired
    private ExternalNotificationService externalNotificationService;

    @Autowired
    private DatabaseCleaner databaseCleaner;

    @Autowired
    private TestTokens testTokens;

    private String token;
    private ResponseEntity<String> response;

    @Before
    public void cleanDatabase() {
        databaseCleaner.clean();
    }

    @Given("I am authenticated with a valid JWT token")
    public void iAmAuthenticatedWithAValidJwtToken() {
        token = testTokens.validToken();
    }

    @Given("the device {long} exists in the devices service")
    public void theDeviceExistsInTheDevicesService(long deviceId) {
        when(externalDeviceService.existsDeviceById(deviceId)).thenReturn(true);
    }

    @Given("the device {long} does not exist in the devices service")
    public void theDeviceDoesNotExistInTheDevicesService(long deviceId) {
        when(externalDeviceService.existsDeviceById(deviceId)).thenReturn(false);
    }

    @Given("the device {long} has heart rate measurements")
    public void theDeviceHasHeartRateMeasurements(long deviceId) {
        registerHeartRate(deviceId, 78);
        registerHeartRate(deviceId, 82);
    }

    @Given("the device {long} has an alert")
    public void theDeviceHasAnAlert(long deviceId) {
        registerHeartRate(deviceId, 145);
    }

    @Given("the notification service is not available")
    public void theNotificationServiceIsNotAvailable() {
        // services.notifications.url points to a port where nothing listens (application-test.properties)
        var probe = new Alert(1L, 145, "HEART_RATE");
        ReflectionTestUtils.setField(probe, "id", 999L);
        assertThat(externalNotificationService.notifyAlert(probe)).isFalse();
    }

    @When("I send a POST request to {string} with {int} bpm")
    public void iRegisterAHeartRate(String path, int bpm) {
        response = send(HttpMethod.POST, path, Map.of("bpm", bpm));
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String path) {
        response = send(HttpMethod.GET, path, null);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("no alert should be created")
    public void noAlertShouldBeCreated() {
        assertThat(alertRepository.count()).isZero();
        verify(externalNotificationService, never()).notifyAlert(any());
    }

    @Then("a new alert should appear in {string}")
    public void aNewAlertShouldAppearIn(String path) {
        var alerts = json(send(HttpMethod.GET, path, null), List.class);
        assertThat(alerts).hasSize(1);
        var alert = (Map<?, ?>) alerts.getFirst();
        assertThat(alert.get("deviceId")).isEqualTo(1);
        assertThat(alert.get("alertType")).isEqualTo("DANGER");
        assertThat(alert.get("message")).isEqualTo("Abnormal heart rate recorded: 145 bpm");
    }

    @Then("the alert should be sent to the notification service")
    public void theAlertShouldBeSentToTheNotificationService() {
        var savedAlert = alertRepository.findAll().getFirst();
        verify(externalNotificationService).notifyAlert(argThat(alert ->
                alert.getId().equals(savedAlert.getId()) && alert.getDeviceId().equals(1L)));
    }

    @Then("the response should contain only the alerts of the device {long}")
    public void theResponseShouldContainOnlyTheAlertsOfTheDevice(long deviceId) {
        var alerts = json(response, List.class);
        assertThat(alerts).hasSize(1);
        assertThat(((Map<?, ?>) alerts.getFirst()).get("deviceId")).isEqualTo((int) deviceId);
    }

    @Then("the response should contain a list of measurements")
    public void theResponseShouldContainAListOfMeasurements() {
        var measurements = json(response, List.class);
        assertThat(measurements).hasSize(2);
        assertThat(((Map<?, ?>) measurements.getFirst()).get("bpm")).isEqualTo(78);
    }

    private void registerHeartRate(long deviceId, int bpm) {
        var created = send(HttpMethod.POST, "/api/v1/devices/%d/measurements/heart-rate".formatted(deviceId), Map.of("bpm", bpm));
        assertThat(created.getStatusCode().value()).isEqualTo(201);
    }

    private ResponseEntity<String> send(HttpMethod method, String path, Object body) {
        var headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    private <T> T json(ResponseEntity<String> source, Class<T> type) {
        try {
            return new ObjectMapper().readValue(source.getBody(), type);
        } catch (Exception e) {
            throw new AssertionError("Response is not valid JSON: " + source.getBody(), e);
        }
    }
}
