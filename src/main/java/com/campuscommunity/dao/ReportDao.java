
package com.campuscommunity.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.campuscommunity.model.Report;

/**
 * Handles database operations for post reports.
 */
public class ReportDao {

    /**
     * Inserts a report.
     * The database unique constraint prevents duplicate reports.
     */
    public boolean insert(Connection connection, Report report)
            throws SQLException {

        String sql = "INSERT IGNORE INTO reports "
                + "(reporter_id, post_id, reason, description) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, report.getReporterId());
            statement.setLong(2, report.getPostId());
            statement.setString(3, report.getReason());
            statement.setString(4, report.getDescription());

            return statement.executeUpdate() > 0;
        }
    }
}
