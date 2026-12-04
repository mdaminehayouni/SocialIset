package com.plateforme.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Un etudiant : herite de User (diagramme UML), avec le role STUDENT.
 * Meme collection "users" que la classe parente.
 */
@Document(collection = "users")
public class Student extends User {

	public Student() {
		super();
	}

	public Student(String firstName, String lastName, String email, String password) {
		super(firstName, lastName, email, password, Role.STUDENT);
	}
}
