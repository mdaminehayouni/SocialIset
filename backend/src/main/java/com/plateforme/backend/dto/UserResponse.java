package com.plateforme.backend.dto;

import java.time.Instant;

import com.plateforme.backend.model.AccountStatus;
import com.plateforme.backend.model.Role;
import com.plateforme.backend.model.User;

/**
 * JSON renvoye au client pour decrire un utilisateur.
 * Il n'y a volontairement PAS de champ password : le hash ne sort jamais de l'API.
 */
public record UserResponse(
		String id,
		String firstName,
		String lastName,
		String email,
		Role role,
		AccountStatus status,
		Instant createdAt) {

	/** Convertit le document MongoDB en objet JSON "sans danger". */
	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(),
				user.getEmail(), user.getRole(), user.getStatus(), user.getCreatedAt());
	}
}
