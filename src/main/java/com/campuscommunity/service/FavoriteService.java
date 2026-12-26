
package com.campuscommunity.service;

import com.campuscommunity.dao.FavoriteDao;
import com.campuscommunity.dao.PostDao;
import com.campuscommunity.model.Post;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Business logic for post favorites.
 */
public class FavoriteService {

    private final FavoriteDao favoriteDao = new FavoriteDao();
    private final PostDao postDao = new PostDao();

    public boolean addFavorite(Long postId, Long userId)
            throws SQLException {

        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            ensurePostIsPublished(connection, postId);
            return favoriteDao.insert(connection, userId, postId);
        }
    }

    public boolean removeFavorite(Long postId, Long userId)
            throws SQLException {

        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            ensurePostIsPublished(connection, postId);
            return favoriteDao.delete(connection, userId, postId);
        }
    }

    public int getFavoriteCount(Long postId) throws SQLException {
        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return favoriteDao.countByPostId(connection, postId);
        }
    }

    public boolean hasUserFavorited(Long postId, Long userId)
            throws SQLException {

        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            return favoriteDao.exists(connection, userId, postId);
        }
    }

    private void ensurePostIsPublished(Connection connection, Long postId)
            throws SQLException {

        Post post = postDao.findPublishedById(connection, postId);

        if (post == null) {
            throw new IllegalArgumentException("Post not found.");
        }
    }

    private void validateIds(Long postId, Long userId) {
        if (postId == null || postId <= 0
                || userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid post or user ID.");
        }
    }
}
