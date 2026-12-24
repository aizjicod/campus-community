package com.campuscommunity.controller;

import com.campuscommunity.service.HomeService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** Shows the home page at "/". Example: /?tab=following&category=4&q=java&page=2 */
@WebServlet("")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient HomeService homeService = new HomeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String tab = request.getParameter("tab");
        if (!"following".equals(tab) && !"saved".equals(tab)) {
            tab = "all";
        }
        String q = request.getParameter("q");
        q = q == null ? "" : q.trim();
        Long categoryId = toNumber(request.getParameter("category"));
        Long pageNumber = toNumber(request.getParameter("page"));
        int page = pageNumber == null ? 1 : (int) Math.min(pageNumber, 10_000);

        // One post more than a page, to know whether there is a next page.
        List<Map<String, Object>> posts = homeService.listPosts(tab, categoryId, q, page);
        boolean hasNextPage = posts.size() > HomeService.PAGE_SIZE;

        request.setAttribute("tab", tab);
        request.setAttribute("q", q);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("page", page);
        request.setAttribute("hasNextPage", hasNextPage);
        request.setAttribute("posts", hasNextPage ? posts.subList(0, HomeService.PAGE_SIZE) : posts);
        request.setAttribute("categories", homeService.listCategories());
        request.setAttribute("activeStudents", homeService.listActiveStudents());
        request.setAttribute("popularPosts", homeService.listPopularPosts());
        request.getRequestDispatcher("/WEB-INF/views/home/home.jsp").forward(request, response);
    }

    /** Returns null when the text is missing or is not a positive number. */
    private static Long toNumber(String text) {
        try {
            long number = Long.parseLong(text);
            return number > 0 ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
