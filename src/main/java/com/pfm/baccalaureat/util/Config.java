package com.pfm.baccalaureat.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class Config {

    private static final String CONFIG_OVERRIDE_PROPERTY = "baccalaureat.config.path";
    private static final String APP_DIRECTORY_NAME = ".baccalaureat-javafx";
    private static final String CONFIG_FILE_NAME = "config.properties";
    private static final Properties props = new Properties();

    static {
        reload();
    }

    private Config() {}

    public static synchronized void reload() {
        props.clear();

        Path configPath = getWritableConfigPath();
        ensureExternalConfigExists(configPath);

        if (Files.exists(configPath)) {
            try (InputStream in = Files.newInputStream(configPath)) {
                props.load(in);
                return;
            } catch (IOException e) {
                throw new RuntimeException("Erreur chargement config.properties", e);
            }
        }

        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in == null) throw new RuntimeException("config.properties introuvable");
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Erreur chargement config.properties", e);
        }
    }

    public static synchronized Path getWritableConfigPath() {
        String override = System.getProperty(CONFIG_OVERRIDE_PROPERTY);
        if (override != null && !override.isBlank()) {
            return Path.of(override.trim());
        }

        return Path.of(System.getProperty("user.home"), APP_DIRECTORY_NAME, CONFIG_FILE_NAME);
    }

    private static void ensureExternalConfigExists(Path configPath) {
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(configPath)) {
                try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
                    if (in == null) {
                        throw new RuntimeException("config.properties introuvable");
                    }
                    Files.copy(in, configPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'initialiser la configuration externe", e);
        }
    }

    // méthode existante (inchangée)
    public static synchronized String get(String key) {
        String v = props.getProperty(key);
        if (v == null) throw new IllegalArgumentException("Clé manquante: " + key);
        return v.trim();
    }

    // MÉTHODE AJOUTÉE (pour RELAX / STRICT)
    public static synchronized String getOrDefault(String key, String defaultValue) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) {
            return defaultValue;
        }
        return v.trim();
    }
}
