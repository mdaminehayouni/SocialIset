package com.plateforme.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.plateforme.backend.service.HealthService;

/**
 * GET /api/v1/health : indique si l'API et la base MongoDB fonctionnent.
 * 200 si MongoDB repond, 503 sinon.
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController {

	private final HealthService healthService;

	public HealthController(HealthService healthService) {
		this.healthService = healthService;
	}

	@GetMapping("/health")
	public ResponseEntity<Map<String, String>> health() {
		boolean dbUp = healthService.isDatabaseUp();
		Map<String, String> body = Map.of(
				"status", dbUp ? "UP" : "DOWN",
				"database", dbUp ? "UP" : "DOWN",
				"databaseName", healthService.databaseName());
		return ResponseEntity.status(dbUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(body);
	}
}
