package com.plateforme.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * JSON recu par POST /api/v1/auth/login.
 */
public record LoginRequest(
		@NotBlank @Email(message = "doit être un email valide") String email,
		@NotBlank String password) {
}
