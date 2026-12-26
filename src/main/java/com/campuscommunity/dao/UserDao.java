
package com.campuscommunity.dao;

import com.campuscommunity.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    // Check whether a username already exists.
    public boolean existsByUsername(Connection connection, String username)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Check whether an email already exists.
    public boolean existsByEmail(Connection connection, String email)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Insert a new user into the database.
    public boolean insert(Connection connection, User user)
            throws SQLException {

        String sql = "INSERT INTO users "
                + "(username, email, password_hash, nickname) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getNickname());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                    return true;
                }
            }
        }

        return false;
    }

    // Find a user by email (used for login).
    public User findByEmail(Connection connection, String email)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE email = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    // Find a user by ID (used for viewing other profiles).
    public User findById(Connection connection, long userId)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE id = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    // Retrieve all registered users for administration.
    public List<User> findAll(Connection connection)
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT id, username, email, nickname, "
                + "avatar_path, bio, role, status, "
                + "created_at, updated_at "
                + "FROM users ORDER BY id ASC";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                User user = new User();

                user.setId(result.getLong("id"));
                user.setUsername(result.getString("username"));
                user.setEmail(result.getString("email"));
                user.setNickname(result.getString("nickname"));
                user.setAvatarPath(result.getString("avatar_path"));
                user.setBio(result.getString("bio"));
                user.setRole(result.getString("role"));
                user.setStatus(result.getString("status"));
                user.setCreatedAt(result.getTimestamp("created_at"));
                user.setUpdatedAt(result.getTimestamp("updated_at"));

                users.add(user);
            }
        }

        return users;
    }

    // Update a user's account status.
    public boolean updateStatus(Connection connection, long userId,
                                String status) throws SQLException {

        String sql = "UPDATE users SET status = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setLong(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database result into a User object.
    private User mapUser(ResultSet result) throws SQLException {

        User user = new User();

        user.setId(result.getLong("id"));
        user.setUsername(result.getString("username"));
        user.setEmail(result.getString("email"));
        user.setPasswordHash(result.getString("password_hash"));
        user.setNickname(result.getString("nickname"));
        user.setAvatarPath(result.getString("avatar_path"));
        user.setBio(result.getString("bio"));
        user.setRole(result.getString("role"));
        user.setStatus(result.getString("status"));
        user.setCreatedAt(result.getTimestamp("created_at"));
        user.setUpdatedAt(result.getTimestamp("updated_at"));

        return user;
    }

    // Update a user's profile information.
    public boolean updateProfile(Connection connection, long userId,
                                 String nickname, String bio)
            throws SQLException {

        String sql = "UPDATE users SET nickname = ?, bio = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, nickname);
            statement.setString(2, bio);
            statement.setLong(3, userId);

            return statement.executeUpdate() > 0;
        }
    }
}
