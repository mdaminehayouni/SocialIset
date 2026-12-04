package com.plateforme.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Un commentaire (diagramme : Commentaire), ecrit par un User sur une Publication.
 *
 * Range dans sa propre collection (et pas a l'interieur du post) : un post peut avoir
 * beaucoup de commentaires, et un document MongoDB est limite a 16 Mo.
 *
 * { "_id": "...", "content": "Je te l'envoie", "authorId": "6651...", "postId": "...", "createdAt": "..." }
 */
@Document(collection = "comments")
public class Comment {

	@Id
	private String id;
	private String content;
	private String authorId;
	@Indexed
	private String postId;
	@CreatedDate
	private Instant createdAt;

	public Comment() {
	}

	public Comment(String content, String authorId, String postId) {
		this.content = content.trim();
		this.authorId = authorId;
		this.postId = postId;
	}

	public String getId() {
		return id;
	}

	public String getContent() {
		return content;
	}

	public String getAuthorId() {
		return authorId;
	}

	public String getPostId() {
		return postId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
