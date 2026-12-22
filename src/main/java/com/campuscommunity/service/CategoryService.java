package com.campuscommunity.service;

import com.campuscommunity.dao.CategoryDao;
import com.campuscommunity.model.Category;
import com.campuscommunity.util.DBUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Example service: opens the connection, applies business rules and calls DAOs. */
public class CategoryService {

    private final CategoryDao categoryDao = new CategoryDao();

    public List<Category> listCategories() throws SQLException {
        try (Connection connection = DBUtil.getConnection()) {
            return categoryDao.findAll(connection);
        }
    }
}
