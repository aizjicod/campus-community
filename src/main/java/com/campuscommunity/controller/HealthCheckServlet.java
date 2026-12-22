package com.campuscommunity.controller;

import com.campuscommunity.util.DBUtil;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** GET /health: 200 if the application can reach MySQL, otherwise 503. */
@WebServlet("/health")
public class HealthCheckServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        boolean databaseUp = false;
        try {
            databaseUp = DBUtil.isAvailable();
        } catch (SQLException e) {
            // Details go to the Tomcat log only, never to the browser.
            log("Health check: database unavailable", e);
        }

        response.setStatus(databaseUp
                ? HttpServletResponse.SC_OK
                : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(
                "{\"application\":\"UP\",\"database\":\"" + (databaseUp ? "UP" : "DOWN") + "\"}");
    }
}
