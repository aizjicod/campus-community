
package com.campuscommunity.service;

import com.campuscommunity.dao.PostDao;
import com.campuscommunity.dao.ReportDao;
import com.campuscommunity.model.Post;
import com.campuscommunity.model.Report;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Business logic for reporting posts.
 */
public class ReportService {

    private static final Set<String> VALID_REASONS =
            new HashSet<>(Arrays.asList(
                    "SPAM",
                    "HARASSMENT",
                    "INAPPROPRIATE",
                    "MISINFORMATION",
                    "OTHER"
            ));

    private final ReportDao reportDao = new ReportDao();
    private final PostDao postDao = new PostDao();

    public boolean reportPost(Report report) throws SQLException {

        if (report == null
                || report.getReporterId() == null
                || report.getReporterId() <= 0
                || report.getPostId() == null
                || report.getPostId() <= 0) {
            throw new IllegalArgumentException("Invalid report information.");
        }

        String reason = report.getReason();

        if (reason == null || !VALID_REASONS.contains(reason)) {
            throw new IllegalArgumentException("Invalid report reason.");
        }

        String description = report.getDescription();

        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 500 characters."
            );
        }

        if (description != null && description.trim().isEmpty()) {
            report.setDescription(null);
        }

        try (Connection connection = DBUtil.getConnection()) {

            Post post = postDao.findPublishedById(
                    connection,
                    report.getPostId()
            );

            if (post == null) {
                throw new IllegalArgumentException("Post not found.");
            }

            if (post.getUserId().equals(report.getReporterId())) {
                throw new IllegalArgumentException(
                        "You cannot report your own post."
                );
            }

            return reportDao.insert(connection, report);
        }
    }
}
