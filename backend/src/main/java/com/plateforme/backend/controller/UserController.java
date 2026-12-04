package com.plateforme.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plateforme.backend.dto.ChangePasswordRequest;
import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.security.AuthUser;
import com.plateforme.backend.service.UserService;

import jakarta.validation.Valid;

/** Routes sur l'utilisateur connecte (token obligatoire). */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	/** GET /api/v1/users/me : 200 avec mon profil, 401 sans token ou token invalide. */
	@GetMapping("/me")
	public UserResponse me(AuthUser authUser) {
		return userService.me(authUser);
	}

	/**
	 * PUT /api/v1/users/me/password  { "currentPassword": "...", "newPassword": "..." }
	 * 204 si c'est fait, 400 si l'ancien mot de passe est faux ou le nouveau invalide, 401 sans token.
	 */
	@PutMapping("/me/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(AuthUser authUser, @Valid @RequestBody ChangePasswordRequest request) {
		userService.changePassword(authUser, request);
	}
}
