package com.plateforme.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.plateforme.backend.model.Post;

public interface PostRepository extends MongoRepository<Post, String> {

	/** Le fil public : les posts sans communaute, les plus recents d'abord. */
	List<Post> findByCommunityIdIsNullOrderByCreatedAtDesc();

	/** Les posts d'une communaute, les plus recents d'abord. */
	List<Post> findByCommunityIdOrderByCreatedAtDesc(String communityId);

	List<Post> findByCommunityId(String communityId);
}
