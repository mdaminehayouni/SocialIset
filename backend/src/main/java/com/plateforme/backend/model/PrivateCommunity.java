package com.plateforme.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Communaute privee (diagramme : "Private", avec key et nbMax).
 *  - joinKey   : la cle a donner pour entrer. Stockee HACHEE avec BCrypt, comme un mot de passe.
 *  - maxMembers : nombre maximum de membres (createur compris).
 */
@Document(collection = "communities")
public class PrivateCommunity extends Community {

	private String joinKey;
	private int maxMembers;

	public PrivateCommunity() {
		super();
	}

	public PrivateCommunity(String name, String description, String ownerId, String hashedJoinKey, int maxMembers) {
		super(name, description, true, ownerId);
		this.joinKey = hashedJoinKey;
		this.maxMembers = maxMembers;
	}

	public String getJoinKey() {
		return joinKey;
	}

	public int getMaxMembers() {
		return maxMembers;
	}

	public boolean isFull() {
		return getMemberIds().size() >= maxMembers;
	}
}
