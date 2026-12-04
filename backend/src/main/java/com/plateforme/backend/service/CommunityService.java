package com.plateforme.backend.service;

import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.plateforme.backend.dto.CommunityResponse;
import com.plateforme.backend.dto.CreateCommunityRequest;
import com.plateforme.backend.dto.JoinCommunityRequest;
import com.plateforme.backend.dto.MemberResponse;
import com.plateforme.backend.exception.ApiException;
import com.plateforme.backend.model.Community;
import com.plateforme.backend.model.Post;
import com.plateforme.backend.model.PrivateCommunity;
import com.plateforme.backend.model.PublicCommunity;
import com.plateforme.backend.model.Role;
import com.plateforme.backend.repository.CommentRepository;
import com.plateforme.backend.repository.CommunityRepository;
import com.plateforme.backend.repository.PostRepository;
import com.plateforme.backend.repository.UserRepository;
import com.plateforme.backend.security.AuthUser;

/**
 * Regles des communautes :
 *  - seuls les etudiants, les enseignants (et l'admin de la plateforme) peuvent creer
 *    ou rejoindre une communaute ; le createur devient l'administrateur de la communaute ;
 *  - tout le monde voit la liste (les privees aussi, pour pouvoir les rejoindre) ;
 *  - publique : on la rejoint librement ;
 *  - privee : deux facons d'entrer, et il faut qu'il reste de la place (maxMembers) :
 *      1. donner la bonne cle (POST /join),
 *      2. envoyer une demande d'acces (POST /requests) que le createur accepte ou refuse ;
 *  - le createur peut retirer un membre ; il ne peut pas quitter sa communaute, il doit la supprimer ;
 *  - supprimer la communaute : le createur ou l'admin de la plateforme (ses posts et commentaires aussi).
 */
@Service
public class CommunityService {

	private final CommunityRepository communityRepository;
	private final UserRepository userRepository;
	private final PostRepository postRepository;
	private final CommentRepository commentRepository;
	private final PasswordEncoder passwordEncoder;

	public CommunityService(CommunityRepository communityRepository, UserRepository userRepository,
			PostRepository postRepository, CommentRepository commentRepository, PasswordEncoder passwordEncoder) {
		this.communityRepository = communityRepository;
		this.userRepository = userRepository;
		this.postRepository = postRepository;
		this.commentRepository = commentRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// ---------- Creer, lister, voir, supprimer ----------

	public CommunityResponse create(CreateCommunityRequest request, AuthUser authUser) {
		requireStudentOrProfessor(authUser, "créer une communauté");
		String name = request.name().trim();
		if (communityRepository.existsByName(name)) {
			throw nameAlreadyUsed();
		}

		Community community;
		if (request.isPrivate()) {
			if (request.joinKey() == null || request.joinKey().isBlank() || request.maxMembers() == null) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
						"Une communauté privée doit avoir une clé (joinKey) et un nombre maximum de membres (maxMembers).");
			}
			String hashedKey = passwordEncoder.encode(request.joinKey());
			community = new PrivateCommunity(name, request.description(), authUser.id(), hashedKey,
					request.maxMembers());
		} else {
			community = new PublicCommunity(name, request.description(), authUser.id());
		}

