
package com.campuscommunity.service;

import com.campuscommunity.dao.LikeDao;
import com.campuscommunity.dao.PostDao;
import com.campuscommunity.model.Post;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Business logic for post likes.
 */
public class LikeService {

    private final LikeDao likeDao = new LikeDao();
    private final PostDao postDao = new PostDao();

    public boolean likePost(Long postId, Long userId) throws SQLException {
        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            ensurePostIsPublished(connection, postId);
            return likeDao.insert(connection, userId, postId);
        }
    }

    public boolean unlikePost(Long postId, Long userId) throws SQLException {
        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            ensurePostIsPublished(connection, postId);
            return likeDao.delete(connection, userId, postId);
        }
    }

    public int getLikeCount(Long postId) throws SQLException {
        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return likeDao.countByPostId(connection, postId);
        }
    }

    public boolean hasUserLiked(Long postId, Long userId) throws SQLException {
        validateIds(postId, userId);

        try (Connection connection = DBUtil.getConnection()) {
            return likeDao.exists(connection, userId, postId);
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
