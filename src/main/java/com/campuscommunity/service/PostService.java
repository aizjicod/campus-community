
package com.campuscommunity.service;

import com.campuscommunity.dao.PostDao;
import com.campuscommunity.dao.PostImageDao;
import com.campuscommunity.model.Post;
import com.campuscommunity.model.PostDetail;
import com.campuscommunity.model.PostImage;
import com.campuscommunity.util.DBUtil;
import com.campuscommunity.util.ImageUploadUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class PostService {

    private final PostDao postDao = new PostDao();
    private final PostImageDao postImageDao = new PostImageDao();

    /**
     * Create a post without an image.
     */
    public Long createPost(Post post) throws SQLException {
        validatePost(post);

        if (post.getUserId() == null || post.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.insert(connection, post);
        }
    }

    /**
     * Create a post and optionally attach one uploaded image.
     * The image file is removed if the database transaction fails.
     */
    public Long createPost(Post post, String imagePath)
            throws SQLException, IOException {

        validatePost(post);

        if (post.getUserId() == null || post.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Long postId = postDao.insert(connection, post);

                if (imagePath != null && !imagePath.trim().isEmpty()) {
                    PostImage image = new PostImage();
                    image.setPostId(postId);
                    image.setImagePath(imagePath);
                    image.setSortOrder(0);

                    postImageDao.insert(connection, image);
                }

                connection.commit();
                return postId;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                deleteUploadedFile(imagePath, e);
                throw e;
            }
        } catch (SQLException e) {
            // Also clean up if obtaining/closing the connection fails.
            deleteUploadedFile(imagePath, e);
            throw e;
        }
    }

    /**
     * Update an existing post.
     */
    public boolean updatePost(Post post, Long currentUserId)
            throws SQLException {

        validatePost(post);

        if (post.getId() == null || post.getId() <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        if (currentUserId == null || currentUserId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        post.setUserId(currentUserId);

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.update(connection, post);
        }
    }

    /**
     * Delete a post owned by the current user.
     */
    public boolean deletePost(Long postId, Long currentUserId)
            throws SQLException {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        if (currentUserId == null || currentUserId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.softDelete(connection, postId, currentUserId);
        }
    }

    /**
     * Find a published post.
     */
    public Post getPublishedPost(Long postId) throws SQLException {
        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.findPublishedById(connection, postId);
        }
    }

    /**
     * Get published post details, including author and category names.
     */
    public PostDetail getPublishedPostDetail(Long postId)
            throws SQLException {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.findPublishedDetailById(connection, postId);
        }
    }

    /**
     * Get all images belonging to a post.
     */
    public List<PostImage> getPostImages(Long postId)
            throws SQLException {

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException("Invalid post ID.");
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postImageDao.findByPostId(connection, postId);
        }
    }

    /**
     * List published posts with optional category and keyword filters.
     */
    public List<Post> listPosts(
            Long categoryId,
            String keyword,
            int page,
            int pageSize
    ) throws SQLException {

        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        if (page < 1) {
            page = 1;
        }

        if (pageSize < 1) {
            pageSize = 10;
        }

        try (Connection connection = DBUtil.getConnection()) {
            return postDao.listPublished(
                    connection, categoryId, keyword, page, pageSize
            );
        }
    }

    private void deleteUploadedFile(String imagePath, Exception originalError) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return;
        }

        try {
            ImageUploadUtil.deleteImage(imagePath);
        } catch (IOException | RuntimeException cleanupError) {
            originalError.addSuppressed(cleanupError);
        }
    }

    /**
     * Validate post fields.
     */
    private void validatePost(Post post) {
        if (post == null) {
            throw new IllegalArgumentException("Post cannot be null.");
        }

        if (post.getCategoryId() == null || post.getCategoryId() <= 0) {
            throw new IllegalArgumentException("A valid category is required.");
        }

        if (post.getTitle() == null || post.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Post title is required.");
        }

        if (post.getTitle().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Post title cannot exceed 150 characters."
            );
        }

        if (post.getContent() == null || post.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Post content is required.");
        }

        post.setTitle(post.getTitle().trim());
        post.setContent(post.getContent().trim());
    }
}
