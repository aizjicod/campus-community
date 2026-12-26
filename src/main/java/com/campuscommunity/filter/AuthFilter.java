
package com.campuscommunity.filter;

import com.campuscommunity.dao.UserDao;
import com.campuscommunity.model.User;
import com.campuscommunity.util.DBUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AuthFilter implements Filter {

    private final UserDao userDao = new UserDao();

    @Override
    public void doFilter(ServletRequest req,
                         ServletResponse res,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        User currentUser = SessionUtil.getCurrentUser(request);

        // Check whether the user is logged in.
        if (currentUser == null || currentUser.getId() == null) {

            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        try (Connection connection = DBUtil.getConnection()) {

            // Retrieve the latest account information.
            User databaseUser = userDao.findById(
                    connection, currentUser.getId());

            // Reject deleted or disabled accounts.
            if (databaseUser == null
                    || !User.STATUS_ACTIVE.equals(databaseUser.getStatus())) {

                SessionUtil.logout(request);

                response.sendRedirect(
                        request.getContextPath() + "/auth/login");
                return;
            }

            // Never store password hashes in the session.
            databaseUser.setPasswordHash(null);

            // Refresh the session with current account information.
            request.getSession().setAttribute(
                    SessionUtil.CURRENT_USER, databaseUser);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to verify user account status.", e);
        }

        // Allow authenticated and active users to continue.
        chain.doFilter(request, response);
    }
}
