package com.plateforme.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.plateforme.backend.model.AccountStatus;
import com.plateforme.backend.model.User;

public interface UserRepository extends MongoRepository<User, String> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	/** Ex. findByStatusOrderByCreatedAtAsc(PENDING) : les demandes en attente, les plus anciennes d'abord. */
	List<User> findByStatusOrderByCreatedAtAsc(AccountStatus status);
}
