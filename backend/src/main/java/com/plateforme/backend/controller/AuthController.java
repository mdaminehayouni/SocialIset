package com.plateforme.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plateforme.backend.dto.LoginRequest;
import com.plateforme.backend.dto.LoginResponse;
import com.plateforme.backend.dto.RegisterRequest;
import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.service.AuthService;

import jakarta.validation.Valid;

/**
 * Routes publiques d'authentification.
 * Le controleur ne fait que recevoir le JSON et appeler le service : pas de logique metier ici.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	/** 201 si l'inscription reussit, 400 si les donnees sont invalides, 409 si l'email existe deja. */
	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	/** 200 avec { token, user } si les identifiants sont corrects, 401 sinon, 403 si compte en attente/refuse. */
	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}
}
