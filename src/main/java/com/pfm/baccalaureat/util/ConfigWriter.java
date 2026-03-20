package com.pfm.baccalaureat.util;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

public class ConfigWriter {

    public static void set(String key, String value) {
        setAll(Map.of(key, value));
    }

    public static void setAll(Map<String, String> values) {
        try {
            Path configPath = Config.getWritableConfigPath();
            Properties props = new Properties();
            if (Files.exists(configPath)) {
                try (var in = Files.newInputStream(configPath)) {
                    props.load(in);
                }
            }
            values.forEach(props::setProperty);

            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (OutputStream out = new FileOutputStream(configPath.toFile())) {
                props.store(out, "Updated by application");
            }

            Config.reload();

        } catch (Exception e) {
            throw new RuntimeException("Impossible de sauvegarder la configuration", e);
        }
    }
}
