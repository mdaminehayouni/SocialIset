package com.plateforme.backend.dto;

import java.time.Instant;

/**
 * JSON renvoye pour une publication :
 * { "id": "...", "title": "Exam SOA", "content": "...", "communityId": null,
 *   "author": { "id": "...", "firstName": "Sarra", "lastName": "Ben Ali", "role": "STUDENT" },
 *   "commentCount": 3, "canDelete": false, "createdAt": "..." }
 *
 * canDelete : est-ce que l'utilisateur connecte a le droit de supprimer ce post
 * (l'app s'en sert pour afficher ou non le bouton "Supprimer").
 */
public record PostResponse(
		String id,
		String title,
		String content,
		String communityId,
		AuthorResponse author,
		long commentCount,
		boolean canDelete,
		Instant createdAt) {
}
