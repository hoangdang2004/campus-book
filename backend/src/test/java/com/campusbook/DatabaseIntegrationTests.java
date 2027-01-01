package com.campusbook;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DatabaseIntegrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void connectsToPostgreSql() throws SQLException {
		try (var connection = dataSource.getConnection()) {
			assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
		}
		assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
		assertThat(jdbc.queryForObject("SHOW TIME ZONE", String.class)).isEqualTo("UTC");
	}

	@Test
	void recordsInitialMigrationOnce() {
		assertThat(jdbc.queryForList("""
				SELECT success FROM public.flyway_schema_history WHERE version = '1'
				""", Boolean.class)).containsExactly(true);
	}

	@Test
	void createsAccountTablesAndReferenceRoles() {
		assertThat(jdbc.queryForList("""
				SELECT table_name FROM information_schema.tables
				WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
				""", String.class)).contains("flyway_schema_history", "universities", "majors",
				"users", "roles", "user_roles");
		assertThat(jdbc.queryForList("SELECT code FROM public.roles", String.class))
				.containsExactlyInAnyOrder("USER", "ADMIN");
	}

	@Test
	void enforcesAccountKeysAndReferences() {
		var keys = jdbc.queryForList("""
				SELECT t.relname || ' ' || pg_get_constraintdef(c.oid)
				FROM pg_constraint c
				JOIN pg_class t ON t.oid = c.conrelid
				WHERE t.relnamespace = 'public'::regnamespace AND c.contype IN ('p', 'u', 'f')
				""", String.class);

		assertThat(keys).contains(
				"universities PRIMARY KEY (id)",
				"universities UNIQUE (code)",
				"majors PRIMARY KEY (id)",
				"majors UNIQUE (university_id, code)",
				"majors FOREIGN KEY (university_id) REFERENCES universities(id) ON DELETE RESTRICT",
				"users PRIMARY KEY (id)",
				"users UNIQUE (email)",
				"users FOREIGN KEY (university_id) REFERENCES universities(id) ON DELETE RESTRICT",
				"users FOREIGN KEY (major_id) REFERENCES majors(id) ON DELETE RESTRICT",
				"roles PRIMARY KEY (id)",
				"roles UNIQUE (code)",
				"user_roles PRIMARY KEY (user_id, role_id)",
				"user_roles FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE",
				"user_roles FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE");
	}

}
