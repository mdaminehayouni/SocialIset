package com.plateforme.backend.model;

/**
 * Etat d'un compte.
 * ACTIVE   : le compte peut se connecter (USER, STUDENT, et professeurs acceptes).
 * PENDING  : demande d'inscription d'un professeur, en attente de la decision d'un admin.
 * REJECTED : demande refusee par un admin, la connexion est impossible.
 */
public enum AccountStatus {
	ACTIVE,
	PENDING,
	REJECTED
}
