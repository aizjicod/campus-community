package com.campuscommunity.controller;

import com.campuscommunity.util.AppConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/uploads/*")
public class UploadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String filename = request.getPathInfo();

        if (filename == null || !filename.matches(
                "/[a-fA-F0-9-]{36}\\.(jpg|png|webp)")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String uploadDirectory = AppConfig.get("upload.dir");

        if (uploadDirectory == null || uploadDirectory.trim().isEmpty()) {
            throw new ServletException("Upload directory is not configured.");
        }

        Path root = Paths.get(uploadDirectory).toRealPath();
        Path file = root.resolve(filename.substring(1)).normalize();

        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = Files.probeContentType(file);

        if (contentType == null ||
                !(contentType.equals("image/jpeg") ||
                  contentType.equals("image/png") ||
                  contentType.equals("image/webp"))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(file));
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "private, max-age=3600");

        try (InputStream input = Files.newInputStream(file)) {
            input.transferTo(response.getOutputStream());
        }
    }
}
