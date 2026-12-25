
package com.campuscommunity.dao;

import com.campuscommunity.model.PostImage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Database operations for post images.
 */
public class PostImageDao {

    /**
     * Inserts an image record for a post.
     * The caller manages the connection and transaction.
     */
    public void insert(Connection connection, PostImage image)
            throws SQLException {

        String sql = "INSERT INTO post_images "
                + "(post_id, image_path, sort_order) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, image.getPostId());
            statement.setString(2, image.getImagePath());
            statement.setInt(3, image.getSortOrder());

            statement.executeUpdate();
        }
    }

    /**
     * Finds all images belonging to a post.
     */
    public List<PostImage> findByPostId(Connection connection, Long postId)
            throws SQLException {

        String sql = "SELECT id, post_id, image_path, sort_order, created_at "
                + "FROM post_images "
                + "WHERE post_id = ? "
                + "ORDER BY sort_order ASC, id ASC";

        List<PostImage> images = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, postId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    PostImage image = new PostImage();

                    image.setId(resultSet.getLong("id"));
                    image.setPostId(resultSet.getLong("post_id"));
                    image.setImagePath(resultSet.getString("image_path"));
                    image.setSortOrder(resultSet.getInt("sort_order"));
                    image.setCreatedAt(resultSet.getTimestamp("created_at"));

                    images.add(image);
                }
            }
        }

        return images;
    }

    /**
     * Deletes all image records belonging to a post.
     */
    public void deleteByPostId(Connection connection, Long postId)
            throws SQLException {

        String sql = "DELETE FROM post_images WHERE post_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, postId);
            statement.executeUpdate();
        }
    }
}
