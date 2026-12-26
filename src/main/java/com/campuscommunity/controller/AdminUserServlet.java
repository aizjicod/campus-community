
package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.AdminUserService;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminUserService adminUserService =
            new AdminUserService();

    // Display all registered users.
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Generate a CSRF token for the management forms.
            request.setAttribute(
                    "csrfToken", CsrfUtil.getToken(request));

            request.setAttribute(
                    "users", adminUserService.getAllUsers());

            request.getRequestDispatcher(
                            "/WEB-INF/views/admin/users.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load registered users.", e);
        }
    }

    // Enable or disable a user account.
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        // Verify authentication.
        if (currentUser == null || currentUser.getId() == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        // Verify administrator permissions.
        if (!User.ROLE_ADMIN.equals(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Validate the CSRF token.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String userIdParameter = request.getParameter("userId");
        String status = request.getParameter("status");

        try {
            long userId = Long.parseLong(userIdParameter);

            adminUserService.updateUserStatus(
                    currentUser.getId(), userId, status);

            request.getSession().setAttribute(
                    "adminSuccess",
                    "User account status updated successfully.");

        } catch (NumberFormatException e) {

            request.getSession().setAttribute(
                    "adminError", "Invalid user ID.");

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "adminError", e.getMessage());

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to update user account status.", e);
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/users");
    }
}
