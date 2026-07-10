package banking.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

public class DatabaseConfig {
    private static final String PROPERTIES_FILE = "database.properties";

    private final String JDBC_URL;
    private final String USERNAME;
    private final String PASSWORD;

    public DatabaseConfig() {
        Properties properties = loadProperties();

        JDBC_URL = firstNonBlank(System.getenv("DB_URL"), properties.getProperty("jdbc.url"));
        USERNAME = firstNonBlank(System.getenv("DB_USERNAME"), properties.getProperty("jdbc.username"));
        PASSWORD = firstNonBlank(System.getenv("DB_PASSWORD"), properties.getProperty("jdbc.password"));

        validate();
    }

    public DatabaseConfig(String url, String username, String password) {
        JDBC_URL = Objects.requireNonNull(url, "url");
        USERNAME = Objects.requireNonNull(username, "username");
        PASSWORD = Objects.requireNonNull(password, "password");
    }

    private void validate() {
        if (JDBC_URL.isBlank()) {
            throw new IllegalArgumentException("Walang value yung jdbc url natin, yow");
        }

        if (USERNAME.isBlank()) {
            throw new IllegalArgumentException("Walang value yung username, brad");
        }
    }

    private static String firstNonBlank(String envValue, String propertyValue) {
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        return propertyValue != null ?  propertyValue.trim() : "";
    }

    public static Properties loadProperties() {
        Properties properties = new Properties();

        try(InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to load property file" + PROPERTIES_FILE, ex);
        }

        return properties;
    }

    public String getJDBC_URL() {
        return JDBC_URL;
    }

    public String getUSERNAME() {
        return USERNAME;
    }

    public String getPASSWORD() {
        return PASSWORD;
    }
}