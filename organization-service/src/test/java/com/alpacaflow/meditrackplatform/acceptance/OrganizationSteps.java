package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.organization.domain.model.aggregates.Admin;
import com.alpacaflow.meditrackplatform.organization.domain.model.aggregates.Organization;
import com.alpacaflow.meditrackplatform.organization.domain.model.aggregates.SeniorCitizen;
import com.alpacaflow.meditrackplatform.organization.infrastructure.persistence.jpa.repositories.AdminRepository;
import com.alpacaflow.meditrackplatform.organization.infrastructure.persistence.jpa.repositories.OrganizationRepository;
import com.alpacaflow.meditrackplatform.organization.infrastructure.persistence.jpa.repositories.SeniorCitizenRepository;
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

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions of organizations.feature (TS1, TS3, TS11).
 */
public class OrganizationSteps {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private SeniorCitizenRepository seniorCitizenRepository;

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

    @Given("the organization {long} has registered admins")
    public void theOrganizationHasRegisteredAdmins(long organizationId) {
        var organization = organization(organizationId);
        adminRepository.save(new Admin(organization, 10L, "Ana", "Torres"));
        adminRepository.save(new Admin(organization, 11L, "Jorge", "Ramos"));
    }

    @Given("the organization {long} has registered senior citizens")
    public void theOrganizationHasRegisteredSeniorCitizens(long organizationId) {
        var organization = organization(organizationId);
        seniorCitizenRepository.save(seniorCitizen(organization, "Rosa", 1L));
        seniorCitizenRepository.save(seniorCitizen(organization, "Carlos", 2L));
    }

    @Given("the organization {long} has no senior citizens")
    public void theOrganizationHasNoSeniorCitizens(long organizationId) {
        // Another organization has senior citizens, so the filter by organization is really checked
        var other = organization(organizationId - 1);
        seniorCitizenRepository.save(seniorCitizen(other, "Rosa", 1L));
        organization(organizationId);
    }

    @When("I send a POST request to {string} with a name and a type")
    public void iRegisterAnOrganization(String path) {
        response = send(HttpMethod.POST, path, Map.of("name", "Clínica San Pablo", "type", "clinic"));
    }

    @When("I send a POST request to {string} without a name")
    public void iRegisterAnOrganizationWithoutName(String path) {
        response = send(HttpMethod.POST, path, Map.of("type", "clinic"));
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String path) {
        response = send(HttpMethod.GET, path, null);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("the response should contain the new organization id")
    public void theResponseShouldContainTheNewOrganizationId() {
        var organization = json(Map.class);
        assertThat(organization.get("id")).isNotNull();
        assertThat(organization.get("name")).isEqualTo("Clínica San Pablo");
        assertThat(organizationRepository.count()).isEqualTo(1);
    }

    @Then("the response should contain a list of admins")
    public void theResponseShouldContainAListOfAdmins() {
        assertThat(json(List.class)).hasSize(2);
    }

    @Then("the response should contain a list of senior citizens")
    public void theResponseShouldContainAListOfSeniorCitizens() {
        assertThat(json(List.class)).hasSize(2);
    }

    @Then("the response should be an empty list")
    public void theResponseShouldBeAnEmptyList() {
        assertThat(json(List.class)).isEmpty();
    }

    private Organization organization(long expectedId) {
        var organization = organizationRepository.save(new Organization("Organization " + expectedId, "clinic"));
        assertThat(organization.getId()).isEqualTo(expectedId);
        return organization;
    }

    private SeniorCitizen seniorCitizen(Organization organization, String firstName, Long deviceId) {
        return new SeniorCitizen(organization, firstName, "Quispe", new Date(-788918400000L), "female",
                58.5, "0812345" + deviceId, 1.55, "https://example.com/photo.png", deviceId);
    }

    private ResponseEntity<String> send(HttpMethod method, String path, Object body) {
        var headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    private <T> T json(Class<T> type) {
        try {
            return new ObjectMapper().readValue(response.getBody(), type);
        } catch (Exception e) {
            throw new AssertionError("Response is not valid JSON: " + response.getBody(), e);
        }
    }
}
