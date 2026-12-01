package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.iam.infrastructure.persistence.jpa.repositories.UserRepository;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions of authentication.feature (US15, US16).
 */
public class AuthenticationSteps {

    private static final String SIGN_UP = "/api/v1/authentication/sign-up";

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private UserRepository userRepository;

    private String email;
    private String password;
    private ResponseEntity<Map> response;

    @Before
    public void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Given("the email {string} is not registered")
    public void theEmailIsNotRegistered(String email) {
        this.email = email;
        assertThat(userRepository.existsByEmail(email)).isFalse();
    }

    @Given("the email {string} is already registered")
    public void theEmailIsAlreadyRegistered(String email) {
        registerUser(email, "Secret123");
    }

    @Given("a registered user with email {string} and password {string}")
    public void aRegisteredUserWithEmailAndPassword(String email, String password) {
        registerUser(email, password);
    }

    @Given("a registered user with email {string}")
    public void aRegisteredUserWithEmail(String email) {
        registerUser(email, "Secret123");
    }

    @When("I send a POST request to {string} with a valid email, password and role")
    public void iSignUpWithValidData(String path) {
        response = post(path, Map.of("email", email, "password", "Secret123", "role", "relative"));
    }

    @When("I send a POST request to {string} with that email")
    public void iSignUpWithThatEmail(String path) {
        response = post(path, Map.of("email", email, "password", "Another123", "role", "relative"));
    }

    @When("I send a POST request to {string} with those credentials")
    public void iSignInWithThoseCredentials(String path) {
        response = post(path, Map.of("email", email, "password", password));
    }

    @When("I send a POST request to {string} with a wrong password")
    public void iSignInWithAWrongPassword(String path) {
        response = post(path, Map.of("email", email, "password", "WrongPassword1"));
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
    }

    @Then("the response should contain the new user id and email")
    public void theResponseShouldContainTheNewUserIdAndEmail() {
        assertThat(response.getBody()).containsKey("id").containsEntry("email", email);
        assertThat(userRepository.existsByEmail(email)).isTrue();
    }

    @Then("the response should contain a JWT token")
    public void theResponseShouldContainAJwtToken() {
        var token = (String) response.getBody().get("token");
        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Then("the sign in should be rejected")
    public void theSignInShouldBeRejected() {
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Then("no JWT token should be returned")
    public void noJwtTokenShouldBeReturned() {
        assertThat(response.getBody() == null || response.getBody().get("token") == null).isTrue();
    }

    private void registerUser(String email, String password) {
        this.email = email;
        this.password = password;
        var created = post(SIGN_UP, Map.of("email", email, "password", password, "role", "relative"));
        assertThat(created.getStatusCode().value()).isEqualTo(201);
    }

    private ResponseEntity<Map> post(String path, Map<String, String> body) {
        return rest.postForEntity(path, body, Map.class);
    }
}
