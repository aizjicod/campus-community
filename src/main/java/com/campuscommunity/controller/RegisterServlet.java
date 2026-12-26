
package com.campuscommunity.controller;

import com.campuscommunity.service.UserService;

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

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String nickname = request.getParameter("nickname");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        try {

            // Call the registration service
            userService.register(
                    username,
                    nickname,
                    email,
                    password,
                    confirmPassword
            );

            // Registration successful
            request.setAttribute(
                    "successMessage",
                    "Account created successfully! You can now log in."
            );

        } catch (IllegalArgumentException e) {

            // Validation error
            request.setAttribute("errorMessage", e.getMessage());

        } catch (SQLException e) {

            // Database error
            getServletContext().log(
                    "Registration database error", e
            );

            request.setAttribute(
                    "errorMessage",
                    "Something went wrong. Please try again later."
            );
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/auth/register.jsp"
        ).forward(request, response);
    }
}
