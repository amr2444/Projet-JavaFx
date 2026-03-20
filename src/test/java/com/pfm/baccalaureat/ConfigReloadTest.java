package com.pfm.baccalaureat;

import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.ConfigWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigReloadTest {

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseSupport.prepareIsolatedDatabase();
    }

    @Test
    void rechargeLaConfigurationApresSauvegarde() throws Exception {
        Path configPath = TestDatabaseSupport.getTestConfigPath();
        String originalContent = Files.readString(configPath);

        try {
            Map<String, String> values = new LinkedHashMap<>();
            values.put("validation.language", "EN");
            values.put("api.dictionary.url.fr", "https://reload.test/fr/{word}");
            values.put("api.dictionary.url.en", "https://reload.test/en/{word}");
            ConfigWriter.setAll(values);

            assertEquals("EN", Config.getOrDefault("validation.language", "FR"));
            assertEquals("https://reload.test/fr/{word}", Config.getOrDefault("api.dictionary.url.fr", ""));
            assertEquals("https://reload.test/en/{word}", Config.getOrDefault("api.dictionary.url.en", ""));
        } finally {
            Files.writeString(configPath, originalContent);
            Config.reload();
        }
    }
}