		try {
			return CommunityResponse.from(communityRepository.save(community), authUser.id());
		} catch (DuplicateKeyException e) {
			throw nameAlreadyUsed(); // deux creations en meme temps avec le meme nom
		}
	}

	public List<CommunityResponse> list(AuthUser authUser) {
		return communityRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(community -> CommunityResponse.from(community, authUser.id()))
				.toList();
	}

	public CommunityResponse get(String id, AuthUser authUser) {
		return CommunityResponse.from(findOrThrow(id), authUser.id());
	}

	public void delete(String id, AuthUser authUser) {
		Community community = findOrThrow(id);
		if (!community.isOwner(authUser.id()) && !authUser.isAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
					"Seul le créateur ou un administrateur peut supprimer cette communauté.");
		}
		// On supprime d'abord les commentaires des posts, puis les posts, puis la communaute.
		List<Post> posts = postRepository.findByCommunityId(id);
		commentRepository.deleteByPostIdIn(posts.stream().map(Post::getId).toList());
		postRepository.deleteAll(posts);
		communityRepository.delete(community);
	}

	// ---------- Entrer et sortir ----------

	/** Publique : sans corps. Privee : { "joinKey": "..." }. */
	public CommunityResponse join(String id, JoinCommunityRequest request, AuthUser authUser) {
		requireStudentOrProfessor(authUser, "rejoindre une communauté");
		Community community = findOrThrow(id);
		requireNotMember(community, authUser);

		if (community instanceof PrivateCommunity priv) {
			String key = request == null ? null : request.joinKey();
			if (key == null || !passwordEncoder.matches(key, priv.getJoinKey())) {
				throw new ApiException(HttpStatus.FORBIDDEN, "INVALID_JOIN_KEY", "La clé de la communauté est incorrecte.");
			}
			requireNotFull(priv);
		}

		community.addMember(authUser.id());
		community.removePendingRequest(authUser.id()); // s'il avait aussi fait une demande
		return CommunityResponse.from(communityRepository.save(community), authUser.id());
	}

	public CommunityResponse leave(String id, AuthUser authUser) {
		Community community = findOrThrow(id);
		if (!community.isMember(authUser.id())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "NOT_MEMBER", "Vous n'êtes pas membre de cette communauté.");
		}
		if (community.isOwner(authUser.id())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "OWNER_CANNOT_LEAVE",
					"Le créateur ne peut pas quitter sa communauté : il peut la supprimer.");
		}
		community.removeMember(authUser.id());
		return CommunityResponse.from(communityRepository.save(community), authUser.id());
	}

	// ---------- Demandes d'acces (communautes privees) ----------

	/** Un utilisateur demande a entrer dans une communaute privee. */
	public CommunityResponse requestAccess(String id, AuthUser authUser) {
		requireStudentOrProfessor(authUser, "rejoindre une communauté");
		Community community = findOrThrow(id);
		if (!(community instanceof PrivateCommunity priv)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "COMMUNITY_IS_PUBLIC",
					"Cette communauté est publique : rejoignez-la directement.");
		}
		requireNotMember(community, authUser);
		if (community.hasPendingRequest(authUser.id())) {
			throw new ApiException(HttpStatus.CONFLICT, "REQUEST_ALREADY_SENT", "Vous avez déjà envoyé une demande.");
		}
		requireNotFull(priv);

		community.addPendingRequest(authUser.id());
		return CommunityResponse.from(communityRepository.save(community), authUser.id());
	}

	/** Le createur voit les demandes en attente. */
	public List<MemberResponse> listRequests(String id, AuthUser authUser) {
		Community community = findOrThrow(id);
		requireOwner(community, authUser);
		return toMembers(community, community.getPendingRequestIds());
	}

	/** Le createur accepte une demande : le demandeur devient membre. */
	public List<MemberResponse> approveRequest(String id, String userId, AuthUser authUser) {
		Community community = findOrThrow(id);
		requireOwner(community, authUser);
		requirePendingRequest(community, userId);
		if (community instanceof PrivateCommunity priv) {
			requireNotFull(priv);
		}
		community.removePendingRequest(userId);
		community.addMember(userId);
		communityRepository.save(community);
		return toMembers(community, community.getPendingRequestIds());
	}

	/** Le createur refuse une demande. */
	public List<MemberResponse> rejectRequest(String id, String userId, AuthUser authUser) {
		Community community = findOrThrow(id);
		requireOwner(community, authUser);
		requirePendingRequest(community, userId);
		community.removePendingRequest(userId);
		communityRepository.save(community);
		return toMembers(community, community.getPendingRequestIds());
	}

	// ---------- Membres ----------

	/** La liste des membres : visible par les membres (et l'admin de la plateforme). */
	public List<MemberResponse> listMembers(String id, AuthUser authUser) {
		Community community = findOrThrow(id);
		if (!community.isMember(authUser.id()) && !authUser.isAdmin()) {
			throw new ApiException(HttpStatus.FORBIDDEN, "NOT_MEMBER",
					"Seuls les membres peuvent voir la liste des membres.");
		}
		return toMembers(community, community.getMemberIds());
	}

	/** Le createur retire un membre. */
	public List<MemberResponse> removeMember(String id, String userId, AuthUser authUser) {
		Community community = findOrThrow(id);
		requireOwner(community, authUser);
		if (community.isOwner(userId)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "OWNER_CANNOT_LEAVE",
					"Le créateur ne peut pas se retirer de sa communauté.");
		}
		if (!community.isMember(userId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Cet utilisateur n'est pas membre.");
		}
		community.removeMember(userId);
		communityRepository.save(community);
		return toMembers(community, community.getMemberIds());
	}

	// ---------- Outils ----------

	/** Utilise aussi plus tard par les publications (verifier qu'on est membre). */
	public Community findOrThrow(String id) {
		return communityRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMUNITY_NOT_FOUND",
						"Communauté introuvable."));
	}

	/** Transforme une liste d'ids en liste de personnes (un seul appel a MongoDB). */
	private List<MemberResponse> toMembers(Community community, List<String> userIds) {
		return userRepository.findAllById(userIds).stream()
				.map(user -> MemberResponse.from(user, community.isOwner(user.getId())))
				.toList();
	}

	private void requireStudentOrProfessor(AuthUser authUser, String action) {
		Role role = authUser.role();
		if (role != Role.STUDENT && role != Role.PROFESSOR && role != Role.ADMIN) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
					"Seuls les étudiants et les enseignants peuvent " + action + ".");
		}
	}

	private void requireOwner(Community community, AuthUser authUser) {
		if (!community.isOwner(authUser.id())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
					"Seul le créateur de la communauté peut faire cette action.");
		}
	}

	private void requireNotMember(Community community, AuthUser authUser) {
		if (community.isMember(authUser.id())) {
			throw new ApiException(HttpStatus.CONFLICT, "ALREADY_MEMBER", "Vous êtes déjà membre de cette communauté.");
		}
	}

	private void requireNotFull(PrivateCommunity community) {
		if (community.isFull()) {
			throw new ApiException(HttpStatus.CONFLICT, "COMMUNITY_FULL", "Cette communauté est complète.");
		}
	}

	private void requirePendingRequest(Community community, String userId) {
		if (!community.hasPendingRequest(userId)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "REQUEST_NOT_FOUND", "Aucune demande en attente pour cet utilisateur.");
		}
	}

	private ApiException nameAlreadyUsed() {
		return new ApiException(HttpStatus.CONFLICT, "COMMUNITY_NAME_TAKEN", "Ce nom de communauté est déjà utilisé.");
	}
}
