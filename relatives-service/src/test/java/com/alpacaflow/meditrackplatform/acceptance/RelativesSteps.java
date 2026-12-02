package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.relatives.application.internal.outboundservices.acl.ExternalOrganizationService;
import com.alpacaflow.meditrackplatform.relatives.application.internal.outboundservices.acl.ExternalSeniorCitizen;
import com.alpacaflow.meditrackplatform.relatives.domain.model.aggregates.Relative;
import com.alpacaflow.meditrackplatform.relatives.domain.model.entities.SeniorCitizen;
import com.alpacaflow.meditrackplatform.relatives.infrastructure.persistence.repositories.RelativeRepository;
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

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Step definitions of relatives.feature (TS16 and relative registration).
 */
public class RelativesSteps {

    private static final long USER_ID = 3L;
    private static final long RELATIVE_ORGANIZATION_ID = 5L;

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private RelativeRepository relativeRepository;

    @Autowired
    private ExternalOrganizationService externalOrganizationService;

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

    @Given("the senior citizen {long} belongs to a relative organization in the organization service")
    public void theSeniorCitizenBelongsToARelativeOrganization(long seniorCitizenId) {
        when(externalOrganizationService.fetchSeniorCitizenById(seniorCitizenId)).thenReturn(Optional.of(
                new ExternalSeniorCitizen(seniorCitizenId, RELATIVE_ORGANIZATION_ID, "Rosa", "Quispe",
                        new GregorianCalendar(1945, Calendar.JANUARY, 1, 12, 0).getTime(), "female", 58.5, "08123456", 1.55, "https://example.com/rosa.png", 1L)));
        when(externalOrganizationService.fetchOrganizationTypeById(RELATIVE_ORGANIZATION_ID)).thenReturn(Optional.of("relative"));
    }

    @Given("the senior citizen {long} does not exist in the organization service")
    public void theSeniorCitizenDoesNotExist(long seniorCitizenId) {
        when(externalOrganizationService.fetchSeniorCitizenById(seniorCitizenId)).thenReturn(Optional.empty());
    }

    @Given("the user {long} has a registered relative")
    public void theUserHasARegisteredRelative(long userId) {
        var seniorCitizen = new SeniorCitizen("Rosa", "Quispe", "08123456", "female", 1.55f,
                "1945-01-01", 58.5f, "https://example.com/rosa.png", "1");
        relativeRepository.save(new Relative("Lucía", "Pérez", "987654321", userId, seniorCitizen));
    }

    @When("I send a POST request to {string} with my user id and the senior citizen id {long}")
    public void iRegisterMyselfAsRelative(String path, long seniorCitizenId) {
        response = send(HttpMethod.POST, path, relativeBody(seniorCitizenId));
    }

    @When("I send a POST request to {string} with the senior citizen id {long}")
    public void iRegisterARelativeOfTheSeniorCitizen(String path, long seniorCitizenId) {
        response = send(HttpMethod.POST, path, relativeBody(seniorCitizenId));
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequest(String path) {
        response = send(HttpMethod.GET, path, null);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("the response should include the senior citizen data")
    public void theResponseShouldIncludeTheSeniorCitizenData() {
        var seniorCitizen = (Map<?, ?>) json().get("seniorCitizen");
        assertThat(seniorCitizen.get("firstName")).isEqualTo("Rosa");
        assertThat(seniorCitizen.get("dni")).isEqualTo("08123456");
        assertThat(seniorCitizen.get("birthDate")).isEqualTo("1945-01-01");
    }

    @Then("the request should be rejected")
    public void theRequestShouldBeRejected() {
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Then("no relative should be created")
    public void noRelativeShouldBeCreated() {
        assertThat(relativeRepository.count()).isZero();
    }

    @Then("the response should contain the relative of that user")
    public void theResponseShouldContainTheRelativeOfThatUser() {
        var relative = json();
        assertThat(relative.get("firstName")).isEqualTo("Lucía");
        assertThat(relative.get("planType")).isEqualTo("FREEMIUM");
    }

    private Map<String, Object> relativeBody(long seniorCitizenId) {
        return Map.of("userId", USER_ID, "firstName", "Lucía", "lastName", "Pérez",
                "phoneNumber", "987654321", "planType", "FREEMIUM", "seniorCitizenId", seniorCitizenId);
    }

    private ResponseEntity<String> send(HttpMethod method, String path, Object body) {
        var headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> json() {
        try {
            return new ObjectMapper().readValue(response.getBody(), Map.class);
        } catch (Exception e) {
            throw new AssertionError("Response is not valid JSON: " + response.getBody(), e);
        }
    }
}
