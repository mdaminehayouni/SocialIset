package com.plateforme.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.AccountStatus;
import com.plateforme.backend.model.User;
import com.plateforme.backend.repository.UserRepository;

/**
 * Traitement des demandes d'inscription des professeurs par un admin :
 * lister, accepter (PENDING -> ACTIVE) ou refuser (PENDING -> REJECTED).
 */
@Service
public class RegistrationService {

	private final UserRepository userRepository;

	public RegistrationService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/** Liste les comptes ayant ce statut (PENDING par defaut dans le controleur). */
	public List<UserResponse> list(AccountStatus status) {
		return userRepository.findByStatusOrderByCreatedAtAsc(status).stream()
				.map(UserResponse::from)
				.toList();
	}

	public UserResponse approve(String id) {
		return decide(id, AccountStatus.ACTIVE);
	}

	public UserResponse reject(String id) {
		return decide(id, AccountStatus.REJECTED);
	}

	/** Change le statut d'une demande, uniquement si elle est encore en attente. */
	private UserResponse decide(String id, AccountStatus newStatus) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
						"Utilisateur introuvable."));
		if (user.getStatus() != AccountStatus.PENDING) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "REGISTRATION_NOT_PENDING",
					"Cette demande a déjà été traitée.");
		}
		user.setStatus(newStatus);
		return UserResponse.from(userRepository.save(user));
	}
}
