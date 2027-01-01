package com.campusbook;

import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import com.campusbook.user.AccountAccess;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MigrationIntegrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private JdbcTemplate jdbc;

	@ParameterizedTest
	@ValueSource(booleans = {false, true})
	void migratesAndRestartsWithoutChangingHistory(boolean startAtV1) {
		String schema = "test_" + UUID.randomUUID().toString().replace("-", "");
		jdbc.execute("CREATE SCHEMA " + schema);
		try {
			String history = "SELECT * FROM " + schema + ".flyway_schema_history ORDER BY installed_rank";
			if (startAtV1) {
				var v1 = Flyway.configure().dataSource(dataSource).schemas(schema).target("1").load();
				assertThat(v1.migrate().migrationsExecuted).isEqualTo(1);
				assertThat(jdbc.queryForObject("SELECT to_regclass(?)", String.class, schema + ".refresh_tokens"))
						.isNull();
				seedAccount(schema);
			}
			var before = startAtV1 ? jdbc.queryForList(history) : List.of();

			try (var app = start(schema)) {
				verify(app, schema, startAtV1);
				if (!startAtV1) {
					seedAccount(schema);
				}
			}
			var migrated = jdbc.queryForList(history);
			assertThat(migrated).extracting(row -> row.get("version")).containsExactly("1", "2");
			assertThat(migrated).allSatisfy(row -> assertThat(row.get("success")).isEqualTo(true));
			assertThat(migrated.getFirst().get("checksum")).isEqualTo(1965890172);
			if (startAtV1) {
				assertThat(migrated.getFirst()).isEqualTo(before.getFirst());
			}

			try (var restarted = start(schema)) {
				verify(restarted, schema, true);
			}
			assertThat(jdbc.queryForList(history)).isEqualTo(migrated);
		}
		finally {
			jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
		}
	}

	private void seedAccount(String schema) {
		jdbc.update("""
				INSERT INTO %s.users(email, password_hash, display_name)
				VALUES ('existing@example.org', 'test-hash', 'A')
				""".formatted(schema));
		jdbc.update("""
				INSERT INTO %1$s.user_roles(user_id, role_id)
				SELECT u.id, r.id FROM %1$s.users u CROSS JOIN %1$s.roles r
				""".formatted(schema));
	}

	private ConfigurableApplicationContext start(String schema) {
		return new SpringApplicationBuilder(CampusBookApplication.class)
				.web(WebApplicationType.NONE)
				.run("--spring.datasource.hikari.schema=" + schema, "--spring.flyway.schemas=" + schema);
	}

	private void verify(ConfigurableApplicationContext app, String schema, boolean hasAccount) {
		assertThat(app.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
		app.getBean(Flyway.class).validate();
		var db = app.getBean(JdbcTemplate.class);
		assertThat(db.queryForObject("SELECT current_schema()", String.class)).isEqualTo(schema);
		assertThat(db.queryForList("SELECT code FROM roles", String.class)).containsExactlyInAnyOrder("USER", "ADMIN");
		assertThat(db.queryForList("SELECT indexname FROM pg_indexes WHERE schemaname = ? AND tablename = 'refresh_tokens'",
				String.class, schema)).containsExactlyInAnyOrder("pk_refresh_tokens", "uq_refresh_tokens_token_hash",
				"ix_refresh_tokens_user_id", "ix_refresh_tokens_expires_at");
		if (hasAccount) {
			var account = app.getBean(AccountAccess.class).findByEmail("existing@example.org").orElseThrow();
			assertThat(account.roles()).containsExactlyInAnyOrder("USER", "ADMIN");
		}
	}
}
