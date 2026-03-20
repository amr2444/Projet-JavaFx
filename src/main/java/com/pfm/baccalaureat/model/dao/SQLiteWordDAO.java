package com.pfm.baccalaureat.model.dao;

import com.pfm.baccalaureat.util.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SQLiteWordDAO implements WordDAO {

    @Override
    public boolean exists(String word, String letter, int categoryId) {
        String sql = "SELECT 1 FROM validated_word WHERE word=? AND letter=? AND category_id=? LIMIT 1";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, word);
            ps.setString(2, letter);
            ps.setInt(3, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur exists validated_word", e);
        }
    }

    @Override
    public void insert(String word, String letter, int categoryId) {
        String sql = "INSERT INTO validated_word(word, letter, category_id) VALUES(?,?,?)";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, word);
            ps.setString(2, letter);
            ps.setInt(3, categoryId);
            ps.executeUpdate();
        } catch (SQLException e) {
        }
    }

    @Override
    public int clearAll() {
        String sql = "DELETE FROM validated_word";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'effacement du cache", e);
        }
    }
}
