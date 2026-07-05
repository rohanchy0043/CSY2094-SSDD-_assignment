package com.tokensystem.view;

import com.tokensystem.model.AuditLog;
import com.tokensystem.model.Counter;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.User;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class AdminDashboardView extends JPanel {

    private static final Color PRIMARY_COLOR = new Color(30, 80, 150);
    private static final Color PRIMARY_LIGHT = new Color(240, 248, 255);
    private static final Color SUCCESS_COLOR = new Color(40, 180, 40);
    private static final Color DANGER_COLOR = new Color(200, 50, 50);

    private JTabbedPane tabbedPane;
    private JLabel statusBarLabel;

    // Dashboard
    private JLabel totalCountersLabel;
    private JLabel activeCountersLabel;
    private JLabel totalUsersLabel;
    private JLabel activeUsersLabel;
    private JLabel totalServicesLabel;
    private JLabel activeServicesLabel;
    private JTextArea recentActivitiesArea;

    // Counters
    private JTable counterTable;
    private DefaultTableModel counterTableModel;
    private JButton addCounterBtn;
    private JButton deleteCounterBtn;
    private JButton refreshCountersBtn;
    private JTextField counterSearchField;
    private JButton counterSearchBtn;
    private JComboBox<String> counterStatusFilter;

    // Users
    private JTable userTable;
    private DefaultTableModel userTableModel;
    private JButton addUserBtn;
    private JButton deleteUserBtn;
    private JButton resetPasswordBtn;
    private JButton refreshUsersBtn;
    private JComboBox<String> userRoleFilter;

    // Services
    private JTable serviceTable;
    private DefaultTableModel serviceTableModel;
    private JButton addServiceBtn;
    private JButton deleteServiceBtn;
    private JButton refreshServicesBtn;

    // Audit Log
    private JTable auditTable;
    private DefaultTableModel auditTableModel;
    private JButton refreshAuditBtn;

    // Backup
    private JButton backupNowBtn;
    private JButton restoreBtn;
    private JLabel backupStatusLabel;

    // System Controls
    private JButton suspendQueueBtn;
    private JButton resumeQueueBtn;
    private JButton archiveDataBtn;
    private JComboBox<String> queueSelector;

    public AdminDashboardView(User user) {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(new Color(245, 248, 250));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Admin Dashboard - " + user.getFullName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(PRIMARY_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        JLabel roleLabel = new JLabel("Role: " + user.getRole().getRoleName());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(Color.GRAY);
        headerPanel.add(roleLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Counters", createCounterPanel());
        tabbedPane.addTab("Users", createUserPanel());
        tabbedPane.addTab("Services", createServicePanel());
        tabbedPane.addTab("Audit Log", createAuditPanel());
        tabbedPane.addTab("Backup & Restore", createBackupPanel());
        tabbedPane.addTab("System Controls", createSystemControlPanel());
        add(tabbedPane, BorderLayout.CENTER);

        // Status Bar
        statusBarLabel = new JLabel("Ready");
        statusBarLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusBarLabel.setForeground(Color.DARK_GRAY);
        statusBarLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        add(statusBarLabel, BorderLayout.SOUTH);

        setStatus("Admin dashboard ready.");
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        summaryPanel.setOpaque(false);
        totalCountersLabel = new JLabel("0");
        activeCountersLabel = new JLabel("Active: 0");
        totalUsersLabel = new JLabel("0");
        activeUsersLabel = new JLabel("Active: 0");
        totalServicesLabel = new JLabel("0");
        activeServicesLabel = new JLabel("Active: 0");
        summaryPanel.add(createStatCard("Counters", totalCountersLabel, activeCountersLabel));
        summaryPanel.add(createStatCard("Users", totalUsersLabel, activeUsersLabel));
        summaryPanel.add(createStatCard("Services", totalServicesLabel, activeServicesLabel));
        panel.add(summaryPanel, BorderLayout.NORTH);

        JPanel activityPanel = new JPanel(new BorderLayout(8, 8));
        activityPanel.setOpaque(false);
        activityPanel.setBorder(BorderFactory.createTitledBorder("Recent Activities"));
        recentActivitiesArea = new JTextArea();
        recentActivitiesArea.setEditable(false);
        recentActivitiesArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recentActivitiesArea.setLineWrap(true);
        recentActivitiesArea.setWrapStyleWord(true);
        recentActivitiesArea.setBackground(new Color(248, 250, 252));
        activityPanel.add(new JScrollPane(recentActivitiesArea), BorderLayout.CENTER);
        panel.add(activityPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, JLabel detailLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(12, 12, 12, 12)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(PRIMARY_COLOR);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(30, 80, 150));
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailLabel.setForeground(Color.GRAY);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(detailLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createCounterPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel topPanel = new JPanel(new BorderLayout(12, 10));
        topPanel.setOpaque(false);

        JPanel toolbarCard = new JPanel(new BorderLayout(10, 8));
        toolbarCard.setOpaque(false);
        toolbarCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        addCounterBtn = createButton("Add Counter", PRIMARY_COLOR);
        deleteCounterBtn = createButton("Delete", DANGER_COLOR);
        refreshCountersBtn = createButton("Refresh", new Color(100, 100, 100));
        leftActions.add(addCounterBtn);
        leftActions.add(deleteCounterBtn);
        leftActions.add(refreshCountersBtn);

        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);
        rightFilters.add(new JLabel("Search:"));
        counterSearchField = new JTextField(12);
        rightFilters.add(counterSearchField);
        counterSearchBtn = createButton("Search", new Color(0, 120, 200));
        rightFilters.add(counterSearchBtn);
        rightFilters.add(new JLabel("Status:"));
        counterStatusFilter = new JComboBox<>(new String[]{"All", "Active", "Inactive"});
        counterStatusFilter.setPreferredSize(new Dimension(110, 32));
        rightFilters.add(counterStatusFilter);

        toolbarCard.add(leftActions, BorderLayout.WEST);
        toolbarCard.add(rightFilters, BorderLayout.EAST);
        topPanel.add(toolbarCard, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), "Counters"),
                new EmptyBorder(8, 8, 8, 8)));

        String[] cols = {"No.", "ID", "Name", "Status"};
        counterTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        counterTable = new JTable(counterTableModel);
        styleTable(counterTable);
        counterTable.getColumnModel().getColumn(0).setMaxWidth(50);
        counterTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        counterTable.getColumnModel().getColumn(1).setMinWidth(0);
        counterTable.getColumnModel().getColumn(1).setMaxWidth(0);
        counterTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        counterTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        counterTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = counterTable.getSelectedRow();
                    if (row >= 0) {
                        int id = (int) counterTableModel.getValueAt(row, 1);
                        firePropertyChange("editCounter", -1, id);
                    }
                }
            }
        });
        JScrollPane sp = new JScrollPane(counterTable);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(sp, BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel topPanel = new JPanel(new BorderLayout(12, 10));
        topPanel.setOpaque(false);

        JPanel toolbarCard = new JPanel(new BorderLayout(10, 8));
        toolbarCard.setOpaque(false);
        toolbarCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        addUserBtn = createButton("Add User", PRIMARY_COLOR);
        deleteUserBtn = createButton("Delete", DANGER_COLOR);
        resetPasswordBtn = createButton("Reset Password", new Color(230, 150, 30));
        refreshUsersBtn = createButton("Refresh", new Color(100, 100, 100));
        leftActions.add(addUserBtn);
        leftActions.add(deleteUserBtn);
        leftActions.add(resetPasswordBtn);
        leftActions.add(refreshUsersBtn);

        JPanel rightFilters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightFilters.setOpaque(false);
        rightFilters.add(new JLabel("Role Filter:"));
        userRoleFilter = new JComboBox<>(new String[]{"All", "Administrator", "Supervisor", "CounterStaff"});
        userRoleFilter.setPreferredSize(new Dimension(140, 32));
        rightFilters.add(userRoleFilter);

        toolbarCard.add(leftActions, BorderLayout.WEST);
        toolbarCard.add(rightFilters, BorderLayout.EAST);
        topPanel.add(toolbarCard, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), "User Accounts"),
                new EmptyBorder(8, 8, 8, 8)));

        String[] cols = {"No.", "ID", "Username", "Full Name", "Role", "Assigned Counter", "Status"};
        userTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        userTable = new JTable(userTableModel);
        styleTable(userTable);
        userTable.getColumnModel().getColumn(0).setMaxWidth(50);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setMinWidth(0);
        userTable.getColumnModel().getColumn(1).setMaxWidth(0);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(5).setPreferredWidth(170);
        userTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = userTable.getSelectedRow();
                    if (row >= 0) {
                        int id = (int) userTableModel.getValueAt(row, 1);
                        firePropertyChange("editUser", -1, id);
                    }
                }
            }
        });
        JScrollPane sp = new JScrollPane(userTable);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(sp, BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createServicePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel topPanel = new JPanel(new BorderLayout(12, 10));
        topPanel.setOpaque(false);

        JPanel toolbarCard = new JPanel(new BorderLayout(10, 8));
        toolbarCard.setOpaque(false);
        toolbarCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        addServiceBtn = createButton("Add Service", PRIMARY_COLOR);
        deleteServiceBtn = createButton("Delete", DANGER_COLOR);
        refreshServicesBtn = createButton("Refresh", new Color(100, 100, 100));
        actions.add(addServiceBtn);
        actions.add(deleteServiceBtn);
        actions.add(refreshServicesBtn);
        toolbarCard.add(actions, BorderLayout.WEST);
        topPanel.add(toolbarCard, BorderLayout.CENTER);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), "Service Types"),
                new EmptyBorder(8, 8, 8, 8)));

        String[] cols = {"No.", "ID", "Service Name", "Code", "Status"};
        serviceTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        serviceTable = new JTable(serviceTableModel);
        styleTable(serviceTable);
        serviceTable.getColumnModel().getColumn(0).setMaxWidth(50);
        serviceTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        serviceTable.getColumnModel().getColumn(1).setMinWidth(0);
        serviceTable.getColumnModel().getColumn(1).setMaxWidth(0);
        serviceTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        serviceTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        serviceTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        serviceTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = serviceTable.getSelectedRow();
                    if (row >= 0) {
                        int id = (int) serviceTableModel.getValueAt(row, 1);
                        firePropertyChange("toggleService", -1, id);
                    }
                }
            }
        });
        JScrollPane sp = new JScrollPane(serviceTable);
        sp.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(sp, BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAuditPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbar.setOpaque(false);
        refreshAuditBtn = createButton("Refresh Log", new Color(100, 100, 100));
        toolbar.add(refreshAuditBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Timestamp", "User ID", "Event", "Details"};
        auditTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        auditTable = new JTable(auditTableModel);
        styleTable(auditTable);
        auditTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        auditTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        JScrollPane sp = new JScrollPane(auditTable);
        sp.setBorder(BorderFactory.createEmptyBorder());
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBackupPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        backupNowBtn = createButton("Perform Manual Backup", new Color(0, 120, 200));
        restoreBtn = createButton("Restore from Backup", DANGER_COLOR);
        backupStatusLabel = new JLabel("Last backup: Not performed yet.");
        backupStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(backupNowBtn, gbc);
        gbc.gridy = 1;
        panel.add(restoreBtn, gbc);
        gbc.gridy = 2;
        panel.add(backupStatusLabel, gbc);
        JLabel info = new JLabel("Automatic daily backup runs at 2:00 AM.");
        info.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        info.setForeground(Color.GRAY);
        gbc.gridy = 3;
        panel.add(info, gbc);
        return panel;
    }

    private JPanel createSystemControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel queueLabel = new JLabel("Select Queue:");
        queueSelector = new JComboBox<>(new String[]{"All Queues", "New Account", "Cash Deposit", "Withdrawal", "Complaint", "General Inquiry"});
        queueSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        suspendQueueBtn = createButton("Suspend Queue", new Color(230, 150, 30));
        resumeQueueBtn = createButton("Resume Queue", SUCCESS_COLOR);

        gbc.gridy = 0; panel.add(queueLabel, gbc);
        gbc.gridy = 1; panel.add(queueSelector, gbc);
        gbc.gridy = 2; panel.add(suspendQueueBtn, gbc);
        gbc.gridy = 3; panel.add(resumeQueueBtn, gbc);

        archiveDataBtn = createButton("Archive Data Older Than 1 Year", new Color(150, 100, 0));
        gbc.gridy = 4; panel.add(archiveDataBtn, gbc);

        JLabel warning = new JLabel("Archived records are moved to a separate database.");
        warning.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        warning.setForeground(Color.GRAY);
        gbc.gridy = 5; panel.add(warning, gbc);
        return panel;
    }

    private JPanel createSectionHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(6, 2));
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(PRIMARY_COLOR);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 110, 125));
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.CENTER);
        return header;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(new Color(20, 20, 20));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                if ("No.".equalsIgnoreCase(t.getColumnName(col))) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                }
                return c;
            }
        });
        for (int i = 0; i < table.getColumnCount(); i++) {
            String colName = table.getColumnName(i);
            if ("Status".equals(colName)) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusCellRenderer());
            }
        }
    }

    private static class StatusCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String status = value != null ? value.toString() : "";
            if ("Active".equalsIgnoreCase(status) || "Enabled".equalsIgnoreCase(status)) {
                label.setForeground(new Color(40, 180, 40));
                label.setBackground(new Color(232, 245, 233));
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            } else if ("Inactive".equalsIgnoreCase(status) || "Disabled".equalsIgnoreCase(status)) {
                label.setForeground(new Color(200, 50, 50));
                label.setBackground(new Color(252, 235, 235));
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            } else {
                label.setText(status);
                label.setOpaque(false);
            }
            label.setText(status);
            return label;
        }
    }

    // ================== UPDATE METHODS ==================

    public void updateCounterTable(List<Counter> counters) {
        counterTableModel.setRowCount(0);
        if (counters == null) return;
        int pos = 1;
        for (Counter c : counters) {
            counterTableModel.addRow(new Object[]{
                    pos++,
                    c.getCounterId(),
                    c.getCounterName(),
                    c.isActive() ? "Active" : "Inactive"
            });
        }
        setStatus("Counters: " + counters.size() + " records.");
    }

    public void updateUserTable(List<User> users, List<Counter> counters) {
        userTableModel.setRowCount(0);
        if (users == null) return;
        int pos = 1;
        for (User u : users) {
            String assignedName = "-";
            if (u.getAssignedCounterId() != null) {
                for (Counter c : counters) {
                    if (c.getCounterId() == u.getAssignedCounterId()) {
                        assignedName = c.getCounterName();
                        break;
                    }
                }
                if ("-".equals(assignedName)) {
                    assignedName = "Counter " + u.getAssignedCounterId();
                }
            }
            userTableModel.addRow(new Object[]{
                    pos++,
                    u.getUserId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getRole().getRoleName(),
                    assignedName,
                    u.isActive() ? "Active" : "Inactive"
            });
        }
        setStatus("Users: " + users.size() + " records.");
    }

    public void updateServiceTable(List<ServiceType> services) {
        serviceTableModel.setRowCount(0);
        if (services == null) return;
        int pos = 1;
        for (ServiceType s : services) {
            serviceTableModel.addRow(new Object[]{
                    pos++,
                    s.getServiceId(),
                    s.getServiceName(),
                    s.getServiceCode(),
                    s.isActive() ? "Enabled" : "Disabled"
            });
        }
        setStatus("Services: " + services.size() + " records.");
    }

    public void updateAuditLog(List<AuditLog> logs) {
        auditTableModel.setRowCount(0);
        if (logs == null) return;
        for (AuditLog log : logs) {
            Integer userId = log.getUser() != null ? log.getUser().getUserId() : null;
            auditTableModel.addRow(new Object[]{
                    log.getCreatedAt(),
                    userId,
                    log.getAction(),
                    log.getDescription()
            });
        }
        setStatus("Audit log: " + logs.size() + " entries.");
    }

    public void updateDashboardSummary(int totalCounters, int activeCounters, int totalUsers, int activeUsers,
                                      int totalServices, int activeServices, int auditCount, List<AuditLog> recentLogs) {
        if (totalCountersLabel == null) return;
        totalCountersLabel.setText(String.valueOf(totalCounters));
        activeCountersLabel.setText("Active: " + activeCounters);
        totalUsersLabel.setText(String.valueOf(totalUsers));
        activeUsersLabel.setText("Active: " + activeUsers);
        totalServicesLabel.setText(String.valueOf(totalServices));
        activeServicesLabel.setText("Active: " + activeServices);

        StringBuilder sb = new StringBuilder();
        if (recentLogs == null || recentLogs.isEmpty()) {
            sb.append("No recent activity recorded.");
        } else {
            int limit = Math.min(recentLogs.size(), 8);
            for (int i = 0; i < limit; i++) {
                AuditLog log = recentLogs.get(i);
                String userName = log.getUser() != null ? log.getUser().getUsername() : "System";
                sb.append(String.format("[%s] %s — %s%n", log.getCreatedAt(), userName, log.getDescription()));
            }
        }
        recentActivitiesArea.setText(sb.toString());
        setStatus("Dashboard refreshed with " + auditCount + " audit entries.");
    }

    public void setBackupStatus(String message) {
        backupStatusLabel.setText(message);
    }

    public void setStatus(String message) {
        statusBarLabel.setText(message);
    }

    // ================== GETTERS (including delete buttons) ==================

    public JButton getAddCounterBtn() { return addCounterBtn; }
    public JButton getDeleteCounterBtn() { return deleteCounterBtn; }
    public JButton getRefreshCountersBtn() { return refreshCountersBtn; }
    public JTextField getCounterSearchField() { return counterSearchField; }
    public JButton getCounterSearchBtn() { return counterSearchBtn; }
    public JComboBox<String> getCounterStatusFilter() { return counterStatusFilter; }
    public JTable getCounterTable() { return counterTable; }

    public JButton getAddUserBtn() { return addUserBtn; }
    public JButton getDeleteUserBtn() { return deleteUserBtn; }
    public JButton getResetPasswordBtn() { return resetPasswordBtn; }
    public JButton getRefreshUsersBtn() { return refreshUsersBtn; }
    public JComboBox<String> getUserRoleFilter() { return userRoleFilter; }
    public JTable getUserTable() { return userTable; }

    public JButton getAddServiceBtn() { return addServiceBtn; }
    public JButton getDeleteServiceBtn() { return deleteServiceBtn; }
    public JButton getRefreshServicesBtn() { return refreshServicesBtn; }
    public JTable getServiceTable() { return serviceTable; }

    public JButton getRefreshAuditBtn() { return refreshAuditBtn; }
    public JTable getAuditTable() { return auditTable; }

    public JButton getBackupNowBtn() { return backupNowBtn; }
    public JButton getRestoreBtn() { return restoreBtn; }

    public JButton getSuspendQueueBtn() { return suspendQueueBtn; }
    public JButton getResumeQueueBtn() { return resumeQueueBtn; }
    public JButton getArchiveDataBtn() { return archiveDataBtn; }
    public JComboBox<String> getQueueSelector() { return queueSelector; }
}