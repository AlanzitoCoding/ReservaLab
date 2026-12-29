/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.core;

import br.edu.ifba.inf008.interfaces.IDatabaseController;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseController implements IDatabaseController {

    private static final String PERSISTENCE_UNIT = "labReservationsPU";
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final String DEFAULT_PORT = "3310";
    private static final String DEFAULT_DB = "lab_reservations";
    private static final String DEFAULT_USER = "inf008";
    private static final String DEFAULT_PASSWORD = "inf008_local";

    private static final int MAX_ATTEMPTS = 10;
    private static final Duration RETRY_DELAY = Duration.ofSeconds(2);

    private EntityManagerFactory emf;

    @Override
    public synchronized void connect() {
        if (emf != null && emf.isOpen()) {
            return;
        }

        Map<String, String> env = loadConfig();

        String host = env.getOrDefault("INF008_DB_HOST", DEFAULT_HOST);
        String port = env.getOrDefault("INF008_DB_PORT", DEFAULT_PORT);
        String dbName = env.getOrDefault("INF008_DB_NAME", DEFAULT_DB);
        String user = env.getOrDefault("INF008_DB_USER", DEFAULT_USER);
        String password = env.getOrDefault("INF008_DB_PASSWORD", DEFAULT_PASSWORD);

        String url = env.getOrDefault(
                "INF008_DB_URL",
                "jdbc:mariadb://" + host + ":" + port + "/" + dbName
                        + "?useUnicode=true&characterEncoding=UTF-8"
        );

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.driver", "org.mariadb.jdbc.Driver");
        properties.put("jakarta.persistence.jdbc.url", url);
        properties.put("jakarta.persistence.jdbc.user", user);
        properties.put("jakarta.persistence.jdbc.password", password);
        properties.put("hibernate.jdbc.time_zone", "UTC");

        this.emf = createFactoryWithRetry(properties);
    }

    public synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            connect();
        }
        return emf;
    }

    public synchronized void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }

    private EntityManagerFactory createFactoryWithRetry(Map<String, Object> properties) {
        RuntimeException lastException = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            EntityManagerFactory candidate = null;
            try {
                candidate = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, properties);
                try (EntityManager em = candidate.createEntityManager()) {
                    em.createNativeQuery("SELECT 1").getSingleResult();
                }
                return candidate;
            } catch (RuntimeException ex) {
                lastException = ex;
                if (candidate != null && candidate.isOpen()) {
                    candidate.close();
                }
                if (attempt == MAX_ATTEMPTS) {
                    break;
                }
                sleepQuietly(RETRY_DELAY);
            }
        }

        throw new IllegalStateException(
                "Failed to connect to MariaDB after " + MAX_ATTEMPTS + " attempts.",
                lastException
        );
    }

    private Map<String, String> loadConfig() {
        Map<String, String> config = new HashMap<>();

        List<Path> candidates = List.of(
                Path.of("docker/.env"),
                Path.of("../docker/.env"),
                Path.of(".env")
        );

        for (Path path : candidates) {
            if (Files.isRegularFile(path)) {
                readDotEnv(path, config);
                break;
            }
        }

        // Variáveis de ambiente reais sempre têm prioridade sobre o .env
        overrideFromEnv(config, "INF008_DB_HOST");
        overrideFromEnv(config, "INF008_DB_PORT");
        overrideFromEnv(config, "INF008_DB_NAME");
        overrideFromEnv(config, "INF008_DB_USER");
        overrideFromEnv(config, "INF008_DB_PASSWORD");
        overrideFromEnv(config, "INF008_DB_URL");

        return config;
    }

    private void overrideFromEnv(Map<String, String> config, String key) {
        String value = System.getenv(key);
        if (value != null && !value.isBlank()) {
            config.put(key, value.trim());
        }
    }

    private void readDotEnv(Path path, Map<String, String> target) {
        try {
            for (String rawLine : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIndex = line.indexOf('=');
                if (eqIndex <= 0) {
                    continue;
                }
                String key = line.substring(0, eqIndex).trim();
                String value = line.substring(eqIndex + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                target.putIfAbsent(key, value);
            }
        } catch (IOException ignored) {
            // Mantém fallback para variáveis de ambiente e padrões locais
        }
    }

    private void sleepQuietly(Duration delay) {
        try {
            Thread.sleep(delay.toMillis());
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for database connection.", ie);
        }
    }
}