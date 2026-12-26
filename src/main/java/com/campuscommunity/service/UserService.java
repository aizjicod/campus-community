
package com.campuscommunity.service;

import com.campuscommunity.dao.UserDao;
import com.campuscommunity.model.User;
import com.campuscommunity.util.DBUtil;
import com.campuscommunity.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;

public class UserService {

    private final UserDao userDao = new UserDao();

    public void register(String username, String nickname,
                         String email, String password,
                         String confirmPassword) throws SQLException {

        if (isBlank(username) || isBlank(nickname)
                || isBlank(email) || isBlank(password)
                || isBlank(confirmPassword)) {
            throw new IllegalArgumentException("All fields are required.");
        }

        username = username.trim();
        nickname = nickname.trim();
        email = email.trim().toLowerCase();

        if (username.length() > 50 || nickname.length() > 50
                || email.length() > 100) {
            throw new IllegalArgumentException("One or more fields are too long.");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        try (Connection connection = DBUtil.getConnection()) {

            if (userDao.existsByUsername(connection, username)) {
                throw new IllegalArgumentException(
                        "This username is already taken.");
            }

            if (userDao.existsByEmail(connection, email)) {
                throw new IllegalArgumentException(
                        "This email is already registered.");
            }

            User user = new User();
            user.setUsername(username);
            user.setNickname(nickname);
            user.setEmail(email);
            user.setPasswordHash(PasswordUtil.hash(password));

            if (!userDao.insert(connection, user)) {
                throw new SQLException("Failed to create user.");
            }
        }
    }

    // Authenticate an existing user.
    public User login(String email, String password) throws SQLException {

        if (isBlank(email) || isBlank(password)) {
            throw new IllegalArgumentException("Email and password are required.");
        }

        email = email.trim().toLowerCase();

        try (Connection connection = DBUtil.getConnection()) {

            User user = userDao.findByEmail(connection, email);

            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                throw new IllegalArgumentException("Invalid email or password.");
            }

            if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
                throw new IllegalArgumentException("This account is disabled.");
            }

            return user;
        }
    }

    // Update a user's profile information.
    public void updateProfile(long userId, String nickname, String bio)
            throws SQLException {

        if (isBlank(nickname)) {
            throw new IllegalArgumentException("Nickname is required.");
        }

        nickname = nickname.trim();

        if (nickname.length() > 50) {
            throw new IllegalArgumentException(
                    "Nickname cannot exceed 50 characters.");
        }

        if (bio != null) {
            bio = bio.trim();

            if (bio.length() > 500) {
                throw new IllegalArgumentException(
                        "Bio cannot exceed 500 characters.");
            }
        }

        try (Connection connection = DBUtil.getConnection()) {

            if (!userDao.updateProfile(connection, userId, nickname, bio)) {
                throw new SQLException("Failed to update profile.");
            }
        }
    }

    // Find a user by ID.
    public User findUserById(long userId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {

            User user = userDao.findById(connection, userId);

            if (user == null || !User.STATUS_ACTIVE.equals(user.getStatus())) {
                return null;
            }

            // Never expose password hashes to profile pages.
            user.setPasswordHash(null);

            return user;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
