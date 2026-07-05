package com.tokensystem.service;

import com.tokensystem.dao.CounterDAO;
import com.tokensystem.dao.ReportDAO;
import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.Report;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;
import com.tokensystem.util.TokenSystemException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class ReportManager {
    private ReportDAO reportDAO;
    private TokenDAO tokenDAO;
    private CounterDAO counterDAO;

    public ReportManager() {
        reportDAO = new ReportDAO();
        tokenDAO = new TokenDAO();
        counterDAO = new CounterDAO();
    }

    // ================== Daily Report ==================
    public String generateDailyReport(Date date, User generatedBy) throws TokenSystemException {
        try {
            List<Token> tokens = tokenDAO.getTokensForDate(date);
            long served = tokens.stream().filter(t -> t.getStatus() == Token.Status.Completed).count();
            long cancelled = tokens.stream().filter(t -> t.getStatus() == Token.Status.Cancelled).count();
            long waiting = tokens.stream().filter(t -> t.getStatus() == Token.Status.Waiting).count();
            double avgWait = tokens.stream()
                    .filter(t -> t.getStatus() == Token.Status.Completed && t.getCompletedAt() != null)
                    .mapToLong(t -> t.getCompletedAt().getTime() - t.getGeneratedAt().getTime())
                    .average().orElse(0) / 60000.0;

            String csv = "Date,Served,Cancelled,Waiting,AvgWaitMinutes\n" +
                    date + "," + served + "," + cancelled + "," + waiting + "," + String.format("%.2f", avgWait);

            Report report = new Report();
            report.setReportName("Daily Report " + date);
            report.setReportType("Daily");
            report.setGeneratedBy(generatedBy);
            report.setFilePath("reports/daily_" + date + ".csv");
            reportDAO.createReport(report);

            return csv;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to generate daily report", e);
        }
    }

    // ================== Counter Report ==================
    public String generateCounterReport(Date date, int counterId) throws TokenSystemException {
        try {
            List<Token> tokens = tokenDAO.getTokensForDate(date).stream()
                    .filter(t -> t.getCounter() != null && t.getCounter().getCounterId() == counterId)
                    .collect(Collectors.toList());

            long served = tokens.stream().filter(t -> t.getStatus() == Token.Status.Completed).count();
            double avgService = tokens.stream()
                    .filter(t -> t.getCompletedAt() != null && t.getCalledAt() != null)
                    .mapToLong(t -> t.getCompletedAt().getTime() - t.getCalledAt().getTime())
                    .average().orElse(0) / 60000.0;

            return "Counter " + counterId + " Report for " + date + "\n" +
                    "Served: " + served + "\n" +
                    "Average Service Time: " + String.format("%.2f", avgService) + " min";
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to generate counter report", e);
        }
    }

    // ================== Service Report ==================
    public String generateServiceReport(Date start, Date end) throws TokenSystemException {
        try {
            List<Token> tokens = tokenDAO.getTokensForDate(start);
            StringBuilder sb = new StringBuilder();
            sb.append("Service Report\n");
            sb.append("Period: ").append(start).append(" to ").append(end).append("\n");
            sb.append("Total tokens: ").append(tokens.size()).append("\n");
            sb.append("Completed: ").append(tokens.stream().filter(t -> t.getStatus() == Token.Status.Completed).count()).append("\n");
            sb.append("Waiting: ").append(tokens.stream().filter(t -> t.getStatus() == Token.Status.Waiting).count()).append("\n");
            return sb.toString();
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to generate service report", e);
        }
    }

    // ================== Employee Report ==================
    public String generateEmployeeReport(Date start, Date end) throws TokenSystemException {
        try {
            List<Token> tokens = tokenDAO.getTokensForDate(start);
            StringBuilder sb = new StringBuilder();
            sb.append("Employee Productivity Report\n");
            sb.append("Period: ").append(start).append(" to ").append(end).append("\n");
            sb.append("Processed tokens: ").append(tokens.stream().filter(t -> t.getStatus() == Token.Status.Completed).count()).append("\n");
            sb.append("Pending tokens: ").append(tokens.stream().filter(t -> t.getStatus() == Token.Status.Waiting).count()).append("\n");
            return sb.toString();
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to generate employee report", e);
        }
    }

    // ================== Export Methods ==================
    public void exportReportToCSV(String reportText, String filePath) throws IOException {
        File file = new File(filePath.endsWith(".csv") ? filePath : filePath + ".csv");
        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(reportText);
        }
    }

    public void exportReportToPDF(String reportText, String filePath) throws IOException {
        File file = new File(filePath.endsWith(".pdf") ? filePath : filePath + ".pdf");
        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();

        String escaped = escapePdfText(reportText);
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");
        pdf.append("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        pdf.append("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        pdf.append("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

        String content = "BT /F1 11 Tf 50 760 Td " + escaped + " Tj ET";
        pdf.append("4 0 obj\n<< /Length 0 >>\nstream\n");
        pdf.append(content).append("\nendstream\nendobj\n");
        pdf.append("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        int xrefOffset = pdf.length();
        pdf.append("xref\n0 6\n0000000000 65535 f \n");
        pdf.append("0000000010 00000 n \n");
        pdf.append("0000000062 00000 n \n");
        pdf.append("0000000119 00000 n \n");
        pdf.append("0000000200 00000 n \n");
        pdf.append("0000000300 00000 n \n");
        pdf.append("trailer\n<< /Size 6 /Root 1 0 R >>\n");
        pdf.append("startxref\n").append(xrefOffset).append("\n%%EOF\n");

        try (FileWriter fw = new FileWriter(file)) {
            fw.write(pdf.toString());
        }
    }

    private String escapePdfText(String text) {
        String escaped = text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        return "(" + escaped.replace("\n", ") Tj\n0 -14 Td (") + ")";
    }

    // ================== Additional DAO methods ==================
    public List<Report> getReportsByUser(int userId) throws TokenSystemException {
        try {
            return reportDAO.getReportsByUser(userId);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to fetch reports", e);
        }
    }
}