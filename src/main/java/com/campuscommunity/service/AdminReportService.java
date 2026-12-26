
package com.campuscommunity.service;

import com.campuscommunity.dao.AdminReportDao;
import com.campuscommunity.dao.UserDao;
import com.campuscommunity.model.Report;
import com.campuscommunity.model.User;
import com.campuscommunity.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminReportService {

    private final AdminReportDao reportDao = new AdminReportDao();
    private final UserDao userDao = new UserDao();

    // Retrieve all submitted reports.
    public List<Report> getAllReports() throws SQLException {

        try (Connection connection = DBUtil.getConnection()) {
            return reportDao.findAll(connection);
        }
    }

    // Resolve or dismiss a report.
    public void handleReport(long adminId, long reportId,
                             String status) throws SQLException {

        // Validate IDs.
        if (adminId <= 0 || reportId <= 0) {
            throw new IllegalArgumentException("Invalid ID.");
        }

        // Only RESOLVED and DISMISSED are valid decisions.
        if (!Report.STATUS_RESOLVED.equals(status)
                && !Report.STATUS_DISMISSED.equals(status)) {

            throw new IllegalArgumentException(
                    "Invalid report status.");
        }

        try (Connection connection = DBUtil.getConnection()) {

            // Verify administrator permissions.
            User admin = userDao.findById(connection, adminId);

            if (admin == null
                    || !User.ROLE_ADMIN.equals(admin.getRole())
                    || !User.STATUS_ACTIVE.equals(admin.getStatus())) {

                throw new IllegalArgumentException(
                        "Administrator access is required.");
            }

            // Verify that the report exists.
            Report report = reportDao.findById(connection, reportId);

            if (report == null) {
                throw new IllegalArgumentException(
                        "Report not found.");
            }

            // Prevent already processed reports from being changed.
            if (!Report.STATUS_PENDING.equals(report.getStatus())) {

                throw new IllegalArgumentException(
                        "This report has already been processed.");
            }

            // Record the moderation decision.
            boolean updated = reportDao.updateStatus(
                    connection, reportId, status, adminId);

            if (!updated) {
                throw new IllegalArgumentException(
                        "The report is no longer pending or no longer exists.");
            }
        }
    }
}
