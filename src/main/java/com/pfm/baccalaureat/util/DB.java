package com.pfm.baccalaureat.util;

import java.sql.*;

public final class DB {
    private DB(){}

    public static Connection getConnection() throws SQLException {
        String url = Config.get("db.url");
        return DriverManager.getConnection(url);
    }

    // Appeler une fois au démarrage (MainApp) pour créer les tables
    public static void init() {
        String sqlCategory = """
            CREATE TABLE IF NOT EXISTS category (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL UNIQUE
            );
        """;

        String sqlValidated = """
            CREATE TABLE IF NOT EXISTS validated_word (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              word TEXT NOT NULL,
              letter TEXT NOT NULL,
              category_id INTEGER NOT NULL,
              validated_at TEXT NOT NULL DEFAULT (datetime('now')),
              UNIQUE(word, letter, category_id),
              FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE CASCADE
            );
        """;

        try (Connection c = getConnection();
             Statement st = c.createStatement()) {
            st.execute(sqlCategory);
            st.execute(sqlValidated);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur init DB", e);
        }
    }
}
