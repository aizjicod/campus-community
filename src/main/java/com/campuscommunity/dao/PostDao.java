
package com.campuscommunity.dao;

import com.campuscommunity.model.Post;
import com.campuscommunity.model.PostDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Database operations for posts.
 * The Connection is provided by the service layer.
 */
public class PostDao {

    /**
     * Create a post and return its generated ID.
     */
    public Long insert(Connection connection, Post post) throws SQLException {
        String sql =
                "INSERT INTO posts (user_id, category_id, title, content, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, post.getUserId());
            statement.setLong(2, post.getCategoryId());
            statement.setString(3, post.getTitle());
            statement.setString(4, post.getContent());

            String status = post.getStatus() == null
                    ? Post.STATUS_PUBLISHED
                    : post.getStatus();

            statement.setString(5, status);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    Long id = keys.getLong(1);
                    post.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Creating post failed: no ID returned.");
    }

    /**
     * Update a post's editable information.
     * Only the post owner can update it.
     */
    public boolean update(Connection connection, Post post) throws SQLException {
        String sql =
                "UPDATE posts " +
                "SET category_id = ?, title = ?, content = ? " +
                "WHERE id = ? AND user_id = ? AND status <> ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, post.getCategoryId());
            statement.setString(2, post.getTitle());
            statement.setString(3, post.getContent());
            statement.setLong(4, post.getId());
            statement.setLong(5, post.getUserId());
            statement.setString(6, Post.STATUS_DELETED);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Soft-delete a post.
     * The row remains in the database, but its status becomes DELETED.
     */
    public boolean softDelete(
            Connection connection,
            Long postId,
            Long userId
    ) throws SQLException {

        String sql =
                "UPDATE posts SET status = ? " +
                "WHERE id = ? AND user_id = ? AND status <> ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, Post.STATUS_DELETED);
            statement.setLong(2, postId);
            statement.setLong(3, userId);
            statement.setString(4, Post.STATUS_DELETED);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Find a post by ID, regardless of its status.
     */
    public Post findById(Connection connection, Long postId)
            throws SQLException {

        String sql = "SELECT * FROM posts WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, postId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Find a published post by ID.
     */
    public Post findPublishedById(Connection connection, Long postId)
            throws SQLException {

        String sql =
                "SELECT * FROM posts " +
                "WHERE id = ? AND status = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, postId);
            statement.setString(2, Post.STATUS_PUBLISHED);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
 * Find a published post with its author and category names.
 */
public PostDetail findPublishedDetailById(
        Connection connection,
        Long postId
) throws SQLException {

    String sql =
            "SELECT p.*, " +
            "COALESCE(NULLIF(u.nickname, ''), u.username) AS author_name, " +
            "c.name AS category_name " +
            "FROM posts p " +
            "JOIN users u ON p.user_id = u.id " +
            "JOIN categories c ON p.category_id = c.id " +
            "WHERE p.id = ? AND p.status = ?";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setLong(1, postId);
        statement.setString(2, Post.STATUS_PUBLISHED);

        try (ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                PostDetail detail = new PostDetail();

                detail.setId(resultSet.getLong("id"));
                detail.setUserId(resultSet.getLong("user_id"));
                detail.setCategoryId(resultSet.getLong("category_id"));
                detail.setTitle(resultSet.getString("title"));
                detail.setContent(resultSet.getString("content"));
                detail.setStatus(resultSet.getString("status"));
                detail.setCreatedAt(resultSet.getTimestamp("created_at"));
                detail.setUpdatedAt(resultSet.getTimestamp("updated_at"));

                detail.setAuthorName(resultSet.getString("author_name"));
                detail.setCategoryName(resultSet.getString("category_name"));

                return detail;
            }
        }
    }

    return null;
}

    /**
     * List published posts.
     * Category and keyword filters are optional.
     * Results are ordered newest first.
     *
     * Page numbers start at 1.
     */
    public List<Post> listPublished(
            Connection connection,
            Long categoryId,
            String keyword,
            int page,
            int pageSize
    ) throws SQLException {

        if (page < 1) {
            page = 1;
        }

        if (pageSize < 1) {
            pageSize = 10;
        }

        int offset = (page - 1) * pageSize;

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM posts WHERE status = ?"
        );

        if (categoryId != null) {
            sql.append(" AND category_id = ?");
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR content LIKE ?)");
        }

        sql.append(" ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?");

        List<Post> posts = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int index = 1;

            statement.setString(index++, Post.STATUS_PUBLISHED);

            if (categoryId != null) {
                statement.setLong(index++, categoryId);
            }

            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchPattern = "%" + keyword.trim() + "%";
                statement.setString(index++, searchPattern);
                statement.setString(index++, searchPattern);
            }

            statement.setInt(index++, pageSize);
            statement.setInt(index, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    posts.add(mapRow(resultSet));
                }
            }
        }

        return posts;
    }

    /**
     * Convert one database row into a Post object.
     */
    private Post mapRow(ResultSet resultSet) throws SQLException {
        Post post = new Post();

        post.setId(resultSet.getLong("id"));
        post.setUserId(resultSet.getLong("user_id"));
        post.setCategoryId(resultSet.getLong("category_id"));
        post.setTitle(resultSet.getString("title"));
        post.setContent(resultSet.getString("content"));
        post.setStatus(resultSet.getString("status"));
        post.setCreatedAt(resultSet.getTimestamp("created_at"));
        post.setUpdatedAt(resultSet.getTimestamp("updated_at"));

        return post;
    }
}
