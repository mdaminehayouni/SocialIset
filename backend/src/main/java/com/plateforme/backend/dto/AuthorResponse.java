package com.plateforme.backend.dto;

import com.plateforme.backend.model.Role;
import com.plateforme.backend.model.User;

/** L'auteur d'un post ou d'un commentaire : { "id": "...", "firstName": "...", "lastName": "...", "role": "STUDENT" } */
public record AuthorResponse(String id, String firstName, String lastName, Role role) {

	public static AuthorResponse from(User user) {
		return new AuthorResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getRole());
	}

	/** Si le compte de l'auteur a ete supprime. */
	public static AuthorResponse unknown(String id) {
		return new AuthorResponse(id, "Utilisateur", "supprimé", null);
	}
}
