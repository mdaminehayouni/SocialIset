package com.plateforme.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** JSON recu par POST /api/v1/posts/{id}/comments : { "content": "..." } */
public record CreateCommentRequest(
		@NotBlank @Size(max = 2000, message = "doit contenir au plus 2000 caractères") String content) {
}
