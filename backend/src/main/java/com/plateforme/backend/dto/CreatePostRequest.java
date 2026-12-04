package com.plateforme.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** JSON recu par POST /api/v1/posts et POST /api/v1/communities/{id}/posts : { "title": "...", "content": "..." } */
public record CreatePostRequest(
		@NotBlank @Size(max = 120, message = "doit contenir au plus 120 caractères") String title,
		@NotBlank @Size(max = 5000, message = "doit contenir au plus 5000 caractères") String content) {
}
