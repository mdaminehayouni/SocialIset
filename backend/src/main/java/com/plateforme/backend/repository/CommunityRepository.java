package com.plateforme.backend.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.plateforme.backend.model.Community;

/** Un seul repository pour les deux sous-classes : Spring relit "_class" pour recreer la bonne. */
public interface CommunityRepository extends MongoRepository<Community, String> {

	boolean existsByName(String name);

	/** Toutes les communautes, les plus recentes d'abord. */
	List<Community> findAllByOrderByCreatedAtDesc();
}
