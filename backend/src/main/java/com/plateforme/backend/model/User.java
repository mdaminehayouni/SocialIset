package com.plateforme.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Classe parente du diagramme UML : un utilisateur de la plateforme.
 *
 * Tous les utilisateurs (User, Student, Prof, Admin) sont ranges dans la MEME
 * collection "users". Spring ajoute un champ "_class" pour savoir quelle classe
 * Java recreer a la lecture, et le champ "role" sert aux droits d'acces.
 */
@Document(collection = "users")
public class User {

	@Id
	private String id;
	private String firstName;
	private String lastName;
	@Indexed(unique = true)
	private String email;
	private String password;
	private Role role;
	/** Etat du compte : ACTIVE par defaut, PENDING pour un professeur qui vient de s'inscrire. */
	private AccountStatus status;
	@CreatedDate
	private Instant createdAt;
	@LastModifiedDate
	private Instant updatedAt;
	public User() {
		this.role = Role.USER;
		this.status = AccountStatus.ACTIVE;
	}

	public User(String firstName, String lastName, String email, String password) {
		this();
		this.firstName = firstName;
		this.lastName = lastName;
		setEmail(email);
		this.password = password;
	}

	protected User(String firstName, String lastName, String email, String password, Role role) {
		this(firstName, lastName, email, password);
		this.role = role;
	}

	public String getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email == null ? null : email.trim().toLowerCase();
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Role getRole() {
		return role;
	}

	/** Les comptes crees avant l'ajout de ce champ n'ont pas de statut : on les considere actifs. */
	public AccountStatus getStatus() {
		return status == null ? AccountStatus.ACTIVE : status;
	}

	public void setStatus(AccountStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
