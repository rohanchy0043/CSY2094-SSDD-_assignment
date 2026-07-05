package com.tokensystem.view;

import com.tokensystem.model.Queue;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SupervisorDashboardView extends JPanel {
    private User currentUser;
    private JTabbedPane tabbedPane;

    // Queue Monitor
    private JTable queueTable;
    private DefaultTableModel queueTableModel;
    private JButton refreshQueueBtn;
    private JButton cancelBtn;              // NEW
    private JComboBox<String> serviceFilterCombo;
    private JLabel metricsLabel;

    // Reports
    private JButton dailyReportBtn, counterReportBtn, serviceReportBtn, employeeReportBtn;
    private JButton exportPdfBtn, exportCsvBtn;
    private JTextArea reportDisplayArea;

    // Transfer
    private JComboBox<String> sourceTokenCombo;
    private JComboBox<String> destServiceCombo;
    private JButton transferBtn;
    private JLabel transferStatusLabel;

    public SupervisorDashboardView(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Supervisor Dashboard - " + user.getFullName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Queue Monitor", createQueueMonitorPanel());
        tabbedPane.addTab("Reports", createReportsPanel());
        tabbedPane.addTab("Transfer Token", createTransferPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JLabel statusBar = new JLabel("Ready");
        statusBar.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusBar.setBorder(new EmptyBorder(5, 5, 5, 5));
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createQueueMonitorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Service:"));
        serviceFilterCombo = new JComboBox<>(new String[]{"All", "New Account", "Cash Deposit", "Cash Withdrawal", "Complaint", "General Inquiry"});
        top.add(serviceFilterCombo);
        refreshQueueBtn = new JButton("Refresh");
        top.add(refreshQueueBtn);

        // Cancel button
        cancelBtn = new JButton("Cancel Selected");
        cancelBtn.setBackground(new Color(200, 50, 50));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        top.add(cancelBtn);

        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Service", "Token", "Customer", "Priority", "Wait Time (min)", "Position"};
        queueTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        queueTable = new JTable(queueTableModel);
        queueTable.setRowHeight(30);
        queueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        queueTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueTable.setShowGrid(false);
        JScrollPane scroll = new JScrollPane(queueTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel metricsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        metricsPanel.add(new JLabel("Queue Metrics: "));
        metricsLabel = new JLabel("Total waiting: 0 | Avg wait: 0.0 min");
        metricsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        metricsPanel.add(metricsLabel);
        panel.add(metricsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        dailyReportBtn = new JButton("Daily Service Report");
        counterReportBtn = new JButton("Counter Performance");
        serviceReportBtn = new JButton("Service Type Report");
        employeeReportBtn = new JButton("Employee Productivity");
        exportPdfBtn = new JButton("Export PDF");
        exportCsvBtn = new JButton("Export CSV");
        btnPanel.add(dailyReportBtn);
        btnPanel.add(counterReportBtn);
        btnPanel.add(serviceReportBtn);
        btnPanel.add(employeeReportBtn);
        btnPanel.add(exportPdfBtn);
        btnPanel.add(exportCsvBtn);
        panel.add(btnPanel, BorderLayout.NORTH);

        reportDisplayArea = new JTextArea();
        reportDisplayArea.setEditable(false);
        reportDisplayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(reportDisplayArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Report Output"));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTransferPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Select Token to Transfer:"), gbc);
        gbc.gridx = 1;
        sourceTokenCombo = new JComboBox<>();
        sourceTokenCombo.setPreferredSize(new Dimension(200, 30));
        panel.add(sourceTokenCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Destination Service:"), gbc);
        gbc.gridx = 1;
        destServiceCombo = new JComboBox<>(new String[]{"New Account", "Cash Deposit", "Cash Withdrawal", "Complaint", "General Inquiry"});
        panel.add(destServiceCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        transferBtn = new JButton("Transfer Token");
        transferBtn.setBackground(new Color(0, 120, 200));
        transferBtn.setForeground(Color.WHITE);
        transferBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        transferBtn.setFocusPainted(false);
        panel.add(transferBtn, gbc);

        row++;
        transferStatusLabel = new JLabel(" ");
        transferStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = row;
        panel.add(transferStatusLabel, gbc);

        return panel;
    }

    // ================== Update Methods ==================
    public void updateQueueTable(List<Queue> queues) {
        queueTableModel.setRowCount(0);
        if (queues == null) return;
        int total = 0;
        double totalWait = 0;
        for (Queue q : queues) {
            Token t = q.getToken();
            long waitMillis = System.currentTimeMillis() - q.getEnqueuedAt().getTime();
            double waitMinutes = waitMillis / 60000.0;
            queueTableModel.addRow(new Object[]{
                    q.getService().getServiceName(),
                    t.getTokenNumber(),
                    t.getCustomerName() != null ? t.getCustomerName() : "Guest",
                    t.getPriority().name(),
                    String.format("%.1f", waitMinutes),
                    q.getPosition()
            });
            total++;
            totalWait += waitMinutes;
        }
        double avg = total > 0 ? totalWait / total : 0;
        metricsLabel.setText("Total waiting: " + total + " | Avg wait: " + String.format("%.1f", avg) + " min");
    }

    public void setReportText(String text) {
        reportDisplayArea.setText(text);
    }

    public String getReportText() {
        return reportDisplayArea.getText();
    }

    public void setTransferStatus(String msg) {
        transferStatusLabel.setText(msg);
    }

    public void populateTokenCombo(List<Token> tokens) {
        sourceTokenCombo.removeAllItems();
        if (tokens == null || tokens.isEmpty()) {
            sourceTokenCombo.addItem("No waiting tokens");
            return;
        }
        for (Token t : tokens) {
            sourceTokenCombo.addItem(t.getTokenNumber());
        }
    }

    public String getSelectedTokenNumber() {
        return (String) sourceTokenCombo.getSelectedItem();
    }

    public int getSelectedDestinationServiceId() {
        return destServiceCombo.getSelectedIndex() + 1;
    }

    // Getters
    public JButton getRefreshQueueBtn() { return refreshQueueBtn; }
    public JButton getCancelBtn() { return cancelBtn; }
    public JComboBox<String> getServiceFilterCombo() { return serviceFilterCombo; }
    public JButton getDailyReportBtn() { return dailyReportBtn; }
    public JButton getCounterReportBtn() { return counterReportBtn; }
    public JButton getServiceReportBtn() { return serviceReportBtn; }
    public JButton getEmployeeReportBtn() { return employeeReportBtn; }
    public JButton getExportPdfBtn() { return exportPdfBtn; }
    public JButton getExportCsvBtn() { return exportCsvBtn; }
    public JButton getTransferBtn() { return transferBtn; }
    public JTable getQueueTable() { return queueTable; }
}