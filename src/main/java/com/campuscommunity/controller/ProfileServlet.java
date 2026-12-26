package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.FollowService;
import com.campuscommunity.service.HomeService;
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

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();
    private final FollowService followService = new FollowService();
    private final HomeService homeService = new HomeService();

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

        request.setAttribute(
                "csrfToken", CsrfUtil.getToken(request));

        request.setAttribute("profileUser", currentUser);

        try {
            long userId = currentUser.getId();

            request.setAttribute("followerCount",
                    followService.getFollowerCount(userId));
            request.setAttribute("followingCount",
                    followService.getFollowingCount(userId));
            request.setAttribute("posts",
                    homeService.listPostsByUser(userId, userId));

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load profile.", e);
        }

        request.getRequestDispatcher(
                        "/WEB-INF/views/profile/profile.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentUser = SessionUtil.getCurrentUser(request);

        if (currentUser == null || currentUser.getId() == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        // Protect profile updates against CSRF attacks.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        String nickname = request.getParameter("nickname");
        String bio = request.getParameter("bio");

        try {
            userService.updateProfile(
                    currentUser.getId(), nickname, bio);

            // Update the user information stored in the session.
            currentUser.setNickname(nickname.trim());
            currentUser.setBio(bio == null ? null : bio.trim());

            response.sendRedirect(
                    request.getContextPath() + "/profile");

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "errorMessage", e.getMessage());

            request.setAttribute("profileUser", currentUser);

            request.setAttribute(
                    "csrfToken", CsrfUtil.getToken(request));

            request.getRequestDispatcher(
                            "/WEB-INF/views/profile/edit-profile.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to update profile.", e);
        }
    }
}