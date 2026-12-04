package com.plateforme.backend.dto;

import java.time.Instant;

/**
 * JSON renvoye pour un commentaire :
 * { "id": "...", "content": "...", "postId": "...", "author": { ... }, "canDelete": true, "createdAt": "..." }
 */
public record CommentResponse(
		String id,
		String content,
		String postId,
		AuthorResponse author,
		boolean canDelete,
		Instant createdAt) {
}
