package com.campuscommunity.controller;

import com.campuscommunity.service.UserService;
import com.campuscommunity.util.CsrfUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Generate a CSRF token for the registration form.
        request.setAttribute(
                "csrfToken", CsrfUtil.getToken(request));

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Protect registration against CSRF attacks.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String username = request.getParameter("username");
        String nickname = request.getParameter("nickname");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        try {

            // Call the registration service.
            userService.register(
                    username,
                    nickname,
                    email,
                    password,
                    confirmPassword
            );

            // Registration successful.
            request.setAttribute(
                    "successMessage",
                    "Account created successfully! You can now log in."
            );

        } catch (IllegalArgumentException e) {

            // Validation error.
            request.setAttribute(
                    "errorMessage", e.getMessage());

        } catch (SQLException e) {

            // Database error.
            getServletContext().log(
                    "Registration database error", e
            );

            request.setAttribute(
                    "errorMessage",
                    "Something went wrong. Please try again later."
            );
        }

        // Keep the CSRF token available when displaying
        // success messages or validation errors.
        request.setAttribute(
                "csrfToken", CsrfUtil.getToken(request));

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/register.jsp"
        ).forward(request, response);
    }
}