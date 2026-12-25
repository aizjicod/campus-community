
package com.campuscommunity.controller;

import com.campuscommunity.model.Post;
import com.campuscommunity.model.User;
import com.campuscommunity.service.CategoryService;
import com.campuscommunity.service.PostService;
import com.campuscommunity.util.ImageUploadUtil;
import com.campuscommunity.util.SessionUtil;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/posts/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class PostServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PostService postService = new PostService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if ("/create".equals(path)) {
            showCreateForm(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/create".equals(path)) {
            createPost(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showCreateForm(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            request.setAttribute(
                "categories",
                categoryService.listCategories()
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/posts/create.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load categories.", e);
        }
    }

    private void createPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        if (currentUser == null) {
            response.sendRedirect(
                request.getContextPath() + "/auth/login"
            );
            return;
        }

        String imagePath = null;

        try {
            Post post = new Post();

            post.setUserId(currentUser.getId());
            post.setTitle(request.getParameter("title"));
            post.setContent(request.getParameter("content"));
            post.setCategoryId(
                Long.parseLong(request.getParameter("categoryId"))
            );
            post.setStatus(Post.STATUS_PUBLISHED);

            Part imagePart = request.getPart("image");

            if (imagePart != null && imagePart.getSize() > 0) {
                imagePath = ImageUploadUtil.saveImage(imagePart);
            }

            Long postId = postService.createPost(post, imagePath);

            response.sendRedirect(
                request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            showCreateError(request, response, e.getMessage());

        } catch (SQLException e) {
            throw new ServletException("Unable to create post.", e);

        } catch (IllegalStateException e) {
            showCreateError(request, response, "The uploaded request is too large.");

        } catch (IOException e) {
            throw e;
        }
    }

    private void showCreateError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        try {
            request.setAttribute("errorMessage", message);
            request.setAttribute(
                "categories",
                categoryService.listCategories()
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/posts/create.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to reload categories.", e);
        }
    }
}
