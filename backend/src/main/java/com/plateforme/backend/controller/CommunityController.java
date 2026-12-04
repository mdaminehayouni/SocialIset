package com.plateforme.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.plateforme.backend.dto.CommunityResponse;
import com.plateforme.backend.dto.CreateCommunityRequest;
import com.plateforme.backend.dto.JoinCommunityRequest;
import com.plateforme.backend.dto.MemberResponse;
import com.plateforme.backend.security.AuthUser;
import com.plateforme.backend.service.CommunityService;

import jakarta.validation.Valid;

/** Routes des communautes. Toutes demandent un token (401 sans token). */
@RestController
@RequestMapping("/api/v1/communities")
public class CommunityController {

	private final CommunityService communityService;

	public CommunityController(CommunityService communityService) {
		this.communityService = communityService;
	}

	/** POST /api/v1/communities : 201 creee, 400 donnees invalides, 409 nom deja pris. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CommunityResponse create(@Valid @RequestBody CreateCommunityRequest request, AuthUser authUser) {
		return communityService.create(request, authUser);
	}

	/** GET /api/v1/communities : 200, toutes les communautes (plus recentes d'abord). */
	@GetMapping
	public List<CommunityResponse> list(AuthUser authUser) {
		return communityService.list(authUser);
	}

	/** GET /api/v1/communities/{id} : 200, 404 si introuvable. */
	@GetMapping("/{id}")
	public CommunityResponse get(@PathVariable String id, AuthUser authUser) {
		return communityService.get(id, authUser);
	}

	/** POST /api/v1/communities/{id}/join : 200, 403 mauvaise cle, 404, 409 deja membre ou complete. */
	@PostMapping("/{id}/join")
	public CommunityResponse join(@PathVariable String id,
			@RequestBody(required = false) JoinCommunityRequest request, AuthUser authUser) {
		return communityService.join(id, request, authUser);
	}

	/** POST /api/v1/communities/{id}/leave : 200, 400 pas membre ou createur, 404. */
	@PostMapping("/{id}/leave")
	public CommunityResponse leave(@PathVariable String id, AuthUser authUser) {
		return communityService.leave(id, authUser);
	}

	/** DELETE /api/v1/communities/{id} : 204, 403 si ni createur ni admin, 404. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String id, AuthUser authUser) {
		communityService.delete(id, authUser);
	}

	/** POST /api/v1/communities/{id}/requests : 200, demande d'acces a une communaute privee. 400 si publique, 409 deja membre/deja demande/complete. */
	@PostMapping("/{id}/requests")
	public CommunityResponse requestAccess(@PathVariable String id, AuthUser authUser) {
		return communityService.requestAccess(id, authUser);
	}

	/** GET /api/v1/communities/{id}/requests : 200, demandes en attente (createur seulement, sinon 403). */
	@GetMapping("/{id}/requests")
	public List<MemberResponse> listRequests(@PathVariable String id, AuthUser authUser) {
		return communityService.listRequests(id, authUser);
	}

	/** POST /api/v1/communities/{id}/requests/{userId}/approve : 200, renvoie les demandes restantes. 409 si complete. */
	@PostMapping("/{id}/requests/{userId}/approve")
	public List<MemberResponse> approveRequest(@PathVariable String id, @PathVariable String userId, AuthUser authUser) {
		return communityService.approveRequest(id, userId, authUser);
	}

	/** POST /api/v1/communities/{id}/requests/{userId}/reject : 200, renvoie les demandes restantes. */
	@PostMapping("/{id}/requests/{userId}/reject")
	public List<MemberResponse> rejectRequest(@PathVariable String id, @PathVariable String userId, AuthUser authUser) {
		return communityService.rejectRequest(id, userId, authUser);
	}

	/** GET /api/v1/communities/{id}/members : 200, liste des membres (membres seulement, sinon 403). */
	@GetMapping("/{id}/members")
	public List<MemberResponse> listMembers(@PathVariable String id, AuthUser authUser) {
		return communityService.listMembers(id, authUser);
	}

	/** DELETE /api/v1/communities/{id}/members/{userId} : 200, le createur retire un membre. Renvoie les membres restants. */
	@DeleteMapping("/{id}/members/{userId}")
	public List<MemberResponse> removeMember(@PathVariable String id, @PathVariable String userId, AuthUser authUser) {
		return communityService.removeMember(id, userId, authUser);
	}
}
