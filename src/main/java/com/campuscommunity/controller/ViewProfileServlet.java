
package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.FollowService;
import com.campuscommunity.service.UserService;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/profile/view")
public class ViewProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();
    private final FollowService followService = new FollowService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParameter = request.getParameter("id");

        try {
            long userId = Long.parseLong(idParameter);

            User profileUser = userService.findUserById(userId);

            if (profileUser == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "User not found.");
                return;
            }

            User currentUser = SessionUtil.getCurrentUser(request);

            boolean isOwnProfile =
                    currentUser.getId().equals(profileUser.getId());

            request.setAttribute("profileUser", profileUser);
            request.setAttribute("isOwnProfile", isOwnProfile);

            request.setAttribute(
                    "followerCount",
                    followService.getFollowerCount(userId));

            request.setAttribute(
                    "followingCount",
                    followService.getFollowingCount(userId));

            // Check whether the logged-in user follows this profile.
            boolean isFollowing = false;

            if (!isOwnProfile) {
                isFollowing = followService.isFollowing(
                        currentUser.getId(),
                        profileUser.getId());
            }

            request.setAttribute("isFollowing", isFollowing);

            request.getRequestDispatcher(
                            "/WEB-INF/views/profile/view-profile.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID.");

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load user profile.", e);
        }
    }
}
