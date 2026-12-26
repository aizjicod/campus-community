
package com.campuscommunity.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import com.campuscommunity.model.Comment;
import com.campuscommunity.model.Post;
import com.campuscommunity.model.PostDetail;
import com.campuscommunity.model.Report;
import com.campuscommunity.model.User;
import com.campuscommunity.service.PostService;
import com.campuscommunity.service.CategoryService;
import com.campuscommunity.service.CommentService;
import com.campuscommunity.service.FavoriteService;
import com.campuscommunity.service.LikeService;
import com.campuscommunity.service.ReportService;
import com.campuscommunity.util.ImageUploadUtil;
import com.campuscommunity.util.SessionUtil;

@WebServlet("/posts/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class PostServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 10;

    private final PostService postService = new PostService();
    private final CommentService commentService = new CommentService();
    private final CategoryService categoryService = new CategoryService();
    private final LikeService likeService = new LikeService();
    private final FavoriteService favoriteService = new FavoriteService();
    private final ReportService reportService = new ReportService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            listPosts(request, response);
        } else if ("/create".equals(path)) {
            showCreateForm(request, response);
        } else if ("/view".equals(path)) {
            showPostDetail(request, response);
        } else if ("/edit".equals(path)) {
            showEditForm(request, response);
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
        } else if ("/edit".equals(path)) {
            updatePost(request, response);
        } else if ("/delete".equals(path)) {
            deletePost(request, response);
        } else if ("/comment".equals(path)) {
            createComment(request, response);
        } else if ("/comment/delete".equals(path)) {
            deleteComment(request, response);
        } else if ("/like".equals(path)) {
            likePost(request, response);
        } else if ("/unlike".equals(path)) {
            unlikePost(request, response);
        } else if ("/favorite".equals(path)) {
            addFavorite(request, response);
        } else if ("/favorite/remove".equals(path)) {
            removeFavorite(request, response);
       } else if ("/report".equals(path)) {
            reportPost(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * List published posts with optional search and category filters.
     */
    private void listPosts(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String keyword = request.getParameter("q");

            String categoryParam = request.getParameter("categoryId");
            Long categoryId = null;

            if (categoryParam != null && !categoryParam.trim().isEmpty()) {
                categoryId = Long.parseLong(categoryParam);
            }

            int page = 1;
            String pageParam = request.getParameter("page");

            if (pageParam != null && !pageParam.trim().isEmpty()) {
                page = Integer.parseInt(pageParam);
            }

            if (page < 1) {
                page = 1;
            }

            List<Post> posts = postService.listPosts(
                categoryId,
                keyword,
                page,
                PAGE_SIZE + 1
            );

            boolean hasNextPage = posts.size() > PAGE_SIZE;

            if (hasNextPage) {
                posts.remove(posts.size() - 1);
            }

            request.setAttribute("posts", posts);
            request.setAttribute("categories",
                    categoryService.listCategories());
            request.setAttribute("q", keyword);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("page", page);
            request.setAttribute("hasNextPage", hasNextPage);

            request.getRequestDispatcher(
                "/WEB-INF/views/posts/list.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid search or pagination parameter."
            );

        } catch (SQLException e) {
            throw new ServletException("Unable to load posts.", e);
        }
    }

    /**
     * Display a published post with its author, category and images.
     */
    private void showPostDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.trim().isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Post ID is required."
                );
                return;
            }

            Long postId = Long.parseLong(idParam);

            PostDetail post = postService.getPublishedPostDetail(postId);

            if (post == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Post not found."
                );
                return;
            }

            request.setAttribute("post", post);
            request.setAttribute(
                    "images",
                    postService.getPostImages(postId)
            );

            User currentUser = SessionUtil.getCurrentUser(request);
            request.setAttribute("currentUser", currentUser);

            boolean isOwner = currentUser != null
                    && currentUser.getId().equals(post.getUserId());

            request.setAttribute("isOwner", isOwner);

            // likes, favorites, and comments
            request.setAttribute("likeCount", likeService.getLikeCount(postId));

            boolean hasLiked = currentUser != null
                    && likeService.hasUserLiked(postId, currentUser.getId());

            request.setAttribute("hasLiked", hasLiked);

            request.setAttribute(
                    "favoriteCount",
                    favoriteService.getFavoriteCount(postId)
            );

            boolean hasFavorited = currentUser != null
                    && favoriteService.hasUserFavorited(postId, currentUser.getId());

            request.setAttribute("hasFavorited", hasFavorited);

            request.setAttribute(
                    "comments",
                    commentService.getCommentsByPostId(postId)
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/posts/detail.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );

        } catch (SQLException e) {
            throw new ServletException("Unable to load post details.", e);
        }
    }

    private void showEditForm(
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

        try {
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(idParam);
            Post post = postService.getPublishedPost(postId);

            if (post == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if (!post.getUserId().equals(currentUser.getId())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            request.setAttribute("post", post);
            request.setAttribute(
                    "categories",
                    categoryService.listCategories()
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/posts/edit.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to load post for editing.", e);
        }
    }

    private void updatePost(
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

        try {
            Long postId = Long.parseLong(request.getParameter("postId"));

            Post post = new Post();
            post.setId(postId);
            post.setUserId(currentUser.getId());
            post.setTitle(request.getParameter("title"));
            post.setContent(request.getParameter("content"));
            post.setCategoryId(
                    Long.parseLong(request.getParameter("categoryId"))
            );

            boolean updated = postService.updatePost(
                    post,
                    currentUser.getId()
            );

            if (!updated) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Post not found or you cannot edit it."
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post information: " + e.getMessage()
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to update post.", e);
        }
    }

    private void deletePost(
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

        try {
            String idParam = request.getParameter("postId");

            if (idParam == null || idParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(idParam);

            boolean deleted = postService.deletePost(
                    postId,
                    currentUser.getId()
            );

            if (!deleted) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Post not found or you cannot delete it."
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/posts"
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to delete post.", e);
        }
    }


    private void createComment(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setUserId(currentUser.getId());
            comment.setContent(request.getParameter("content"));

            commentService.createComment(comment);

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid comment: " + e.getMessage()
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to create comment.", e);
        }
    }


    private void deleteComment(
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

        try {
            String commentIdParam = request.getParameter("commentId");
            String postIdParam = request.getParameter("postId");

            if (commentIdParam == null || commentIdParam.trim().isEmpty()
                    || postIdParam == null || postIdParam.trim().isEmpty()) {

                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long commentId = Long.parseLong(commentIdParam);
            Long postId = Long.parseLong(postIdParam);

            boolean deleted = commentService.deleteComment(
                    commentId,
                    currentUser.getId()
            );

            if (!deleted) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Comment not found or you cannot delete it."
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid comment information."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to delete comment.", e);
        }
    }


    private void likePost(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            likeService.likePost(postId, currentUser.getId());

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to like post.", e);
        }
    }

    private void unlikePost(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            likeService.unlikePost(postId, currentUser.getId());

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to unlike post.", e);
        }
    }

    private void addFavorite(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            favoriteService.addFavorite(postId, currentUser.getId());

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to add favorite.", e);
        }
    }

    private void removeFavorite(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            favoriteService.removeFavorite(postId, currentUser.getId());

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid post ID."
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to remove favorite.", e);
        }
    }

    private void reportPost(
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

        try {
            String postIdParam = request.getParameter("postId");

            if (postIdParam == null || postIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long postId = Long.parseLong(postIdParam);

            Report report = new Report();
            report.setReporterId(currentUser.getId());
            report.setPostId(postId);
            report.setReason(request.getParameter("reason"));
            report.setDescription(request.getParameter("description"));

            boolean submitted = reportService.reportPost(report);

            if (!submitted) {
                request.getSession().setAttribute(
                        "reportMessage",
                        "You have already reported this post."
                );
            } else {
                request.getSession().setAttribute(
                        "reportMessage",
                        "Your report has been submitted."
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/posts/view?id=" + postId
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid report: " + e.getMessage()
            );
        } catch (SQLException e) {
            throw new ServletException("Unable to submit report.", e);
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
