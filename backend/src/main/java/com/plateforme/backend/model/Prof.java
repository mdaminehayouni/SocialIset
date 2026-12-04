package com.plateforme.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Un professeur : herite de User (diagramme UML), avec le role PROFESSOR.
 * Meme collection "users" que la classe parente.
 */
@Document(collection = "users")
public class Prof extends User {

	public Prof() {
		super();
	}

	public Prof(String firstName, String lastName, String email, String password) {
		super(firstName, lastName, email, password, Role.PROFESSOR);
	}

	/** Permet a Admin (sous-classe) de fixer son propre role. */
	protected Prof(String firstName, String lastName, String email, String password, Role role) {
		super(firstName, lastName, email, password, role);
	}
}
