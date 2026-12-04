package com.plateforme.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON recu par PUT /api/v1/users/me/password.
 * Meme regle que l'inscription : le nouveau mot de passe fait au moins 8 caracteres.
 */
public record ChangePasswordRequest(
		@NotBlank String currentPassword,
		@NotBlank @Size(min = 8, message = "doit contenir au moins 8 caractères") String newPassword) {
}
