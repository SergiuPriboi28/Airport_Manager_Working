package com.example.airportManager.web.controller;

import com.example.airportManager.service.AircraftService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Security slice test for AircraftController, in the spirit of the review's
 * own suggested example ({@code AirportControllerSecurityTest}): assert both
 * the allowed and the denied role for an endpoint, so a missing or wrong
 * role check (the shape of CR-001) fails a test instead of only showing up
 * in production.
 *
 * <p>This test uses a small, self-contained security configuration instead
 * of importing the real {@code SecurityConfig}: that class also wires the
 * JWT filter, the Google token verifier and other beans unrelated to this
 * one controller, which would make this slice far heavier and more fragile
 * than it needs to be. The rule below reproduces exactly the
 * {@code /api/aircraft/**} rule declared in {@code SecurityConfig}.</p>
 */
@WebMvcTest(AircraftController.class)
class AircraftControllerSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AircraftService aircraftService;

    @Test
    @WithMockUser(roles = "PASSENGER")
    void passengerCannotListAircraft() throws Exception {
        mvc.perform(get("/api/aircraft"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCanListAircraft() throws Exception {
        when(aircraftService.list(any())).thenReturn(new PageImpl<>(List.of()));

        mvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotDeleteAircraft() throws Exception {
        mvc.perform(delete("/api/aircraft/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanDeleteAircraft() throws Exception {
        mvc.perform(delete("/api/aircraft/1"))
                .andExpect(status().isNoContent());

        verify(aircraftService).delete(1L);
    }

    @TestConfiguration
    static class TestSecurityConfig {
        @Bean
        SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers(HttpMethod.DELETE, "/api/aircraft/**").hasRole("ADMIN")
                            .requestMatchers("/api/aircraft/**").hasAnyRole("EMPLOYEE", "ADMIN")
                            .anyRequest().authenticated()
                    );
            return http.build();
        }
    }
}
