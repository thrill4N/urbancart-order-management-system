package com.urbancart.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "urbancart.staging.username=staging-test",
        "urbancart.staging.password=staging-test-password",
        "spring.datasource.url=jdbc:postgresql://127.0.0.1:1/urbancart_test",
        "spring.datasource.username=test",
        "spring.datasource.password=test",
        "spring.datasource.hikari.initialization-fail-timeout=-1",
        "management.health.db.enabled=false",
        "urbancart.startup-validation.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("staging")
class StagingSecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresBasicAuthenticationForApiRequests() throws Exception {
        mockMvc.perform(get("/api/v1/reports"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Basic")));
    }

    @Test
    void allowsUnauthenticatedHealthProbe() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void requiresBasicAuthenticationForOtherActuatorEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Basic")));
    }

    @Test
    void acceptsValidBasicCredentials() throws Exception {
        mockMvc.perform(get("/api/v1/reports")
                        .header("Authorization", basicAuthorization("staging-test", "staging-test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsInvalidBasicCredentials() throws Exception {
        mockMvc.perform(get("/api/v1/reports")
                        .header("Authorization", basicAuthorization("staging-test", "wrong-password")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requiresCredentialsToBeConfigured() {
        var passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        assertThrows(
                IllegalStateException.class,
                () -> new StagingSecurityConfig().stagingUserDetailsService("", "", passwordEncoder));
    }

    private String basicAuthorization(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
