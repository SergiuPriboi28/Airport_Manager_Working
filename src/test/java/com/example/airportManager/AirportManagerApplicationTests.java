package com.example.airportManager;

import com.example.airportManager.integration.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;

/**
 * Verifies the full application context starts. Previously this required a
 * real PostgreSQL instance running locally on the committed host/port and
 * credentials, so it failed on any machine or CI runner without one.
 * Extending AbstractIntegrationTest runs it against a disposable
 * Testcontainers-managed PostgreSQL instead, so it works anywhere Docker is
 * available.
 */
class AirportManagerApplicationTests extends AbstractIntegrationTest {

	@Test
	void contextLoads() {
	}

}
