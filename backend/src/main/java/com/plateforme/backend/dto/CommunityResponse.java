package com.plateforme.backend.dto;

import java.time.Instant;

import com.plateforme.backend.model.Community;
import com.plateforme.backend.model.PrivateCommunity;

/**
 * JSON renvoye au client pour decrire une communaute.
 * On ne renvoie JAMAIS la cle (joinKey) : seulement le nombre de membres, et la situation
 * de l'utilisateur connecte (membre ? createur ? demande en attente ?).
 * pendingRequestCount n'est rempli que pour le createur (0 pour les autres).
 *
 * Exemple :
 * { "id": "...", "name": "Projet SOA G2", "description": null, "isPrivate": true,
 *   "maxMembers": 5, "memberCount": 2, "ownerId": "...", "isMember": true,
 *   "isOwner": false, "hasPendingRequest": false, "pendingRequestCount": 0,
 *   "createdAt": "2026-11-17T10:00:00Z" }
 */
public record CommunityResponse(
		String id,
		String name,
		String description,
		boolean isPrivate,
		Integer maxMembers, // null pour une communaute publique
		int memberCount,
		String ownerId,
		boolean isMember,
		boolean isOwner,
		boolean hasPendingRequest,
		int pendingRequestCount,
		Instant createdAt) {

	/** userId = l'utilisateur connecte, pour calculer isMember et isOwner. */
	public static CommunityResponse from(Community community, String userId) {
		Integer maxMembers = community instanceof PrivateCommunity priv ? priv.getMaxMembers() : null;
		boolean isOwner = community.isOwner(userId);
		return new CommunityResponse(community.getId(), community.getName(), community.getDescription(),
				community.isPrivate(), maxMembers, community.getMemberIds().size(), community.getOwnerId(),
				community.isMember(userId), isOwner, community.hasPendingRequest(userId),
				isOwner ? community.getPendingRequestIds().size() : 0, community.getCreatedAt());
	}
}
