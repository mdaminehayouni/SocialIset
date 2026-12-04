package com.plateforme.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.ChangePasswordRequest;
import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.User;
import com.plateforme.backend.repository.UserRepository;
import com.plateforme.backend.security.AuthUser;

/** Operations sur le compte de l'utilisateur connecte. */
@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/** Relit l'utilisateur connecte dans MongoDB (404 si le compte a ete supprime depuis). */
	public UserResponse me(AuthUser authUser) {
		return UserResponse.from(findUser(authUser));
	}

	/**
	 * Change le mot de passe de l'utilisateur connecte.
	 *  - 400 INVALID_CURRENT_PASSWORD si le mot de passe actuel est faux
	 *    (pas 401 : le token, lui, est valide, l'app ne doit pas deconnecter) ;
	 *  - 400 SAME_PASSWORD si le nouveau est identique a l'ancien.
	 */
	public void changePassword(AuthUser authUser, ChangePasswordRequest request) {
		User user = findUser(authUser);
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_CURRENT_PASSWORD",
					"Le mot de passe actuel est incorrect.");
		}
		if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "SAME_PASSWORD",
					"Le nouveau mot de passe doit être différent de l'actuel.");
		}
		user.setPassword(passwordEncoder.encode(request.newPassword()));
		userRepository.save(user);
	}

	private User findUser(AuthUser authUser) {
		return userRepository.findById(authUser.id())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND",
						"Utilisateur introuvable."));
	}
}
