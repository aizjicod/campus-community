
package com.campuscommunity.dao;

import com.campuscommunity.model.Comment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Database operations for comments.
 * The Connection is provided by the service layer.
 */
public class CommentDao {

    /**
     * Insert a comment and return its generated ID.
     */
    public Long insert(Connection connection, Comment comment)
            throws SQLException {

        String sql =
                "INSERT INTO comments (post_id, user_id, content) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, comment.getPostId());
            statement.setLong(2, comment.getUserId());
            statement.setString(3, comment.getContent());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    Long id = keys.getLong(1);
                    comment.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Creating comment failed: no ID returned.");
    }

    /**
     * Retrieve all comments for a post, oldest first.
     * Includes the author's nickname or username.
     */
    public List<Comment> findByPostId(Connection connection, Long postId)
            throws SQLException {

        String sql =
                "SELECT c.*, " +
                "COALESCE(NULLIF(u.nickname, ''), u.username) AS author_name " +
                "FROM comments c " +
                "JOIN users u ON c.user_id = u.id " +
                "WHERE c.post_id = ? " +
                "ORDER BY c.created_at ASC, c.id ASC";

        List<Comment> comments = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, postId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    Comment comment = new Comment();

                    comment.setId(resultSet.getLong("id"));
                    comment.setPostId(resultSet.getLong("post_id"));
                    comment.setUserId(resultSet.getLong("user_id"));
                    comment.setContent(resultSet.getString("content"));
                    comment.setCreatedAt(resultSet.getTimestamp("created_at"));
                    comment.setUpdatedAt(resultSet.getTimestamp("updated_at"));
                    comment.setAuthorName(resultSet.getString("author_name"));

                    comments.add(comment);
                }
            }
        }

        return comments;
    }

    /**
     * Delete a comment only when it belongs to the requesting user.
     */
    public boolean delete(Connection connection, Long commentId, Long userId)
            throws SQLException {

        String sql =
                "DELETE FROM comments WHERE id = ? AND user_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, commentId);
            statement.setLong(2, userId);

            return statement.executeUpdate() > 0;
        }
    }
}
