package com.plateforme.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.AuthorResponse;
import com.plateforme.backend.dto.CommentResponse;
import com.plateforme.backend.dto.CreateCommentRequest;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.Comment;
import com.plateforme.backend.model.Community;
import com.plateforme.backend.model.Post;
import com.plateforme.backend.repository.CommentRepository;
import com.plateforme.backend.security.AuthUser;

/**
 * Regles des commentaires :
 *  - on peut lire les commentaires d'un post si on peut lire le post ;
 *  - commenter un post public : tout utilisateur connecte ; un post de communaute : les membres ;
 *  - supprimer : l'auteur du commentaire, l'auteur du post, le createur de la communaute ou l'admin.
 */
@Service
public class CommentService {

	private final CommentRepository commentRepository;
	private final PostService postService;
	private final AuthorService authorService;

	public CommentService(CommentRepository commentRepository, PostService postService, AuthorService authorService) {
		this.commentRepository = commentRepository;
		this.postService = postService;
		this.authorService = authorService;
	}

	public List<CommentResponse> list(String postId, AuthUser authUser) {
		Post post = postService.findReadable(postId, authUser);
		Community community = postService.communityOf(post);
		List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
		Map<String, AuthorResponse> authors = authorService.findAuthors(comments.stream().map(Comment::getAuthorId).toList());
		return comments.stream()
				.map(c -> toResponse(c, post, community, authUser, authorService.authorOf(authors, c.getAuthorId())))
				.toList();
	}

	public CommentResponse create(String postId, CreateCommentRequest request, AuthUser authUser) {
		Post post = postService.findReadable(postId, authUser);
		postService.requireCanComment(post, authUser);
		Comment comment = commentRepository.save(new Comment(request.content(), authUser.id(), postId));
		return toResponse(comment, post, postService.communityOf(post), authUser,
				authorService.findAuthor(authUser.id()));
	}

	public void delete(String commentId, AuthUser authUser) {
		Comment comment = commentRepository.findById(commentId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "Commentaire introuvable."));
		Post post = postService.findReadable(comment.getPostId(), authUser);
		if (!canDelete(comment, post, postService.communityOf(post), authUser)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Vous ne pouvez pas supprimer ce commentaire.");
		}
		commentRepository.delete(comment);
	}

	private boolean canDelete(Comment comment, Post post, Community community, AuthUser authUser) {
		String me = authUser.id();
		return comment.getAuthorId().equals(me)
				|| post.getAuthorId().equals(me)
				|| authUser.isAdmin()
				|| (community != null && community.isOwner(me));
	}

	private CommentResponse toResponse(Comment comment, Post post, Community community, AuthUser authUser,
			AuthorResponse author) {
		return new CommentResponse(comment.getId(), comment.getContent(), comment.getPostId(), author,
				canDelete(comment, post, community, authUser), comment.getCreatedAt());
	}
}
