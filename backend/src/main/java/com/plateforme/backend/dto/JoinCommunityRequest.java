package com.plateforme.backend.dto;

/**
 * JSON (facultatif) recu par POST /api/v1/communities/{id}/join.
 * Pour une communaute privee : { "joinKey": "soa2026" }. Pour une publique, pas de corps.
 */
public record JoinCommunityRequest(String joinKey) {
}
