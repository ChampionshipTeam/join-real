package ru.championship.joinreal.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
public class AuthLiquibaseTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.yaml");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldApplyAllLiquibaseMigrationsSuccessfully() {
        Integer migrationCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*) 
            FROM databasechangelog 
            WHERE id IN ('001-create-auth-credentials', '002-add-refresh-token')
            """, Integer.class);

        assertThat(migrationCount)
                .as("Должны быть применены обе миграции Liquibase")
                .isEqualTo(2);

        assertTableExists("auth_credentials");
        assertTableExists("user_sessions");

        assertColumnExists("auth_credentials", "user_id");
        assertColumnExists("auth_credentials", "email");
        assertColumnExists("auth_credentials", "password_hash");

        assertThat(isPrimaryKey("auth_credentials", "user_id")).isTrue();
        assertThat(isUniqueConstraint("auth_credentials", "email")).isTrue();

        assertColumnExists("user_sessions", "refresh_token");
        assertColumnExists("user_sessions", "user_id");
        assertColumnExists("user_sessions", "expiry_date");

        assertThat(isPrimaryKey("user_sessions", "refresh_token")).isTrue();

        assertThat(indexExists("user_sessions", "idx_user_sessions_user_id")).isTrue();

        System.out.println("Liquibase migrations for auth-service applied successfully and all structures are correct!");
    }

    private void assertTableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = LOWER(?)",
                Integer.class, tableName);
        assertThat(count).as("Таблица %s должна существовать", tableName).isGreaterThan(0);
    }

    private void assertColumnExists(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) 
                FROM information_schema.columns 
                WHERE table_name = LOWER(?) AND column_name = LOWER(?)
                """, Integer.class, tableName, columnName);
        assertThat(count).as("Колонка %s в таблице %s должна существовать", columnName, tableName).isGreaterThan(0);
    }

    private boolean isPrimaryKey(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) 
                FROM information_schema.table_constraints tc
                JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name
                WHERE tc.table_name = LOWER(?) 
                  AND kcu.column_name = LOWER(?)
                  AND tc.constraint_type = 'PRIMARY KEY'
                """, Integer.class, tableName, columnName);
        return count > 0;
    }

    private boolean isUniqueConstraint(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) 
                FROM information_schema.table_constraints tc
                JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name
                WHERE tc.table_name = LOWER(?) 
                  AND kcu.column_name = LOWER(?)
                  AND tc.constraint_type = 'UNIQUE'
                """, Integer.class, tableName, columnName);
        return count > 0;
    }

    private boolean indexExists(String tableName, String indexName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) 
                FROM pg_indexes 
                WHERE tablename = LOWER(?) AND indexname = LOWER(?)
                """, Integer.class, tableName, indexName);
        return count > 0;
    }
}