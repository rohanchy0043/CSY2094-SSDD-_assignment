package com.tokensystem.view;

import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.service.QueueManager;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class PublicDashboardView extends JFrame {
    private JTabbedPane tabbedPane;
    private JLabel[] counterLabels;
    private JLabel[] counterNameLabels;
    private JTable nextTokensTable;
    private DefaultTableModel nextTokensModel;
    private JComboBox<String> serviceCombo;
    private JRadioButton normalRadio;
    private JRadioButton emergencyRadio;
    private JRadioButton seniorRadio;
    private JRadioButton disabledRadio;
    private JTextArea notesArea;
    private JButton generateButton;
    private JButton viewQueueButton;
    private JLabel resultLabel;
    private JButton staffLoginButton;
    private List<Integer> serviceIds = new ArrayList<>(); // parallel list for IDs

    public PublicDashboardView() {
        setTitle("Token System - Customer Service");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 750);
        setLocationRelativeTo(null);

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // fallback
        }

        getContentPane().setBackground(new Color(245, 248, 250));
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 80, 150));
        header.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("Welcome to Token System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        staffLoginButton = new JButton("Staff Login");
        staffLoginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        staffLoginButton.setBackground(Color.WHITE);
        staffLoginButton.setForeground(new Color(30, 80, 150));
        staffLoginButton.setFocusPainted(false);
        staffLoginButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerRight.setOpaque(false);
        headerRight.add(staffLoginButton);
        header.add(headerRight, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tabbedPane.setBackground(new Color(245, 248, 250));

        tabbedPane.addTab("Live Display", createDisplayPanel());
        tabbedPane.addTab("Get Token", createGeneratePanel());

        // Load services once when the token form is first opened.
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1 && serviceCombo != null && serviceCombo.getItemCount() == 0) {
                populateServices();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        JLabel statusBar = new JLabel("Select a service and generate your token. Wait for your turn on the display.");
        statusBar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
                new EmptyBorder(10, 20, 10, 20)
        ));
        statusBar.setBackground(new Color(240, 244, 248));
        statusBar.setOpaque(true);
        add(statusBar, BorderLayout.SOUTH);

        populateServices(); // initial load
        populateCounters();
        startRefreshTimer();
    }

    private JPanel createDisplayPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 248, 250));

JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setOpaque(false);
        counterLabels = new JLabel[6];
        counterNameLabels = new JLabel[6];

        for (int i = 0; i < 6; i++) {
            JPanel card = new JPanel(new BorderLayout(0, 8));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
            ));
            card.setPreferredSize(new Dimension(220, 150));

            JLabel nameLabel = new JLabel("Counter " + (i + 1), SwingConstants.CENTER);
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            nameLabel.setForeground(new Color(30, 80, 150));
            card.add(nameLabel, BorderLayout.NORTH);
            counterNameLabels[i] = nameLabel;

            counterLabels[i] = new JLabel("Ready", SwingConstants.CENTER);
            counterLabels[i].setFont(new Font("Segoe UI", Font.BOLD, 28));
            counterLabels[i].setForeground(new Color(40, 180, 40));
            card.add(counterLabels[i], BorderLayout.CENTER);

            gridPanel.add(card);
        }

        panel.add(gridPanel, BorderLayout.CENTER);

        // Next in Queue table
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true),
                "Next in Queue",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 18),
                new Color(30, 80, 150)
        ));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setPreferredSize(new Dimension(0, 240));

        String[] cols = {"Position", "Token", "Service", "Priority"};
        nextTokensModel = new DefaultTableModel(cols, 0);
        nextTokensTable = new JTable(nextTokensModel);
        nextTokensTable.setRowHeight(35);
        nextTokensTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        nextTokensTable.getTableHeader().setBackground(new Color(30, 80, 150));
        nextTokensTable.getTableHeader().setForeground(Color.WHITE);
        nextTokensTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nextTokensTable.setShowGrid(false);
        nextTokensTable.setIntercellSpacing(new Dimension(0, 0));

        JScrollPane tableScroll = new JScrollPane(nextTokensTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        tableScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        tableScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        bottomPanel.add(tableScroll, BorderLayout.CENTER);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createGeneratePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 248, 250));
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        JLabel formTitle = new JLabel("Generate Your Service Token");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        formTitle.setForeground(new Color(30, 80, 150));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(formTitle, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Service:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        serviceCombo = new JComboBox<>();
        serviceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        serviceCombo.setPreferredSize(new Dimension(250, 35));
        panel.add(serviceCombo, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JPanel priorityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        priorityPanel.setOpaque(false);
        normalRadio = new JRadioButton("Normal", true);
        emergencyRadio = new JRadioButton("Emergency");
        seniorRadio = new JRadioButton("Senior Citizen");
        disabledRadio = new JRadioButton("Disabled");
        ButtonGroup priorityGroup = new ButtonGroup();
        priorityGroup.add(normalRadio);
        priorityGroup.add(emergencyRadio);
        priorityGroup.add(seniorRadio);
        priorityGroup.add(disabledRadio);
        priorityPanel.add(normalRadio);
        priorityPanel.add(emergencyRadio);
        priorityPanel.add(seniorRadio);
        priorityPanel.add(disabledRadio);
        panel.add(priorityPanel, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        notesArea = new JTextArea(4, 20);
        notesArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        JScrollPane scroll = new JScrollPane(notesArea);
        scroll.setPreferredSize(new Dimension(280, 100));
        panel.add(scroll, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnPanel.setOpaque(false);

        generateButton = new JButton("Generate Token");
        generateButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        generateButton.setBackground(new Color(30, 80, 150));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);
        generateButton.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        generateButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPanel.add(generateButton);

        viewQueueButton = new JButton("View Queue");
        viewQueueButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        viewQueueButton.setBackground(new Color(0, 120, 200));
        viewQueueButton.setForeground(Color.WHITE);
        viewQueueButton.setFocusPainted(false);
        viewQueueButton.setBorder(BorderFactory.createEmptyBorder(12, 40, 12, 40));
        viewQueueButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPanel.add(viewQueueButton);
        panel.add(btnPanel, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        resultLabel = new JLabel("", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setForeground(new Color(40, 180, 40));
        panel.add(resultLabel, gbc);

        return panel;
    }

    public void showQueueDialog() {
        JDialog dialog = new JDialog(this, "Queue Status", true);
        QueueView queueView = new QueueView();
        try {
            QueueManager queueManager = new QueueManager();
            queueView.populateServices(new ServiceDAO().getActiveServices());
            queueView.setQueueData(queueManager.getAllQueues(0));
        } catch (Exception ex) {
            queueView.populateServices(new ArrayList<>());
            queueView.setQueueData(new ArrayList<>());
        }
        dialog.setContentPane(queueView);
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Loads active services from DB and populates the combo, storing IDs in a parallel list.
     */
    private void populateServices() {
        int selectedServiceId = getSelectedServiceId();
        serviceCombo.removeAllItems();
        serviceIds.clear();
        try {
            ServiceDAO serviceDAO = new ServiceDAO();
            List<ServiceType> services = serviceDAO.getActiveServices();
            if (services.isEmpty()) {
                serviceCombo.addItem("No active services");
                serviceIds.add(-1);
            } else {
                for (ServiceType s : services) {
                    serviceCombo.addItem(s.getServiceName() + " (" + s.getServiceCode() + ")");
                    serviceIds.add(s.getServiceId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // fallback hardcoded
            serviceCombo.addItem("New Account (NA)");
            serviceIds.add(1);
            serviceCombo.addItem("Cash Deposit (CD)");
            serviceIds.add(2);
            serviceCombo.addItem("Cash Withdrawal (CW)");
            serviceIds.add(3);
            serviceCombo.addItem("Complaint (CO)");
            serviceIds.add(4);
            serviceCombo.addItem("General Inquiry (GI)");
            serviceIds.add(5);
        }

        if (selectedServiceId > 0) {
            for (int i = 0; i < serviceIds.size(); i++) {
                if (serviceIds.get(i) == selectedServiceId) {
                    serviceCombo.setSelectedIndex(i);
                    break;
                }
            }
        } else if (serviceCombo.getItemCount() > 0) {
            serviceCombo.setSelectedIndex(0);
        }
    }

    private void populateCounters() {
        try {
            com.tokensystem.dao.CounterDAO dao = new com.tokensystem.dao.CounterDAO();
            java.util.List<com.tokensystem.model.Counter> counters = dao.getActiveCounters();
            for (int i = 0; i < counterNameLabels.length; i++) {
                if (i < counters.size()) {
                    com.tokensystem.model.Counter c = counters.get(i);
                    counterNameLabels[i].setText(c.getCounterName());
                    counterLabels[i].setText("Ready");
                    counterLabels[i].setForeground(c.isActive() ? new Color(40, 180, 40) : Color.GRAY);
                    counterNameLabels[i].setVisible(true);
                    counterLabels[i].setVisible(true);
                    counterNameLabels[i].getParent().setVisible(true);
                } else {
                    counterNameLabels[i].setText("Counter " + (i + 1));
                    counterLabels[i].setText("-");
                    counterLabels[i].setForeground(Color.GRAY);
                    counterNameLabels[i].setVisible(false);
                    counterLabels[i].setVisible(false);
                    counterNameLabels[i].getParent().setVisible(false);
                }
            }
        } catch (SQLException ex) {
            // ignore and keep defaults
        }
    }

    private void startRefreshTimer() {
        new Timer(3000, e -> {
            populateCounters();
            populateServices();
        }).start();
    }

    // Getters
    public JLabel[] getCounterLabels() { return counterLabels; }
    public JTable getNextTokensTable() { return nextTokensTable; }
    public DefaultTableModel getNextTokensModel() { return nextTokensModel; }
    public JComboBox<String> getServiceCombo() { return serviceCombo; }
    public JTextArea getNotesArea() { return notesArea; }
    public JButton getGenerateButton() { return generateButton; }
    public JButton getViewQueueButton() { return viewQueueButton; }
    public JLabel getResultLabel() { return resultLabel; }
    public JButton getStaffLoginButton() { return staffLoginButton; }

    /**
     * Returns the selected service ID from the parallel list.
     */
    public int getSelectedServiceId() {
        int idx = serviceCombo.getSelectedIndex();
        if (idx >= 0 && idx < serviceIds.size()) {
            return serviceIds.get(idx);
        }
        return -1;
    }

    public Token.Priority getSelectedPriority() {
        if (emergencyRadio.isSelected()) {
            return Token.Priority.Emergency;
        }
        if (seniorRadio.isSelected()) {
            return Token.Priority.SeniorCitizen;
        }
        if (disabledRadio.isSelected()) {
            return Token.Priority.Disabled;
        }
        return Token.Priority.Normal;
    }

    public void updateCounterDisplay(int index, String token, Color color) {
        if (index >= 0 && index < counterLabels.length) {
            counterLabels[index].setText(token);
            counterLabels[index].setForeground(color);
        }
    }

    public void updateNextTokens(Map<Integer, List<Token>> nextMap) {
        nextTokensModel.setRowCount(0);
        if (nextMap == null || nextMap.isEmpty()) {
            nextTokensModel.addRow(new Object[]{"-", "No waiting tokens", "-", "-"});
            return;
        }
        int pos = 1;
        for (Map.Entry<Integer, List<Token>> entry : nextMap.entrySet()) {
            for (Token t : entry.getValue()) {
                nextTokensModel.addRow(new Object[]{
                        pos++,
                        t.getTokenNumber(),
                        t.getService().getServiceName(),
                        t.getPriority().getDisplayName()
                });
            }
        }
    }

    public void showGeneratedToken(String tokenNumber) {
        resultLabel.setText("Your token: " + tokenNumber + " — Please wait for your turn!");
        resultLabel.setForeground(new Color(40, 180, 40));
        notesArea.setText("");
        tabbedPane.setSelectedIndex(0);
    }

    public void showError(String message) {
        resultLabel.setText("Error: " + message);
        resultLabel.setForeground(Color.RED);
    }
}