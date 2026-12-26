
package com.campuscommunity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles database operations for post favorites.
 */
public class FavoriteDao {

    /**
     * Adds a favorite without creating duplicates.
     */
    public boolean insert(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "INSERT IGNORE INTO favorites (user_id, post_id) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Removes a favorite belonging to a specific user.
     */
    public boolean delete(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "DELETE FROM favorites WHERE user_id = ? AND post_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Counts favorites belonging to a post.
     */
    public int countByPostId(Connection connection, Long postId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM favorites WHERE post_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, postId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    /**
     * Checks whether a user has favorited a post.
     */
    public boolean exists(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND post_id = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
