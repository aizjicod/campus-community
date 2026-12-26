
package com.campuscommunity.dao;

import com.campuscommunity.model.Report;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminReportDao {

    // Retrieve all reports, with pending reports displayed first.
    public List<Report> findAll(Connection connection)
            throws SQLException {

        List<Report> reports = new ArrayList<>();

        String sql = "SELECT * FROM reports "
                + "ORDER BY CASE WHEN status = 'PENDING' "
                + "THEN 0 ELSE 1 END, created_at DESC, id DESC";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                reports.add(mapReport(result));
            }
        }

        return reports;
    }

    // Find a report by its ID.
    public Report findById(Connection connection, long reportId)
            throws SQLException {

        String sql = "SELECT * FROM reports WHERE id = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, reportId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapReport(result);
                }
            }
        }

        return null;
    }

    // Resolve or dismiss a pending report.
    public boolean updateStatus(Connection connection,
                                long reportId,
                                String status,
                                long adminId)
            throws SQLException {

        String sql = "UPDATE reports "
                + "SET status = ?, handled_by = ?, "
                + "handled_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND status = 'PENDING'";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setLong(2, adminId);
            statement.setLong(3, reportId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database result into a Report object.
    private Report mapReport(ResultSet result)
            throws SQLException {

        Report report = new Report();

        report.setId(result.getLong("id"));
        report.setReporterId(result.getLong("reporter_id"));
        report.setPostId(result.getLong("post_id"));
        report.setReason(result.getString("reason"));
        report.setDescription(result.getString("description"));
        report.setStatus(result.getString("status"));

        // handled_by can be NULL for pending reports.
        long handledBy = result.getLong("handled_by");

        if (result.wasNull()) {
            report.setHandledBy(null);
        } else {
            report.setHandledBy(handledBy);
        }

        report.setHandledAt(result.getTimestamp("handled_at"));
        report.setCreatedAt(result.getTimestamp("created_at"));
        report.setUpdatedAt(result.getTimestamp("updated_at"));

        return report;
    }
}
