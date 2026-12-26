
package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/profile/edit")
public class EditProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        request.setAttribute("profileUser", currentUser);

        request.getRequestDispatcher("/WEB-INF/views/profile/edit-profile.jsp")
                .forward(request, response);
    }
}
