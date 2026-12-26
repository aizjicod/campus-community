
package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.UserService;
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            // Authenticate the user.
            User user = userService.login(email, password);

            // Create the session only after successful authentication.
            SessionUtil.login(request, user);

            // Redirect to the homepage.
            response.sendRedirect(request.getContextPath() + "/");

        } catch (IllegalArgumentException e) {

            request.setAttribute("errorMessage", e.getMessage());

            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log("Login database error", e);

            request.setAttribute(
                    "errorMessage",
                    "Something went wrong. Please try again later."
            );

            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                    .forward(request, response);
        }
    }
}
