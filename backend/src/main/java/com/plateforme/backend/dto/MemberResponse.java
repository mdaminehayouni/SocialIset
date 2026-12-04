package com.plateforme.backend.dto;

import com.plateforme.backend.model.Role;
import com.plateforme.backend.model.User;

/**
 * Un membre (ou un demandeur) d'une communaute, tel qu'on l'affiche dans l'app :
 * { "id": "...", "firstName": "Sarra", "lastName": "Ben Ali", "role": "STUDENT", "isOwner": false }
 */
public record MemberResponse(String id, String firstName, String lastName, Role role, boolean isOwner) {

	public static MemberResponse from(User user, boolean isOwner) {
		return new MemberResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getRole(), isOwner);
	}
}
