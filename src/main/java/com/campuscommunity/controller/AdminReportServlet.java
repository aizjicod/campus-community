
package com.campuscommunity.controller;

import com.campuscommunity.model.User;
import com.campuscommunity.service.AdminReportService;
import com.campuscommunity.util.CsrfUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/reports")
public class AdminReportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminReportService adminReportService =
            new AdminReportService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {

            request.setAttribute("csrfToken",
                    CsrfUtil.getToken(request));

            request.setAttribute("reports",
                    adminReportService.getAllReports());

            request.getRequestDispatcher(
                            "/WEB-INF/views/admin/reports.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load reports.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        // Verify authentication.
        if (currentUser == null || currentUser.getId() == null) {

            response.sendRedirect(
                    request.getContextPath() + "/auth/login");

            return;
        }

        // Verify administrator permissions.
        if (!User.ROLE_ADMIN.equals(currentUser.getRole())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN);

            return;
        }

        // Verify CSRF token.
        if (!CsrfUtil.isValid(request)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid or missing CSRF token.");

            return;
        }

        String reportIdParameter = request.getParameter("reportId");
        String status = request.getParameter("status");

        try {

            long reportId = Long.parseLong(reportIdParameter);

            adminReportService.handleReport(
                    currentUser.getId(),
                    reportId,
                    status);

            request.getSession().setAttribute(
                    "reportSuccess",
                    "Report processed successfully.");

        } catch (NumberFormatException e) {

            request.getSession().setAttribute(
                    "reportError",
                    "Invalid report ID.");

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "reportError",
                    e.getMessage());

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to process report.", e);
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/reports");
    }
}
