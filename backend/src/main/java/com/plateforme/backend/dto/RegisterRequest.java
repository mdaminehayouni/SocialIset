package com.plateforme.backend.dto;

import com.plateforme.backend.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON recu par POST /api/v1/auth/register.
 * Les annotations sont verifiees automatiquement grace a @Valid dans le controleur.
 * role est facultatif : USER par defaut, STUDENT accepte, PROFESSOR accepte mais en attente
 * de validation par un admin (statut PENDING), ADMIN refuse.
 */
public record RegisterRequest(
		@NotBlank @Size(min = 2, message = "doit contenir au moins 2 caractères") String firstName,
		@NotBlank @Size(min = 2, message = "doit contenir au moins 2 caractères") String lastName,
		@NotBlank @Email(message = "doit être un email valide") String email,
		@NotBlank @Size(min = 8, message = "doit contenir au moins 8 caractères") String password,
		Role role) {
}
