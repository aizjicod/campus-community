package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/auth/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentUser = SessionUtil.getCurrentUser(request);

        // Redirect unauthenticated users to the login page.
        if (currentUser == null) {
            response.sendRedirect(
                    request.getContextPath() + "/auth/login");
            return;
        }

        // Protect logout against CSRF attacks.
        if (!CsrfUtil.isValid(request)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");
            return;
        }

        // Invalidate the authenticated session.
        SessionUtil.logout(request);

        // Redirect to the login page.
        response.sendRedirect(
                request.getContextPath() + "/auth/login");
    }
}