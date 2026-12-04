package com.plateforme.backend.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

/**
 * Verifie que la base MongoDB repond, en lui envoyant la commande "ping".
 */
@Service
public class HealthService {

	private final MongoTemplate mongoTemplate;

	// Injection par constructeur : Spring fournit automatiquement le MongoTemplate
	public HealthService(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	/** Renvoie true si MongoDB repond au ping, false sinon. */
	public boolean isDatabaseUp() {
		try {
			Document result = mongoTemplate.executeCommand(new Document("ping", 1));
			return result.get("ok") instanceof Number ok && ok.doubleValue() == 1.0;
		} catch (RuntimeException e) {
			return false;
		}
	}

	public String databaseName() {
		return mongoTemplate.getDb().getName();
	}
}
