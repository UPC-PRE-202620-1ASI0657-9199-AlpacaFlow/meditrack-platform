package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.devices.domain.model.aggregates.Device;
import com.alpacaflow.meditrackplatform.devices.infrastructure.persistence.jpa.repositories.DeviceRepository;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions of devices.feature (TS17, TS18, TS19).
 */
public class DevicesSteps {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private DeviceRepository deviceRepository;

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

    @Given("there are registered devices")
    public void thereAreRegisteredDevices() {
        deviceRepository.save(new Device("MediTrack Patch v1", 1L));
        deviceRepository.save(new Device("MediTrack Patch v1", 2L));
    }

    @Given("the device {long} exists")
    public void theDeviceExists(long deviceId) {
        var device = deviceRepository.save(new Device("MediTrack Patch v1", 1L));
        assertThat(device.getId()).isEqualTo(deviceId);
    }

    @Given("the device {long} does not exist")
    public void theDeviceDoesNotExist(long deviceId) {
        assertThat(deviceRepository.existsById(deviceId)).isFalse();
    }

    @When("I send a POST request to {string} with a model and a holder id")
    public void iRegisterADevice(String path) {
        response = send(HttpMethod.POST, path, Map.of("model", "MediTrack Patch v1", "holderId", 1));
    }

    @When("I send a POST request to {string} without a holder id")
    public void iRegisterADeviceWithoutHolder(String path) {
        var body = new HashMap<String, Object>();
        body.put("model", "MediTrack Patch v1");
        body.put("holderId", null);
        response = send(HttpMethod.POST, path, body);
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String path) {
        response = send(HttpMethod.GET, path, null);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("the response should contain the new device id")
    public void theResponseShouldContainTheNewDeviceId() {
        var device = json(Map.class);
        assertThat(device.get("id")).isNotNull();
        assertThat(device.get("status")).isEqualTo("ACTIVE");
        assertThat(deviceRepository.count()).isEqualTo(1);
    }

    @Then("the response should contain a list of devices")
    public void theResponseShouldContainAListOfDevices() {
        assertThat(json(List.class)).hasSize(2);
    }

    private ResponseEntity<String> send(HttpMethod method, String path, Object body) {
        var headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    private <T> T json(Class<T> type) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(response.getBody(), type);
        } catch (Exception e) {
            throw new AssertionError("Response is not valid JSON: " + response.getBody(), e);
        }
    }
}
