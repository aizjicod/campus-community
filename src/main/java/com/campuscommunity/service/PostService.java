
package com.campuscommunity.service;

import com.campuscommunity.dao.PostDao;
import com.campuscommunity.model.Post;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for posts.
 * Validates input, manages database connections and calls PostDao.
 */
public class PostService {

    private final PostDao postDao = new PostDao();

    /**
     * Create a new post.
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
