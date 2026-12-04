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

import com.plateforme.backend.dto.CommentResponse;
import com.plateforme.backend.dto.CreateCommentRequest;
import com.plateforme.backend.dto.CreatePostRequest;
import com.plateforme.backend.dto.PostResponse;
import com.plateforme.backend.security.AuthUser;
import com.plateforme.backend.service.CommentService;
import com.plateforme.backend.service.PostService;

import jakarta.validation.Valid;

/** Routes des publications et de leurs commentaires. Toutes demandent un token. */
@RestController
@RequestMapping("/api/v1")
public class PostController {

	private final PostService postService;
	private final CommentService commentService;

	public PostController(PostService postService, CommentService commentService) {
		this.postService = postService;
		this.commentService = commentService;
	}

	// ----- Fil public -----

	/** GET /api/v1/posts : 200, les publications publiques (plus recentes d'abord). */
	@GetMapping("/posts")
	public List<PostResponse> listPublic(AuthUser authUser) {
		return postService.listPublic(authUser);
	}

	/** POST /api/v1/posts : 201, publication publique. 400 si titre/contenu invalides. */
	@PostMapping("/posts")
	@ResponseStatus(HttpStatus.CREATED)
	public PostResponse createPublic(@Valid @RequestBody CreatePostRequest request, AuthUser authUser) {
		return postService.createPublic(request, authUser);
	}

	// ----- Dans une communaute -----

	/** GET /api/v1/communities/{id}/posts : 200, 403 si pas membre, 404. */
	@GetMapping("/communities/{communityId}/posts")
	public List<PostResponse> listInCommunity(@PathVariable String communityId, AuthUser authUser) {
		return postService.listInCommunity(communityId, authUser);
	}

	/** POST /api/v1/communities/{id}/posts : 201, 403 si pas membre, 404. */
	@PostMapping("/communities/{communityId}/posts")
	@ResponseStatus(HttpStatus.CREATED)
	public PostResponse createInCommunity(@PathVariable String communityId,
			@Valid @RequestBody CreatePostRequest request, AuthUser authUser) {
		return postService.createInCommunity(communityId, request, authUser);
	}

	// ----- Un post -----

	/** GET /api/v1/posts/{id} : 200, 403 si post d'une communaute dont on n'est pas membre, 404. */
	@GetMapping("/posts/{postId}")
	public PostResponse get(@PathVariable String postId, AuthUser authUser) {
		return postService.get(postId, authUser);
	}

	/** DELETE /api/v1/posts/{id} : 204 (supprime aussi les commentaires), 403, 404. */
	@DeleteMapping("/posts/{postId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String postId, AuthUser authUser) {
		postService.delete(postId, authUser);
	}

	// ----- Commentaires -----

	/** GET /api/v1/posts/{id}/comments : 200, du plus ancien au plus recent. */
	@GetMapping("/posts/{postId}/comments")
	public List<CommentResponse> listComments(@PathVariable String postId, AuthUser authUser) {
		return commentService.list(postId, authUser);
	}

	/** POST /api/v1/posts/{id}/comments : 201, 403 si post de communaute et pas membre. */
	@PostMapping("/posts/{postId}/comments")
	@ResponseStatus(HttpStatus.CREATED)
	public CommentResponse createComment(@PathVariable String postId,
			@Valid @RequestBody CreateCommentRequest request, AuthUser authUser) {
		return commentService.create(postId, request, authUser);
	}

	/** DELETE /api/v1/comments/{id} : 204, 403, 404. */
	@DeleteMapping("/comments/{commentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteComment(@PathVariable String commentId, AuthUser authUser) {
		commentService.delete(commentId, authUser);
	}
}
