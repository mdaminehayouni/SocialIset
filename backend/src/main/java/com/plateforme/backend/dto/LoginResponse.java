package com.plateforme.backend.dto;

/**
 * JSON renvoye par POST /api/v1/auth/login :
 * { "token": "eyJhbGciOi...", "user": { "id": "...", "firstName": "...", ... } }
 */
public record LoginResponse(String token, UserResponse user) {
}
