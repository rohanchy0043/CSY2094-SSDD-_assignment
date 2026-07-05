package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Report;
import com.tokensystem.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    private Connection connection;
    private UserDAO userDAO;

    public ReportDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
        userDAO = new UserDAO();
    }

    public boolean createReport(Report report) throws SQLException {
        String sql = "INSERT INTO reports (report_name, report_type, generated_by, file_path) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, report.getReportName());
            pstmt.setString(2, report.getReportType());
            pstmt.setInt(3, report.getGeneratedBy().getUserId());
            pstmt.setString(4, report.getFilePath());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) report.setReportId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public Report getReportById(int id) throws SQLException {
        String sql = "SELECT * FROM reports WHERE report_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Report> getReportsByUser(int userId) throws SQLException {
        List<Report> list = new ArrayList<>();
        String sql = "SELECT * FROM reports WHERE generated_by = ? ORDER BY generated_at DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Report> getAllReports() throws SQLException {
        List<Report> list = new ArrayList<>();
        String sql = "SELECT * FROM reports ORDER BY generated_at DESC";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean deleteReport(int id) throws SQLException {
        String sql = "DELETE FROM reports WHERE report_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Report mapRow(ResultSet rs) throws SQLException {
        Report r = new Report();
        r.setReportId(rs.getInt("report_id"));
        r.setReportName(rs.getString("report_name"));
        r.setReportType(rs.getString("report_type"));
        r.setGeneratedAt(rs.getTimestamp("generated_at"));
        r.setFilePath(rs.getString("file_path"));
        try {
            User user = userDAO.getUserById(rs.getInt("generated_by"));
            r.setGeneratedBy(user);
        } catch (SQLException e) { /* ignore */ }
        return r;
    }
}