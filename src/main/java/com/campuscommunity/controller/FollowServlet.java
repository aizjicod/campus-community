package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.FollowService;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/profile/follow")
public class FollowServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final FollowService followService = new FollowService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentUser = SessionUtil.getCurrentUser(request);

        // Make sure the user is logged in.
        if (currentUser == null || currentUser.getId() == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        // Protect follow and unfollow actions against CSRF.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String followingIdParameter =
                request.getParameter("followingId");

        String action = request.getParameter("action");

        long followingId;

        // Validate the target user ID.
        try {
            followingId = Long.parseLong(followingIdParameter);

            if (followingId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID.");
            return;
        }

        try {
            if ("follow".equals(action)) {
                followService.follow(
                        currentUser.getId(), followingId);

            } else if ("unfollow".equals(action)) {
                followService.unfollow(
                        currentUser.getId(), followingId);

            } else {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid follow action.");
                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/profile/view?id=" + followingId);

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "followError", e.getMessage());

            response.sendRedirect(
                    request.getContextPath()
                            + "/profile/view?id=" + followingId);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to update follow relationship.", e);
        }
    }
}