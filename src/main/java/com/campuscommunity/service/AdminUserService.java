
package com.campuscommunity.service;

import com.campuscommunity.dao.UserDao;
import com.campuscommunity.model.User;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminUserService {

    private final UserDao userDao = new UserDao();

    // Retrieve all registered users.
    public List<User> getAllUsers() throws SQLException {

        try (Connection connection = DBUtil.getConnection()) {
            return userDao.findAll(connection);
        }
    }

    // Enable or disable a user account.
    public void updateUserStatus(long adminId, long userId,
                                 String status) throws SQLException {

        // Validate user IDs.
        if (adminId <= 0 || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        // Validate the requested status.
        if (!User.STATUS_ACTIVE.equals(status)
                && !User.STATUS_DISABLED.equals(status)) {

            throw new IllegalArgumentException("Invalid account status.");
        }

        // Prevent administrators from disabling themselves.
        if (adminId == userId
                && User.STATUS_DISABLED.equals(status)) {

            throw new IllegalArgumentException(
                    "You cannot disable your own account.");
        }

        try (Connection connection = DBUtil.getConnection()) {

            // Verify administrator permissions.
            User admin = userDao.findById(connection, adminId);

            if (admin == null
                    || !User.ROLE_ADMIN.equals(admin.getRole())
                    || !User.STATUS_ACTIVE.equals(admin.getStatus())) {

                throw new IllegalArgumentException(
                        "Administrator access is required.");
            }

            // Check whether the target user exists.
            User targetUser = userDao.findById(connection, userId);

            if (targetUser == null) {
                throw new IllegalArgumentException("User not found.");
            }

            // No update is necessary if the status is unchanged.
            if (status.equals(targetUser.getStatus())) {
                return;
            }

            // Update the user's account status.
            if (!userDao.updateStatus(connection, userId, status)) {
                throw new SQLException(
                        "Failed to update user account status.");
            }
        }
    }
}
