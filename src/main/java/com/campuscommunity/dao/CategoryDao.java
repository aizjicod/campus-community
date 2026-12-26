package com.campuscommunity.dao;

import com.campuscommunity.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDao {

    private static final String FIND_ALL =
            "SELECT id, name, description, sort_order, created_at, updated_at "
                    + "FROM categories ORDER BY sort_order, id";

    // Retrieve all categories
    public List<Category> findAll(Connection connection)
            throws SQLException {

        List<Category> categories = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                categories.add(mapRow(rows));
            }
        }

        return categories;
    }

    // Find a category by ID
    public Category findById(Connection connection, long categoryId)
            throws SQLException {

        String sql = "SELECT * FROM categories WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, categoryId);

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return mapRow(rows);
                }
            }
        }

        return null;
    }

    // Check whether a category name already exists
    public boolean existsByName(Connection connection, String name)
            throws SQLException {

        String sql = "SELECT 1 FROM categories WHERE name = ? LIMIT 1";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    // Check for duplicate names when editing a category
    public boolean existsByNameExcludingId(
            Connection connection, String name, long categoryId)
            throws SQLException {

        String sql = "SELECT 1 FROM categories "
                + "WHERE name = ? AND id <> ? LIMIT 1";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setLong(2, categoryId);

            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    // Create a new category
    public boolean insert(Connection connection, Category category)
            throws SQLException {

        String sql = "INSERT INTO categories "
                + "(name, description, sort_order) VALUES (?, ?, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getSortOrder());

            return statement.executeUpdate() > 0;
        }
    }

    // Update an existing category
    public boolean update(Connection connection, Category category)
            throws SQLException {

        String sql = "UPDATE categories "
                + "SET name = ?, description = ?, sort_order = ? "
                + "WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, category.getName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getSortOrder());
            statement.setLong(4, category.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // Count posts associated with a category
    public long countPosts(Connection connection, long categoryId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM posts WHERE category_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, categoryId);

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return rows.getLong(1);
                }
            }
        }

        return 0;
    }

    // Delete a category only when it has no associated posts
    public boolean delete(Connection connection, long categoryId)
            throws SQLException {

        String sql = "DELETE FROM categories WHERE id = ? "
                + "AND NOT EXISTS "
                + "(SELECT 1 FROM posts WHERE category_id = ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, categoryId);
            statement.setLong(2, categoryId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database record into a Category object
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