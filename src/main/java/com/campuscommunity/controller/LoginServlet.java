package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.UserService;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Generate a CSRF token for the login form.
        request.setAttribute(
                "csrfToken", CsrfUtil.getToken(request));

        request.getRequestDispatcher(
                        "/WEB-INF/views/auth/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Protect the login form against CSRF attacks.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            // Authenticate the user.
            User user = userService.login(email, password);

            // Establish the authenticated session.
            SessionUtil.login(request, user);

            // Remove the pre-authentication CSRF token.
            request.getSession().removeAttribute(
                    CsrfUtil.CSRF_TOKEN);

            // Generate a new token after authentication.
            CsrfUtil.getToken(request);

            // Redirect to the homepage.
            response.sendRedirect(
                    request.getContextPath() + "/");

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "errorMessage", e.getMessage());

            request.setAttribute(
                    "csrfToken", CsrfUtil.getToken(request));

            request.getRequestDispatcher(
                            "/WEB-INF/views/auth/login.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Login database error", e);

            request.setAttribute(
                    "errorMessage",
                    "Something went wrong. Please try again later."
            );

            request.setAttribute(
                    "csrfToken", CsrfUtil.getToken(request));

            request.getRequestDispatcher(
                            "/WEB-INF/views/auth/login.jsp")
                    .forward(request, response);
        }
    }
}