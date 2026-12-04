package com.plateforme.backend.service;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.AuthorResponse;
import com.plateforme.backend.model.User;
import com.plateforme.backend.repository.UserRepository;

/**
 * Retrouve les auteurs d'une liste de posts ou de commentaires en UN SEUL appel a MongoDB
 * (au lieu d'un appel par post), et les range dans une Map id -> auteur.
 */
@Service
public class AuthorService {

	private final UserRepository userRepository;

	public AuthorService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Map<String, AuthorResponse> findAuthors(Collection<String> userIds) {
		return userRepository.findAllById(userIds.stream().distinct().toList()).stream()
				.collect(Collectors.toMap(User::getId, AuthorResponse::from, (a, b) -> a));
	}

	public AuthorResponse authorOf(Map<String, AuthorResponse> authors, String userId) {
		AuthorResponse author = authors.get(userId);
		return author != null ? author : AuthorResponse.unknown(userId);
	}

	/** Raccourci pour un seul auteur. */
	public AuthorResponse findAuthor(String userId) {
		return userRepository.findById(userId).map(AuthorResponse::from)
				.orElseGet(() -> AuthorResponse.unknown(userId));
	}

}
