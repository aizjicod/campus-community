
package com.campuscommunity.service;

import com.campuscommunity.dao.CommentDao;
import com.campuscommunity.dao.PostDao;
import com.campuscommunity.model.Comment;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CommentService {

    private final CommentDao commentDao = new CommentDao();
    private final PostDao postDao = new PostDao();

    /**
     * Create a comment on a published post.
     */
    public Long createComment(Comment comment) throws SQLException {

        validateComment(comment);

        try (Connection connection = DBUtil.getConnection()) {

            if (postDao.findPublishedById(
                    connection, comment.getPostId()) == null) {

                throw new IllegalArgumentException(
                        "Post not found or is not published."
                );
            }

            return commentDao.insert(connection, comment);
        }
    }

    /**
     * Retrieve comments belonging to a post.
     */
    public List<Comment> getCommentsByPostId(Long postId)
            throws SQLException {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return commentDao.findByPostId(connection, postId);
        }
    }

    /**
     * Delete a comment owned by the current user.
     */
    public boolean deleteComment(Long commentId, Long currentUserId)
            throws SQLException {

        if (commentId == null || commentId <= 0) {
            throw new IllegalArgumentException("Invalid comment ID.");
        }

        if (currentUserId == null || currentUserId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return commentDao.delete(
                    connection, commentId, currentUserId
            );
        }
    }

    /**
     * Validate comment information.
     */
    private void validateComment(Comment comment) {

        if (comment == null) {
            throw new IllegalArgumentException(
                    "Comment cannot be null."
            );
        }

        if (comment.getPostId() == null || comment.getPostId() <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        if (comment.getUserId() == null || comment.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (comment.getContent() == null
                || comment.getContent().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Comment content is required."
            );
        }

        comment.setContent(comment.getContent().trim());

        if (comment.getContent().length() > 1000) {
            throw new IllegalArgumentException(
                    "Comment cannot exceed 1000 characters."
            );
        }
    }
}
