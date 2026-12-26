package com.campuscommunity.service;

import com.campuscommunity.dao.HomeDao;
import com.campuscommunity.util.DBUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Data for the home page, and the list of posts on a profile page. */
public class HomeService {

    public static final int PAGE_SIZE = 10;

    private static final int SIDE_LIST_SIZE = 3;

    private final HomeDao homeDao = new HomeDao();

    /**
     * Newest posts first. Returns up to PAGE_SIZE + 1 posts, so the servlet knows if there is a next page.
     *
     * @param viewerId   the logged-in user
     * @param tab        "all", "following" (people the user follows) or "saved" (the user's favorites)
     * @param categoryId null means all categories
     * @param q          search words, or "" for no search
     */
    public List<Map<String, Object>> listPosts(long viewerId, String tab, Long categoryId, String q, int page)
            throws SQLException {
        try (Connection connection = DBUtil.getConnection()) {
            return homeDao.findPosts(connection, viewerId, tab, categoryId, q, PAGE_SIZE + 1,
                    (page - 1) * PAGE_SIZE);
        }
    }

    public List<Map<String, Object>> listPostsByUser(long viewerId, long userId) throws SQLException {
        try (Connection connection = DBUtil.getConnection()) {
            return homeDao.findPostsByUser(connection, viewerId, userId);
        }
    }

    public List<Map<String, Object>> listPopularPosts(long viewerId) throws SQLException {
        try (Connection connection = DBUtil.getConnection()) {
            return homeDao.findPopularPosts(connection, viewerId, SIDE_LIST_SIZE);
        }
    }

    public List<Map<String, Object>> listActiveStudents(long viewerId) throws SQLException {
        Timestamp weekAgo = Timestamp.from(Instant.now().minus(Duration.ofDays(7)));
        try (Connection connection = DBUtil.getConnection()) {
            return homeDao.findActiveStudents(connection, viewerId, weekAgo, SIDE_LIST_SIZE);
        }
    }
}
