package com.plateforme.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Demarre toute l'application (comme en vrai) puis appelle la route health.
 * Necessite MongoDB demarre en local.
 */
@SpringBootTest
class HealthControllerTests {

	@Autowired
	private HealthController healthController;

	@Test
	void healthReturnsUpWhenMongoIsRunning() {
		ResponseEntity<Map<String, String>> response = healthController.health();

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).containsEntry("status", "UP")
				.containsEntry("databaseName", "plateforme_etudes");
	}
}
