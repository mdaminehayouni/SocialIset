package com.plateforme.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plateforme.backend.dto.UserResponse;
import com.plateforme.backend.model.AccountStatus;
import com.plateforme.backend.service.RegistrationService;

/**
 * Routes d'administration des demandes d'inscription des professeurs.
 *
 * Protegees par AuthInterceptor : token obligatoire (401) ET role ADMIN (403),
 * car leur chemin commence par /api/v1/admin/.
 */
@RestController
@RequestMapping("/api/v1/admin/registrations")
public class RegistrationController {

	private final RegistrationService registrationService;

	public RegistrationController(RegistrationService registrationService) {
		this.registrationService = registrationService;
	}

	/** GET /api/v1/admin/registrations?status=PENDING : 200, liste des demandes. */
	@GetMapping
	public List<UserResponse> list(@RequestParam(defaultValue = "PENDING") AccountStatus status) {
		return registrationService.list(status);
	}

	/** PATCH /api/v1/admin/registrations/{id}/approve : 200, 400 si deja traitee, 404 si introuvable. */
	@PatchMapping("/{id}/approve")
	public UserResponse approve(@PathVariable String id) {
		return registrationService.approve(id);
	}

	/** PATCH /api/v1/admin/registrations/{id}/reject : 200, 400 si deja traitee, 404 si introuvable. */
	@PatchMapping("/{id}/reject")
	public UserResponse reject(@PathVariable String id) {
		return registrationService.reject(id);
	}
}
