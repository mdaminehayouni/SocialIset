package com.plateforme.backend.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

/**
 * Verifie que User, Student, Prof et Admin sont bien ranges dans la collection "users",
 * avec le bon role, et relus avec la bonne classe Java.
 * Necessite MongoDB demarre en local. Les documents de test sont supprimes apres chaque test.
 */
@SpringBootTest
class UserModelTests {

	private static final String TEST_DOMAIN = "@test.model.local";

	@Autowired
	private MongoTemplate mongoTemplate;

	@AfterEach
	void cleanUp() {
		mongoTemplate.remove(Query.query(Criteria.where("email").regex("@test\\.model\\.local$")), "users");
	}

	@Test
	void allUserTypesUseTheUsersCollection() {
		assertThat(mongoTemplate.getCollectionName(User.class)).isEqualTo("users");
		assertThat(mongoTemplate.getCollectionName(Student.class)).isEqualTo("users");
		assertThat(mongoTemplate.getCollectionName(Prof.class)).isEqualTo("users");
		assertThat(mongoTemplate.getCollectionName(Admin.class)).isEqualTo("users");
	}

	@Test
	void eachSubclassHasItsRoleAndIsReadBackWithItsClass() {
		Student student = mongoTemplate.save(new Student("Amira", "Ben Salah", "Amira" + TEST_DOMAIN, "hash"));
		Admin admin = mongoTemplate.save(new Admin("Sami", "Trabelsi", "sami" + TEST_DOMAIN, "hash"));

		User readStudent = mongoTemplate.findById(student.getId(), User.class);
		User readAdmin = mongoTemplate.findById(admin.getId(), User.class);

		assertThat(readStudent).isInstanceOf(Student.class);
		assertThat(readStudent.getRole()).isEqualTo(Role.STUDENT);
		assertThat(readStudent.getEmail()).isEqualTo("amira" + TEST_DOMAIN);   // passe en minuscules
		assertThat(readStudent.getCreatedAt()).isNotNull();                    // rempli par l'audit

		assertThat(readAdmin).isInstanceOf(Admin.class).isInstanceOf(Prof.class);
		assertThat(readAdmin.getRole()).isEqualTo(Role.ADMIN);
	}

	@Test
	void emailHasAUniqueIndex() {
		boolean hasUniqueEmailIndex = mongoTemplate.indexOps("users").getIndexInfo().stream()
				.anyMatch(index -> index.isUnique() && index.isIndexForFields(List.of("email")));
		assertThat(hasUniqueEmailIndex).isTrue();
	}
}
