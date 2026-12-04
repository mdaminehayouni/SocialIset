package com.plateforme.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Un administrateur : herite de Prof (diagramme UML), donc un admin
 * a tous les droits d'un professeur. Role ADMIN.
 * Meme collection "users" que la classe parente.
 */
@Document(collection = "users")
public class Admin extends Prof {

	public Admin() {
		super();
	}

	public Admin(String firstName, String lastName, String email, String password) {
		super(firstName, lastName, email, password, Role.ADMIN);
	}
}
