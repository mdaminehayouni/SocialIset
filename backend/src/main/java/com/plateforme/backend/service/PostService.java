package com.plateforme.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.AuthorResponse;
import com.plateforme.backend.dto.CreatePostRequest;
import com.plateforme.backend.dto.PostResponse;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.Community;
import com.plateforme.backend.model.Post;
import com.plateforme.backend.repository.CommentRepository;
import com.plateforme.backend.repository.PostRepository;
import com.plateforme.backend.security.AuthUser;

/**
 * Regles des publications :
 *  - publication publique (sans communaute) : tout utilisateur connecte peut la lire et en ecrire ;
 *  - publication de communaute : seuls les membres (et l'admin de la plateforme) peuvent la lire,
 *    et seuls les membres peuvent publier ;
 *  - supprimer : l'auteur, le createur de la communaute (pour un post de sa communaute) ou l'admin.
 *    Supprimer un post supprime aussi ses commentaires.
 */
@Service
public class PostService {

	private final PostRepository postRepository;
	private final CommentRepository commentRepository;
	private final CommunityService communityService;
	private final AuthorService authorService;

	public PostService(PostRepository postRepository, CommentRepository commentRepository,
			CommunityService communityService, AuthorService authorService) {
		this.postRepository = postRepository;
		this.commentRepository = commentRepository;
		this.communityService = communityService;
		this.authorService = authorService;
	}

	// ---------- Fil public ----------

	public List<PostResponse> listPublic(AuthUser authUser) {
		return toResponses(postRepository.findByCommunityIdIsNullOrderByCreatedAtDesc(), null, authUser);
	}

	public PostResponse createPublic(CreatePostRequest request, AuthUser authUser) {
		Post post = postRepository.save(new Post(request.title(), request.content(), authUser.id(), null));
		return toResponse(post, null, authUser);
	}

	// ---------- Posts d'une communaute ----------

	public List<PostResponse> listInCommunity(String communityId, AuthUser authUser) {
		Community community = communityService.findOrThrow(communityId);
		requireCanRead(community, authUser);
		return toResponses(postRepository.findByCommunityIdOrderByCreatedAtDesc(communityId), community, authUser);
	}

	public PostResponse createInCommunity(String communityId, CreatePostRequest request, AuthUser authUser) {
		Community community = communityService.findOrThrow(communityId);
		requireMember(community, authUser, "publier");
		Post post = postRepository.save(new Post(request.title(), request.content(), authUser.id(), communityId));
		return toResponse(post, community, authUser);
	}

	// ---------- Un post ----------

	public PostResponse get(String postId, AuthUser authUser) {
		Post post = findReadable(postId, authUser);
		return toResponse(post, communityOf(post), authUser);
	}

	public void delete(String postId, AuthUser authUser) {
		Post post = findReadable(postId, authUser);
		if (!canDelete(post, communityOf(post), authUser)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
					"Seul l'auteur, le créateur de la communauté ou un administrateur peut supprimer ce post.");
		}
		commentRepository.deleteByPostId(post.getId());
		postRepository.delete(post);
	}

	// ---------- Utilises aussi par CommentService ----------

	/** Trouve le post et verifie que l'utilisateur a le droit de le voir (404 / 403 sinon). */
	public Post findReadable(String postId, AuthUser authUser) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "Publication introuvable."));
		Community community = communityOf(post);
		if (community != null) {
			requireCanRead(community, authUser);
		}
		return post;
	}

	/** La communaute du post, ou null pour un post public. */
	public Community communityOf(Post post) {
		return post.isPublic() ? null : communityService.findOrThrow(post.getCommunityId());
	}

	/** Pour commenter un post de communaute, il faut etre membre. */
	public void requireCanComment(Post post, AuthUser authUser) {
		Community community = communityOf(post);
		if (community != null) {
			requireMember(community, authUser, "commenter");
		}
	}

	// ---------- Outils ----------

	private void requireCanRead(Community community, AuthUser authUser) {
		if (!community.isMember(authUser.id()) && !authUser.isAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "NOT_MEMBER",
					"Rejoignez la communauté pour voir ses publications.");
		}
	}

	private void requireMember(Community community, AuthUser authUser, String action) {
		if (!community.isMember(authUser.id())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "NOT_MEMBER",
					"Vous devez être membre de la communauté pour " + action + ".");
		}
	}

	private boolean canDelete(Post post, Community community, AuthUser authUser) {
		return post.getAuthorId().equals(authUser.id())
				|| authUser.isAdmin()
				|| (community != null && community.isOwner(authUser.id()));
	}

	private List<PostResponse> toResponses(List<Post> posts, Community community, AuthUser authUser) {
		Map<String, AuthorResponse> authors = authorService.findAuthors(posts.stream().map(Post::getAuthorId).toList());
		return posts.stream()
				.map(post -> toResponse(post, community, authUser, authorService.authorOf(authors, post.getAuthorId())))
				.toList();
	}

	private PostResponse toResponse(Post post, Community community, AuthUser authUser) {
		return toResponse(post, community, authUser, authorService.findAuthor(post.getAuthorId()));
	}

	private PostResponse toResponse(Post post, Community community, AuthUser authUser, AuthorResponse author) {
		return new PostResponse(post.getId(), post.getTitle(), post.getContent(), post.getCommunityId(), author,
				commentRepository.countByPostId(post.getId()), canDelete(post, community, authUser),
				post.getCreatedAt());
	}
}
