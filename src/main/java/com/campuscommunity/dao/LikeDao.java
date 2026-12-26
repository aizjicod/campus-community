
package com.campuscommunity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles database operations for post likes.
 */
public class LikeDao {

    /**
     * Adds a like. INSERT IGNORE prevents duplicate likes
     * because the database has a unique user_id + post_id constraint.
     */
    public boolean insert(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "INSERT IGNORE INTO likes (user_id, post_id) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Removes a user's like from a post.
     */
    public boolean delete(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "DELETE FROM likes WHERE user_id = ? AND post_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Counts all likes belonging to a post.
     */
    public int countByPostId(Connection connection, Long postId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM likes WHERE post_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, postId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    /**
     * Checks whether a user has liked a post.
     */
    public boolean exists(Connection connection, Long userId, Long postId)
            throws SQLException {

        String sql = "SELECT 1 FROM likes WHERE user_id = ? AND post_id = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, postId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
