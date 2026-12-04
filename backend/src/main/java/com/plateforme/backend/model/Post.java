package com.plateforme.backend.model;

import java.time.Instant;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Une publication (diagramme : Publication, "un User partage des publications").
 *
 * communityId :
 *  - null      -> publication PUBLIQUE, dans le fil general, visible par tous les utilisateurs connectes ;
 *  - un id     -> publication DANS une communaute, visible seulement par ses membres.
 *
 * Exemple dans MongoDB :
 * { "_id": "...", "title": "Exam SOA", "content": "Qui a le cours 3 ?",
 *   "authorId": "6afb...", "communityId": null, "createdAt": "2026-11-17T10:00:00Z" }
 */
@Document(collection = "posts")
public class Post {

	@Id
	private String id;
	private String title;
	private String content;
	private String authorId;
	@Indexed
	private String communityId;
	@CreatedDate
	private Instant createdAt;

	public Post() {
	}

	public Post(String title, String content, String authorId, String communityId) {
		this.title = title.trim();
		this.content = content.trim();
		this.authorId = authorId;
		this.communityId = communityId;
	}

	public boolean isPublic() {
		return communityId == null;
	}

	public String getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getContent() {
		return content;
	}

	public String getAuthorId() {
		return authorId;
	}

	public String getCommunityId() {
		return communityId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
