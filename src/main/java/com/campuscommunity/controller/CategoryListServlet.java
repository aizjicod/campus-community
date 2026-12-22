package com.campuscommunity.controller;

import com.campuscommunity.service.CategoryService;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Example of the full request path: Servlet, Service, DAO, MySQL, then JSP. */
@WebServlet("/categories")
public class CategoryListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", categoryService.listCategories());
        } catch (SQLException e) {
            // Tomcat logs the cause and shows the shared 500 page.
            throw new ServletException("Could not load categories", e);
        }
        request.getRequestDispatcher("/WEB-INF/views/home/categories.jsp").forward(request, response);
    }
}
