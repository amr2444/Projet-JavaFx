package com.pfm.baccalaureat;

import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.DB;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public final class TestDatabaseSupport {

    private static Path testConfigPath;

    private TestDatabaseSupport() {
    }

    public static Path prepareIsolatedDatabase() throws Exception {
        Path dbFile = Files.createTempFile("baccalaureat-test-", ".db");
        ensureTestConfigPath();
        Properties props = getConfigProperties();
        props.setProperty("db.url", "jdbc:sqlite:" + dbFile.toAbsolutePath().toString().replace('\\', '/'));
        props.setProperty("validation.mode", "RELAX");
        props.setProperty("validation.language", "FR");
        props.setProperty("solo.duration", "60");
        props.setProperty("score.valid", "10");
        props.setProperty("score.unique", "20");
        props.setProperty("api.dictionary.url.fr", "https://example.test/fr/{word}");
        props.setProperty("api.dictionary.url.en", "https://example.test/{word}");
        props.setProperty("api.wikidata.search", "https://example.test/{query}");
        DB.init();
        return dbFile;
    }

    public static Path getTestConfigPath() throws Exception {
        ensureTestConfigPath();
        return testConfigPath;
    }

    public static Category createCategory(String name) throws Exception {
        try (Connection cn = DB.getConnection();
             PreparedStatement insert = cn.prepareStatement("INSERT INTO category(name) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, name);
            insert.executeUpdate();

            try (ResultSet keys = insert.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Category(keys.getInt(1), name);
                }
            }
        }

        try (Connection cn = DB.getConnection();
             PreparedStatement query = cn.prepareStatement("SELECT id FROM category WHERE name = ?")) {
            query.setString(1, name);
            try (ResultSet rs = query.executeQuery()) {
                if (rs.next()) {
                    return new Category(rs.getInt(1), name);
                }
            }
        }

        throw new IllegalStateException("Categorie introuvable: " + name);
    }

    public static void setConfigValue(String key, String value) throws Exception {
        getConfigProperties().setProperty(key, value);
    }

    private static Properties getConfigProperties() throws Exception {
        Field propsField = Config.class.getDeclaredField("props");
        propsField.setAccessible(true);
        return (Properties) propsField.get(null);
    }

    private static void ensureTestConfigPath() throws Exception {
        if (testConfigPath == null) {
            testConfigPath = Files.createTempDirectory("baccalaureat-config-").resolve("config.properties");
            System.setProperty("baccalaureat.config.path", testConfigPath.toString());
            Config.reload();
        }
    }
}
