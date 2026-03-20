package com.pfm.baccalaureat.model.dao;

import com.pfm.baccalaureat.model.entities.Category;
import com.pfm.baccalaureat.util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLiteCategoryDAO implements CategoryDAO {

    @Override
    public void add(Category c) {
        String sql = "INSERT INTO category(name) VALUES(?)";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur add category", e);
        }
    }

    @Override
    public void update(Category c) {
        String sql = "UPDATE category SET name=? WHERE id=?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setInt(2, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur update category", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM category WHERE id=?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur delete category", e);
        }
    }

    @Override
    public List<Category> getAll() {
        String sql = "SELECT id, name FROM category ORDER BY name";
        List<Category> res = new ArrayList<>();
        try (Connection cn = DB.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                res.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
            return res;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur getAll category", e);
        }
    }
}
