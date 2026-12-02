package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.relatives.application.internal.outboundservices.acl.ExternalOrganizationService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Starts the Relatives Service on a random port with the test profile (H2 database).
 * The anti-corruption layer towards the Organization Service is replaced by a mock,
 * so each scenario decides what the Organization Service answers.
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CucumberSpringConfiguration {

    @MockitoBean
    ExternalOrganizationService externalOrganizationService;
}
