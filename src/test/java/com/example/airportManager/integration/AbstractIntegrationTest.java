package com.example.airportManager.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Reusable base for integration tests that need a real PostgreSQL instance:
 * one container, started once and shared across every test class that
 * extends this one, with Spring Boot wiring the datasource automatically
 * via {@code @ServiceConnection}.
 *
 * <p>This removes the "works on my machine" precondition that previously
 * made any @SpringBootTest fail unless PostgreSQL happened to be running
 * locally on the committed host/port/credentials -- it now runs anywhere
 * Docker is available, including CI.</p>
 */
@SpringBootTest
@Testcontainers
public abstract class AbstractIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
}
