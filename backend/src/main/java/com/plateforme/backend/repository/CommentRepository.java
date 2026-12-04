package com.plateforme.backend.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.plateforme.backend.model.Comment;

public interface CommentRepository extends MongoRepository<Comment, String> {

	/** Les commentaires d'un post, dans l'ordre ou ils ont ete ecrits. */
	List<Comment> findByPostIdOrderByCreatedAtAsc(String postId);

	long countByPostId(String postId);

	void deleteByPostId(String postId);

	/** Supprime les commentaires de plusieurs posts d'un coup (quand on supprime une communaute). */
	void deleteByPostIdIn(Collection<String> postIds);
}
