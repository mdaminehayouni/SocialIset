package com.plateforme.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Active l'audit MongoDB : remplit automatiquement les champs
 * annotes @CreatedDate et @LastModifiedDate (createdAt, updatedAt).
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
