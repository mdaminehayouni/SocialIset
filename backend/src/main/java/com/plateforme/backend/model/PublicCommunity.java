package com.plateforme.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;

/** Communaute publique (diagramme : "public") : tout le monde peut la rejoindre. */
@Document(collection = "communities")
public class PublicCommunity extends Community {

	public PublicCommunity() {
		super();
	}

	public PublicCommunity(String name, String description, String ownerId) {
		super(name, description, false, ownerId);
	}
}
