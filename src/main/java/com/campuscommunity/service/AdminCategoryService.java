package com.campuscommunity.service;

import com.campuscommunity.dao.CategoryDao;
import com.campuscommunity.dao.UserDao;
import com.campuscommunity.model.Category;
import com.campuscommunity.model.User;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminCategoryService {

    private final CategoryDao categoryDao = new CategoryDao();
    private final UserDao userDao = new UserDao();

    // Retrieve all categories
    public List<Category> getAllCategories() throws SQLException {

        try (Connection connection = DBUtil.getConnection()) {
            return categoryDao.findAll(connection);
        }
    }

    // Retrieve a specific category
    public Category getCategoryById(long categoryId)
            throws SQLException {

        validateCategoryId(categoryId);

        try (Connection connection = DBUtil.getConnection()) {
            return categoryDao.findById(connection, categoryId);
        }
    }

    // Create a new category
    public void createCategory(long adminId, String name,
                               String description, int sortOrder)
            throws SQLException {

        Category category = validateCategory(
                name, description, sortOrder);

        try (Connection connection = DBUtil.getConnection()) {

            validateAdmin(connection, adminId);

            if (categoryDao.existsByName(
                    connection, category.getName())) {

                throw new IllegalArgumentException(
                        "A category with this name already exists.");
            }

            try {
                if (!categoryDao.insert(connection, category)) {
                    throw new SQLException(
                            "Failed to create category.");
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException(
                            "A category with this name already exists.");
                }
                throw e;
            }
        }
    }

    // Update an existing category
    public void updateCategory(long adminId, long categoryId,
                               String name, String description,
                               int sortOrder)
            throws SQLException {

        validateCategoryId(categoryId);

        Category category = validateCategory(
                name, description, sortOrder);

        category.setId(categoryId);

        try (Connection connection = DBUtil.getConnection()) {

            validateAdmin(connection, adminId);

            if (categoryDao.findById(connection, categoryId) == null) {
                throw new IllegalArgumentException(
                        "Category not found.");
            }

            if (categoryDao.existsByNameExcludingId(
                    connection, category.getName(), categoryId)) {

                throw new IllegalArgumentException(
                        "A category with this name already exists.");
            }

            try {
                if (!categoryDao.update(connection, category)
                        && categoryDao.findById(
                        connection, categoryId) == null) {

                    throw new IllegalArgumentException(
                            "Category no longer exists.");
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException(
                            "A category with this name already exists.");
                }
                throw e;
            }
        }
    }

    // Delete a category without associated posts
    public void deleteCategory(long adminId, long categoryId)
            throws SQLException {

        validateCategoryId(categoryId);

        try (Connection connection = DBUtil.getConnection()) {

            validateAdmin(connection, adminId);

            if (categoryDao.findById(connection, categoryId) == null) {
                throw new IllegalArgumentException(
                        "Category not found.");
            }

            if (categoryDao.countPosts(connection, categoryId) > 0) {
                throw new IllegalArgumentException(
                        "Cannot delete a category containing posts.");
            }

            try {
                if (!categoryDao.delete(connection, categoryId)) {
                    throw new IllegalArgumentException(
                            "Category no longer exists or contains posts.");
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1451) {
                    throw new IllegalArgumentException(
                            "Cannot delete a category containing posts.");
                }
                throw e;
            }
        }
    }

    // Validate category information
    private Category validateCategory(String name,
                                      String description,
                                      int sortOrder) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name is required.");
        }

        name = name.trim();

        if (name.length() > 50) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 50 characters.");
        }

        if (description != null) {
            description = description.trim();

            if (description.length() > 255) {
                throw new IllegalArgumentException(
                        "Description cannot exceed 255 characters.");
            }

            if (description.isEmpty()) {
                description = null;
            }
        }

        if (sortOrder < 0) {
            throw new IllegalArgumentException(
                    "Sort order cannot be negative.");
        }

        Category category = new Category();

        category.setName(name);
        category.setDescription(description);
        category.setSortOrder(sortOrder);

        return category;
    }

    // Validate category ID
    private void validateCategoryId(long categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }
    }

    // Verify administrator permissions
    private void validateAdmin(Connection connection, long adminId)
            throws SQLException {

        if (adminId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid administrator ID.");
        }

        User admin = userDao.findById(connection, adminId);

        if (admin == null
                || !User.ROLE_ADMIN.equals(admin.getRole())
                || !User.STATUS_ACTIVE.equals(admin.getStatus())) {

            throw new IllegalArgumentException(
                    "Administrator access is required.");
        }
    }
}