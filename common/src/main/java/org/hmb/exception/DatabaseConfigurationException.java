package org.hmb.exception;

/**
 * The database connection settings are missing or invalid (for example {@code DB_PORT} is not set, or the database
 * secret cannot be read). The message names the setting but never contains a value, so handlers may return it to the
 * client.
 */
public class DatabaseConfigurationException extends IllegalStateException {

    public DatabaseConfigurationException(String message) {
        super(message);
    }

    public DatabaseConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
