package com.plateforme.backend.security;

import com.plateforme.backend.model.Role;

/**
 * L'utilisateur connecte, tel qu'on le lit dans le token JWT.
 * On garde seulement l'id et le role : pas besoin de relire MongoDB a chaque requete.
 */
public record AuthUser(String id, Role role) {

	public boolean isAdmin() {
		return role == Role.ADMIN;
	}
}
