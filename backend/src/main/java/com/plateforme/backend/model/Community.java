package com.plateforme.backend.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Classe parente du diagramme UML : une communaute.
 *
 * Comme pour les utilisateurs, les deux sous-classes (PublicCommunity et PrivateCommunity)
 * sont rangees dans la MEME collection "communities", et Spring ajoute "_class".
 *
 * Les membres sont une liste d'ids d'utilisateurs (une "reference" vers la collection users).
 * Le createur (ownerId) est l'administrateur de la communaute, et il est aussi membre.
 * pendingRequestIds : les utilisateurs qui ont demande a entrer dans une communaute privee,
 * en attente de la decision du createur.
 */
@Document(collection = "communities")
public abstract class Community {

	@Id
	private String id;
	@Indexed(unique = true)
	private String name;
	private String description;
	private boolean isPrivate;
	private String ownerId;
	private List<String> memberIds = new ArrayList<>();
	private List<String> pendingRequestIds = new ArrayList<>();
	@CreatedDate
	private Instant createdAt;

	protected Community() {
	}

	protected Community(String name, String description, boolean isPrivate, String ownerId) {
		this.name = name.trim();
		this.description = description == null ? null : description.trim();
		this.isPrivate = isPrivate;
		this.ownerId = ownerId;
		this.memberIds.add(ownerId); // le createur est le premier membre
	}

	public boolean isMember(String userId) {
		return memberIds.contains(userId);
	}

	public void addMember(String userId) {
		if (!isMember(userId)) {
			memberIds.add(userId);
		}
	}

	public void removeMember(String userId) {
		memberIds.remove(userId);
	}

	public boolean hasPendingRequest(String userId) {
		return getPendingRequestIds().contains(userId);
	}

	public void addPendingRequest(String userId) {
		if (!hasPendingRequest(userId)) {
			getPendingRequestIds().add(userId);
		}
	}

	public void removePendingRequest(String userId) {
		getPendingRequestIds().remove(userId);
	}

	public boolean isOwner(String userId) {
		return ownerId.equals(userId);
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public boolean isPrivate() {
		return isPrivate;
	}

	public String getOwnerId() {
		return ownerId;
	}

	public List<String> getMemberIds() {
		return memberIds;
	}

	/** Les anciens documents n'ont pas ce champ : on renvoie une liste vide au lieu de null. */
	public List<String> getPendingRequestIds() {
		if (pendingRequestIds == null) {
			pendingRequestIds = new ArrayList<>();
		}
		return pendingRequestIds;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
