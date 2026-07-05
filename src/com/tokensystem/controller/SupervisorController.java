package com.tokensystem.controller;

import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.Queue;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;
import com.tokensystem.service.QueueManager;
import com.tokensystem.service.ReportManager;
import com.tokensystem.service.TokenService;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.SupervisorDashboardView;

import javax.swing.*;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SupervisorController {

    private final SupervisorDashboardView view;
    private final User currentUser;
    private final QueueManager queueManager;
    private final ReportManager reportManager;
    private final TokenService tokenService;
    private final TokenDAO tokenDAO;          // for cancel operation
    private final Timer refreshTimer;

    public SupervisorController(SupervisorDashboardView view, User user) {
        this.view = view;
        this.currentUser = user;
        queueManager = new QueueManager();
        reportManager = new ReportManager();
        tokenService = new TokenService();
        tokenDAO = new TokenDAO();

        initListeners();
        refreshQueueView();
        refreshTokenCombo();

        refreshTimer = new Timer();
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> refreshQueueView());
            }
        }, 2000, 2000);
    }

    private void initListeners() {
        view.getRefreshQueueBtn().addActionListener(e -> refreshQueueView());
        view.getServiceFilterCombo().addActionListener(e -> refreshQueueView());

        view.getDailyReportBtn().addActionListener(e -> generateDailyReport());
        view.getCounterReportBtn().addActionListener(e -> generateCounterReport());
        view.getServiceReportBtn().addActionListener(e -> generateServiceReport());
        view.getEmployeeReportBtn().addActionListener(e -> generateEmployeeReport());
        view.getExportPdfBtn().addActionListener(e -> exportReport("PDF"));
        view.getExportCsvBtn().addActionListener(e -> exportReport("CSV"));

        view.getTransferBtn().addActionListener(e -> transferToken());
        view.getCancelBtn().addActionListener(e -> cancelSelectedToken());
    }

    private void refreshQueueView() {
        try {
            String filter = (String) view.getServiceFilterCombo().getSelectedItem();
            int serviceId = 0;
            if (!"All".equals(filter)) {
                serviceId = view.getServiceFilterCombo().getSelectedIndex();
            }
            List<Queue> queues = queueManager.getAllQueues(serviceId);
            view.updateQueueTable(queues);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, "Error loading queues: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTokenCombo() {
        try {
            List<Token> waitingTokens = tokenService.getWaitingTokens();
            view.populateTokenCombo(waitingTokens);
        } catch (TokenSystemException ex) {
            // ignore – combo will remain empty
        }
    }

    // ----- Reports -----

    private void generateDailyReport() {
        try {
            String report = reportManager.generateDailyReport(Date.valueOf(LocalDate.now()), currentUser);
            view.setReportText(report);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateCounterReport() {
        String input = JOptionPane.showInputDialog(view, "Enter Counter ID (1-6):");
        if (input == null) return;
        try {
            int counterId = Integer.parseInt(input);
            String report = reportManager.generateCounterReport(Date.valueOf(LocalDate.now()), counterId);
            view.setReportText(report);
        } catch (NumberFormatException | TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, "Invalid input or error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateServiceReport() {
        try {
            String report = reportManager.generateServiceReport(
                    Date.valueOf(LocalDate.now().minusDays(7)),
                    Date.valueOf(LocalDate.now())
            );
            view.setReportText(report);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateEmployeeReport() {
        try {
            String report = reportManager.generateEmployeeReport(
                    Date.valueOf(LocalDate.now().minusDays(30)),
                    Date.valueOf(LocalDate.now())
            );
            view.setReportText(report);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----- Export Reports -----

    private void exportReport(String format) {
        String currentReport = view.getReportText();
        if (currentReport == null || currentReport.isEmpty()) {
            JOptionPane.showMessageDialog(view, "No report to export.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Report");
        chooser.setSelectedFile(new java.io.File("report." + format.toLowerCase()));
        int choice = chooser.showSaveDialog(view);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        String path = chooser.getSelectedFile().getAbsolutePath();
        try {
            if ("PDF".equalsIgnoreCase(format)) {
                reportManager.exportReportToPDF(currentReport, path);
            } else if ("CSV".equalsIgnoreCase(format)) {
                reportManager.exportReportToCSV(currentReport, path);
            }
            JOptionPane.showMessageDialog(view, "Report exported to " + path, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(view, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----- Transfer Token -----

    private void transferToken() {
        String tokenNumber = view.getSelectedTokenNumber();
        if (tokenNumber == null || tokenNumber.equals("No waiting tokens")) {
            view.setTransferStatus("No token selected.");
            return;
        }
        int destServiceId = view.getSelectedDestinationServiceId();
        try {
            queueManager.transferToken(tokenNumber, destServiceId);
            view.setTransferStatus("Token " + tokenNumber + " transferred successfully.");
            refreshTokenCombo();
            refreshQueueView();
        } catch (TokenSystemException ex) {
            view.setTransferStatus("Transfer failed: " + ex.getMessage());
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ----- Cancel Token -----

    private void cancelSelectedToken() {
        int row = view.getQueueTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Select a token from the queue.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String tokenNumber = (String) view.getQueueTable().getValueAt(row, 1); // column 1 = Token
        if (tokenNumber == null || tokenNumber.isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(view,
                "Cancel token " + tokenNumber + "?", "Confirm Cancel",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Token token;
            try {
                token = tokenDAO.getTokenByNumber(tokenNumber);
            } catch (SQLException e) {
                // Wrap SQLException into TokenSystemException
                throw new TokenSystemException("Database error while fetching token: " + e.getMessage(), e);
            }
            if (token == null) {
                JOptionPane.showMessageDialog(view, "Token not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            queueManager.cancelToken(token.getTokenId());
            refreshQueueView();
            refreshTokenCombo();
            view.setTransferStatus("Token " + tokenNumber + " cancelled.");
        } catch (TokenSystemException ex) {
            view.setTransferStatus("Cancel failed: " + ex.getMessage());
            JOptionPane.showMessageDialog(view, "Cancel failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}