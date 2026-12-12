package org.hmb.config;

import org.hmb.exception.ApiException;
import org.hmb.exception.DatabaseConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseConfigTest {

    private static Map<String, String> env() {
        Map<String, String> env = new HashMap<>();
        env.put("DB_HOST", "db.internal");
        env.put("DB_PORT", "3306");
        env.put("DB_NAME", "hiremebot_db_v1");
        env.put("DB_USERNAME", "user");
        env.put("DB_PASSWORD", "s3cr3t");
        return env;
    }

    @Test
    void aMissingPortIsAnErrorNotADefault() {
        Map<String, String> env = env();
        env.remove("DB_PORT");
        DatabaseConfigurationException e = assertThrows(DatabaseConfigurationException.class,
                () -> DatabaseConfig.create(env));
        assertEquals("Database configuration is incomplete: DB_PORT is not set.", e.getMessage());
    }

    @Test
    void aBlankPortIsAnErrorNotADefault() {
        Map<String, String> env = env();
        env.put("DB_PORT", " ");
        assertEquals("Database configuration is incomplete: DB_PORT is not set.",
                assertThrows(DatabaseConfigurationException.class, () -> DatabaseConfig.create(env)).getMessage());
    }

    @Test
    void aNonNumericPortIsAnErrorThatDoesNotEchoTheValue() {
        Map<String, String> env = env();
        env.put("DB_PORT", "abc");
        DatabaseConfigurationException e = assertThrows(DatabaseConfigurationException.class,
                () -> DatabaseConfig.create(env));
        assertEquals("Database configuration is invalid: DB_PORT must be a number.", e.getMessage());
        assertFalse(e.getMessage().contains("abc"));
    }

    @Test
    void theOtherRequiredSettingsAreReportedByName() {
        for (String key : new String[] {"DB_HOST", "DB_NAME", "DB_USERNAME", "DB_PASSWORD"}) {
            Map<String, String> env = env();
            env.remove(key);
            assertEquals("Database configuration is incomplete: " + key + " is not set.",
                    assertThrows(DatabaseConfigurationException.class, () -> DatabaseConfig.create(env))
                            .getMessage());
        }
    }

    @Test
    void theApiErrorCarriesTheMessageForTheFrontend() {
        ApiException api = ApiException.databaseConfiguration(
                new DatabaseConfigurationException("Database configuration is incomplete: DB_PORT is not set."));
        assertEquals(500, api.getStatusCode());
        assertEquals("DATABASE_CONFIGURATION_ERROR", api.getErrorCode());
        assertEquals("Database configuration is incomplete: DB_PORT is not set.", api.getMessage());
    }
}
