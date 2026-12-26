package com.campuscommunity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** SQL for the home page and for the posts on a profile page. Each row becomes a map for the JSP. */
public class HomeDao {

    private static final String SELECT_POSTS =
            "SELECT p.id, p.user_id, p.title, p.content, p.created_at, u.nickname, c.name AS category_name, "
            + "(SELECT i.image_path FROM post_images i WHERE i.post_id = p.id "
            + "ORDER BY i.sort_order, i.id LIMIT 1) AS image_path, "
            + "(SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) AS like_count, "
            + "(SELECT COUNT(*) FROM comments m WHERE m.post_id = p.id) AS comment_count, "
            + "EXISTS (SELECT 1 FROM likes l WHERE l.post_id = p.id AND l.user_id = ?) AS liked, "
            + "EXISTS (SELECT 1 FROM favorites s WHERE s.post_id = p.id AND s.user_id = ?) AS saved "
            + "FROM posts p JOIN users u ON u.id = p.user_id JOIN categories c ON c.id = p.category_id "
            + "WHERE p.status = 'PUBLISHED'";

    private static final String FIND_ACTIVE_STUDENTS =
            "SELECT u.id, u.nickname, COUNT(*) AS post_count, "
            + "EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = u.id) AS followed "
            + "FROM posts p JOIN users u ON u.id = p.user_id "
            + "WHERE p.status = 'PUBLISHED' AND u.status = 'ACTIVE' AND p.created_at >= ? AND u.id <> ? "
            + "GROUP BY u.id, u.nickname ORDER BY post_count DESC, u.id LIMIT ?";

    /** Newest posts first. "tab" is all, following or saved. viewerId is the logged-in user. */
    public List<Map<String, Object>> findPosts(Connection connection, long viewerId, String tab, Long categoryId,
            String words, int limit, int offset) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_POSTS);
        List<Object> values = new ArrayList<>(List.of(viewerId, viewerId));
        if ("following".equals(tab)) {
            sql.append(" AND EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = p.user_id)");
            values.add(viewerId);
        } else if ("saved".equals(tab)) {
            sql.append(" AND EXISTS (SELECT 1 FROM favorites v WHERE v.user_id = ? AND v.post_id = p.id)");
            values.add(viewerId);
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
            values.add(categoryId);
        }
        if (!words.isEmpty()) {
            sql.append(" AND (p.title LIKE ? OR p.content LIKE ?)");
            values.add("%" + words + "%");
            values.add("%" + words + "%");
        }
        sql.append(" ORDER BY p.created_at DESC, p.id DESC LIMIT ? OFFSET ?");
        values.add(limit);
        values.add(offset);
        return queryPosts(connection, sql.toString(), values);
    }

    public List<Map<String, Object>> findPostsByUser(Connection connection, long viewerId, long userId)
            throws SQLException {
        return queryPosts(connection, SELECT_POSTS + " AND p.user_id = ? ORDER BY p.created_at DESC, p.id DESC",
                List.of(viewerId, viewerId, userId));
    }

    public List<Map<String, Object>> findPopularPosts(Connection connection, long viewerId, int limit)
            throws SQLException {
        return queryPosts(connection, SELECT_POSTS + " ORDER BY like_count DESC, p.created_at DESC LIMIT ?",
                List.of(viewerId, viewerId, limit));
    }

    /** People with the most posts since the given time, without the viewer. */
    public List<Map<String, Object>> findActiveStudents(Connection connection, long viewerId, Timestamp since,
            int limit) throws SQLException {
        List<Map<String, Object>> students = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(FIND_ACTIVE_STUDENTS)) {
            setValues(statement, List.of(viewerId, since, viewerId, limit));
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    Map<String, Object> student = new HashMap<>();
                    student.put("id", rows.getLong("id"));
                    student.put("nickname", rows.getString("nickname"));
                    student.put("postCount", rows.getInt("post_count"));
                    student.put("followed", rows.getBoolean("followed"));
                    students.add(student);
                }
            }
        }
        return students;
    }

    private List<Map<String, Object>> queryPosts(Connection connection, String sql, List<Object> values)
            throws SQLException {
        List<Map<String, Object>> posts = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement, values);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    String imagePath = rows.getString("image_path");
                    Map<String, Object> post = new HashMap<>();
                    post.put("id", rows.getLong("id"));
                    post.put("userId", rows.getLong("user_id"));
                    post.put("nickname", rows.getString("nickname"));
                    post.put("categoryName", rows.getString("category_name"));
                    post.put("title", rows.getString("title"));
                    post.put("content", rows.getString("content"));
                    post.put("createdAt", rows.getTimestamp("created_at"));
                    post.put("imageUrl", imagePath == null ? null : "/uploads/" + imagePath);
                    post.put("likeCount", rows.getInt("like_count"));
                    post.put("commentCount", rows.getInt("comment_count"));
                    post.put("liked", rows.getBoolean("liked"));
                    post.put("saved", rows.getBoolean("saved"));
                    posts.add(post);
                }
            }
        }
        return posts;
    }

    private static void setValues(PreparedStatement statement, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            statement.setObject(i + 1, values.get(i));
        }
    }
}
