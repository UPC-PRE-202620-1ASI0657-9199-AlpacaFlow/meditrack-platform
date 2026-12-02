package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.notifications.infrastructure.persistence.jpa.repositories.NotificationRepository;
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

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions of notifications.feature (US39, US24, US28) that only involve
 * the Notification Service. Scenarios tagged @integration are not run here.
 */
public class NotificationSteps {

    private static final String NOTIFICATIONS = "/api/v1/notifications";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private NotificationRepository notificationRepository;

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

    @Given("I am not authenticated")
    public void iAmNotAuthenticated() {
        token = null;
    }

    @Given("the device {long} exists in the devices service")
    public void theDeviceExistsInTheDevicesService(long deviceId) {
        // The Notification Service only stores the device id; it never calls the Devices Service.
    }

    @Given("the device {long} has {int} notifications")
    public void theDeviceHasNotifications(long deviceId, int count) throws InterruptedException {
        for (long alertId = 1; alertId <= count; alertId++) {
            createNotification(alertId, deviceId);
            Thread.sleep(20); // distinct sentAt, so the order is observable
        }
    }

    @Given("a notification with id {long} and status {string}")
    public void aNotificationWithIdAndStatus(long notificationId, String status) {
        var notification = json(createNotification(1L, 1L), Map.class);
        assertThat(notification.get("id")).isEqualTo((int) notificationId);
        assertThat(notification.get("status")).isEqualTo(status);
    }

    @Given("the alert {long} already has a notification")
    public void theAlertAlreadyHasANotification(long alertId) {
        createNotification(alertId, 1L);
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String path) {
        response = send(HttpMethod.GET, path, null);
    }

    @When("I send a PATCH request to {string}")
    public void iSendAPatchRequest(String path) {
        response = send(HttpMethod.PATCH, path, null);
    }

    @When("the monitoring service sends the alert {long} again to {string}")
    public void theMonitoringServiceSendsTheAlertAgain(long alertId, String path) {
        response = send(HttpMethod.POST, path, notificationBody(alertId, 1L));
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("the response should contain {int} notifications ordered from newest to oldest")
    public void theResponseShouldContainNotificationsOrderedFromNewestToOldest(int count) {
        var notifications = json(response, List.class);
        assertThat(notifications).hasSize(count);
        var sentAt = notifications.stream().map(n -> (String) ((Map<?, ?>) n).get("sentAt")).toList();
        assertThat(sentAt).isSortedAccordingTo(java.util.Comparator.reverseOrder());
        assertThat(((Map<?, ?>) notifications.getFirst()).get("alertId")).isEqualTo(count);
    }

    @Then("the notification status should be {string}")
    public void theNotificationStatusShouldBe(String status) {
        assertThat(json(response, Map.class).get("status")).isEqualTo(status);
    }

    @Then("the read date should be registered")
    public void theReadDateShouldBeRegistered() {
        assertThat(json(response, Map.class).get("readAt")).isNotNull();
    }

    @Then("there should still be only one notification for the alert {long}")
    public void thereShouldStillBeOnlyOneNotificationForTheAlert(long alertId) {
        var notifications = json(send(HttpMethod.GET, NOTIFICATIONS, null), List.class);
        assertThat(notifications.stream().filter(n -> ((Number) ((Map<?, ?>) n).get("alertId")).longValue() == alertId))
                .hasSize(1);
        assertThat(notificationRepository.count()).isEqualTo(1);
    }

    private ResponseEntity<String> createNotification(long alertId, long deviceId) {
        var created = send(HttpMethod.POST, NOTIFICATIONS, notificationBody(alertId, deviceId));
        assertThat(created.getStatusCode().value()).isEqualTo(201);
        return created;
    }

    private Map<String, Object> notificationBody(long alertId, long deviceId) {
        return Map.of("alertId", alertId, "deviceId", deviceId, "severity", "DANGER",
                "message", "Abnormal heart rate recorded: 145 bpm");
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
