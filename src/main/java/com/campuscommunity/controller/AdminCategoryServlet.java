package com.campuscommunity.controller;

import com.campuscommunity.model.Category;
import com.campuscommunity.model.User;
import com.campuscommunity.service.AdminCategoryService;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminCategoryService adminCategoryService =
            new AdminCategoryService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        if (currentUser == null || currentUser.getId() == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        if (!User.ROLE_ADMIN.equals(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            request.setAttribute(
                    "csrfToken", CsrfUtil.getToken(request));

            request.setAttribute(
                    "categories",
                    adminCategoryService.getAllCategories());

            String action = request.getParameter("action");

            if ("edit".equals(action)) {

                long categoryId = Long.parseLong(
                        request.getParameter("id"));

                Category category =
                        adminCategoryService.getCategoryById(categoryId);

                if (category == null) {
                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Category not found.");
                    return;
                }

                request.setAttribute("editCategory", category);
            }

            request.getRequestDispatcher(
                            "/WEB-INF/views/admin/categories.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid category ID.");

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load categories.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        if (currentUser == null || currentUser.getId() == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        if (!User.ROLE_ADMIN.equals(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {

                String name = request.getParameter("name");
                String description =
                        request.getParameter("description");

                int sortOrder = Integer.parseInt(
                        request.getParameter("sortOrder"));

                adminCategoryService.createCategory(
                        currentUser.getId(),
                        name,
                        description,
                        sortOrder);

                request.getSession().setAttribute(
                        "categorySuccess",
                        "Category created successfully.");

            } else if ("update".equals(action)) {

                long categoryId = Long.parseLong(
                        request.getParameter("categoryId"));

                String name = request.getParameter("name");
                String description =
                        request.getParameter("description");

                int sortOrder = Integer.parseInt(
                        request.getParameter("sortOrder"));

                adminCategoryService.updateCategory(
                        currentUser.getId(),
                        categoryId,
                        name,
                        description,
                        sortOrder);

                request.getSession().setAttribute(
                        "categorySuccess",
                        "Category updated successfully.");

            } else if ("delete".equals(action)) {

                long categoryId = Long.parseLong(
                        request.getParameter("categoryId"));

                adminCategoryService.deleteCategory(
                        currentUser.getId(),
                        categoryId);

                request.getSession().setAttribute(
                        "categorySuccess",
                        "Category deleted successfully.");

            } else {

                throw new IllegalArgumentException(
                        "Invalid category action.");
            }

        } catch (NumberFormatException e) {

            request.getSession().setAttribute(
                    "categoryError",
                    "Invalid category ID or sort order.");

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "categoryError",
                    e.getMessage());

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to manage categories.", e);
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/categories");
    }
}