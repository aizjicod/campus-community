package com.campuscommunity.dao;

import com.campuscommunity.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Example DAO. The service passes in the connection, so several DAO calls
 * can share one transaction.
 */
public class CategoryDao {

    private static final String FIND_ALL =
            "SELECT id, name, description, sort_order, created_at, updated_at "
            + "FROM categories ORDER BY sort_order, id";

    public List<Category> findAll(Connection connection) throws SQLException {
        List<Category> categories = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(FIND_ALL);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                categories.add(mapRow(rows));
            }
        }
        return categories;
    }

    private Category mapRow(ResultSet rows) throws SQLException {
        Category category = new Category();
        category.setId(rows.getLong("id"));
        category.setName(rows.getString("name"));
        category.setDescription(rows.getString("description"));
        category.setSortOrder(rows.getInt("sort_order"));
        category.setCreatedAt(rows.getTimestamp("created_at"));
        category.setUpdatedAt(rows.getTimestamp("updated_at"));
        return category;
    }
}
