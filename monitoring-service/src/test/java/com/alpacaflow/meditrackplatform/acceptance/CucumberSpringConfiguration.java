package com.alpacaflow.meditrackplatform.acceptance;

import com.alpacaflow.meditrackplatform.monitoring.application.internal.outboundservices.acl.ExternalDeviceService;
import com.alpacaflow.meditrackplatform.monitoring.application.internal.outboundservices.acl.ExternalNotificationService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * Starts the Monitoring Service on a random port with the test profile (H2 database).
 * The Devices Service ACL is mocked; the Notification Service ACL is the real one,
 * spied to check what it is asked to send, and points to an unreachable URL.
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CucumberSpringConfiguration {

    @MockitoBean
    ExternalDeviceService externalDeviceService;

    @MockitoSpyBean
    ExternalNotificationService externalNotificationService;
}
