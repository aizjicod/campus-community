
package com.campuscommunity.service;

import com.campuscommunity.dao.FollowDao;
import com.campuscommunity.model.Follow;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

public class FollowService {

    private final FollowDao followDao = new FollowDao();

    // Follow another user.
    public void follow(long followerId, long followingId)
            throws SQLException {

        validateFollow(followerId, followingId);

        try (Connection connection = DBUtil.getConnection()) {

            if (followDao.exists(connection, followerId, followingId)) {
                throw new IllegalArgumentException(
                        "You are already following this user.");
            }

            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFollowingId(followingId);

            if (!followDao.insert(connection, follow)) {
                throw new SQLException("Failed to follow user.");
            }
        }
    }

    // Unfollow a user.
    public void unfollow(long followerId, long followingId)
            throws SQLException {

        validateFollow(followerId, followingId);

        try (Connection connection = DBUtil.getConnection()) {

            if (!followDao.delete(connection, followerId, followingId)) {
                throw new IllegalArgumentException(
                        "You are not following this user.");
            }
        }
    }

    // Check whether one user follows another.
    public boolean isFollowing(long followerId, long followingId)
            throws SQLException {

        validateFollow(followerId, followingId);

        try (Connection connection = DBUtil.getConnection()) {
            return followDao.isFollowing(
                    connection, followerId, followingId);
        }
    }

    // Get follower count.
    public int getFollowerCount(long userId) throws SQLException {

        try (Connection connection = DBUtil.getConnection()) {
            return followDao.countFollowers(connection, userId);
        }
    }

    // Get following count.
    public int getFollowingCount(long userId) throws SQLException {

        try (Connection connection = DBUtil.getConnection()) {
            return followDao.countFollowing(connection, userId);
        }
    }

    // Validate follow requests.
    private void validateFollow(long followerId, long followingId) {

        if (followerId <= 0 || followingId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (followerId == followingId) {
            throw new IllegalArgumentException(
                    "You cannot follow yourself.");
        }
    }
}
