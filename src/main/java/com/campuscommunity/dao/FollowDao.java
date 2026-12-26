
package com.campuscommunity.dao;

import com.campuscommunity.model.Follow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FollowDao {

    // Check whether a follow relationship already exists.
    public boolean exists(Connection connection, long followerId,
                          long followingId) throws SQLException {

        String sql = "SELECT 1 FROM follows "
                + "WHERE follower_id = ? AND following_id = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, followerId);
            statement.setLong(2, followingId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Check whether one user follows another.
    public boolean isFollowing(Connection connection, long followerId,
                               long followingId) throws SQLException {

        return exists(connection, followerId, followingId);
    }

    // Create a follow relationship.
    public boolean insert(Connection connection, Follow follow)
            throws SQLException {

        String sql = "INSERT INTO follows (follower_id, following_id) "
                + "VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, follow.getFollowerId());
            statement.setLong(2, follow.getFollowingId());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    follow.setId(keys.getLong(1));
                }
            }

            return true;
        }
    }

    // Remove a follow relationship.
    public boolean delete(Connection connection, long followerId,
                          long followingId) throws SQLException {

        String sql = "DELETE FROM follows "
                + "WHERE follower_id = ? AND following_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, followerId);
            statement.setLong(2, followingId);

            return statement.executeUpdate() > 0;
        }
    }

    // Count a user's followers.
    public int countFollowers(Connection connection, long userId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM follows WHERE following_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    // Count the users that a user follows.
    public int countFollowing(Connection connection, long userId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM follows WHERE follower_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }
}
