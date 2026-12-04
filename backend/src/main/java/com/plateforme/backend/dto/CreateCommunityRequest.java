package com.plateforme.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON recu par POST /api/v1/communities.
 *
 * Publique :  { "name": "Club Java", "description": "...", "isPrivate": false }
 * Privee   :  { "name": "Projet SOA G2", "isPrivate": true, "joinKey": "soa2026", "maxMembers": 5 }
 *
 * joinKey et maxMembers sont obligatoires seulement si isPrivate vaut true
 * (verifie dans CommunityService, car cela depend d'un autre champ).
 */
public record CreateCommunityRequest(
		@NotBlank @Size(min = 3, max = 50, message = "doit contenir entre 3 et 50 caractères") String name,
		@Size(max = 500, message = "doit contenir au plus 500 caractères") String description,
		boolean isPrivate,
		@Size(min = 4, message = "doit contenir au moins 4 caractères") String joinKey,
		@Min(value = 2, message = "doit être au moins 2") @Max(value = 500, message = "doit être au plus 500") Integer maxMembers) {
}
