package com.plateforme.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.plateforme.backend.model.Student;
import com.plateforme.backend.model.User;

/**
 * Envoie de vraies requetes HTTP (simulees par MockMvc) aux routes register et login,
 * et verifie les codes de statut et le JSON renvoye.
 * Necessite MongoDB demarre en local. Les comptes de test sont supprimes apres chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {

	private static final String EMAIL = "amira@test.auth.local";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private MongoTemplate mongoTemplate;

	@AfterEach
	void cleanUp() {
		mongoTemplate.remove(Query.query(Criteria.where("email").regex("@test\\.auth\\.local$")), "users");
	}

	private ResultActions postJson(String url, String json) throws Exception {
		return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private String registerJson(String email, String role) {
		return """
				{ "firstName": "Amira", "lastName": "Ben Salah", "email": "%s",
				  "password": "MotDePasse123!", "role": "%s" }
				""".formatted(email, role);
	}

	@Test
	void registerStudentReturns201WithoutPassword() throws Exception {
		postJson("/api/v1/auth/register", registerJson("Amira@test.auth.local", "STUDENT"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.role").value("STUDENT"))
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.password").doesNotExist());

		User saved = mongoTemplate.findOne(Query.query(Criteria.where("email").is(EMAIL)), User.class);
		assertThat(saved).isInstanceOf(Student.class);
		assertThat(saved.getPassword()).startsWith("$2").isNotEqualTo("MotDePasse123!");   // hash BCrypt
	}

	@Test
	void registerWithoutRoleGivesUser() throws Exception {
		postJson("/api/v1/auth/register", """
				{ "firstName": "Amira", "lastName": "Ben Salah", "email": "%s", "password": "MotDePasse123!" }
				""".formatted(EMAIL))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	void registerAsAdminIsRefused() throws Exception {
		postJson("/api/v1/auth/register", registerJson(EMAIL, "ADMIN"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
	}

	@Test
	void registerWithInvalidDataReturns400() throws Exception {
		postJson("/api/v1/auth/register", """
				{ "firstName": "A", "lastName": "Ben Salah", "email": "pas-un-email", "password": "court" }
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
	}

	@Test
	void registerTwiceWithSameEmailReturns409() throws Exception {
		postJson("/api/v1/auth/register", registerJson(EMAIL, "STUDENT")).andExpect(status().isCreated());

		postJson("/api/v1/auth/register", registerJson(EMAIL, "STUDENT"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.error.code").value("EMAIL_ALREADY_USED"));
	}

	@Test
	void loginWithGoodPasswordReturns200() throws Exception {
		postJson("/api/v1/auth/register", registerJson(EMAIL, "STUDENT")).andExpect(status().isCreated());

		postJson("/api/v1/auth/login", """
				{ "email": "%s", "password": "MotDePasse123!" }
				""".formatted(EMAIL))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(EMAIL))
				.andExpect(jsonPath("$.role").value("STUDENT"));
	}

	@Test
	void loginWithWrongPasswordReturns401() throws Exception {
		postJson("/api/v1/auth/register", registerJson(EMAIL, "STUDENT")).andExpect(status().isCreated());

		postJson("/api/v1/auth/login", """
				{ "email": "%s", "password": "MauvaisMdp" }
				""".formatted(EMAIL))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));
	}
}
