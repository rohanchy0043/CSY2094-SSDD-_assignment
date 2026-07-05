package com.tokensystem.view;

import com.tokensystem.dao.CounterDAO;
import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.model.Counter;
import com.tokensystem.model.Queue;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class CounterDashboardView extends JPanel {
    private JLabel currentTokenLabel;
    private JLabel counterNameLabel;
    private JButton callNextButton, completeButton, skipButton, recallButton;
    private JComboBox<String> serviceCombo;
    private JComboBox<String> priorityCombo;
    private JComboBox<String> counterCombo;
    private JTable waitingQueueTable;
    private DefaultTableModel waitingQueueModel;
    private int currentTokenId;
    private List<Integer> counterIds = new ArrayList<>();
    private List<Integer> serviceIds = new ArrayList<>();
    private final List<Queue> filteredQueues = new ArrayList<>();

    public CounterDashboardView(User user) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Counter Staff - " + user.getFullName(), SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerPanel.add(title, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        topPanel.setOpaque(false);
        topPanel.add(new JLabel("Counter:"));
        counterCombo = new JComboBox<>();
        counterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(counterCombo);

        topPanel.add(new JLabel("Service:"));
        serviceCombo = new JComboBox<>();
        serviceCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(serviceCombo);

        topPanel.add(new JLabel("Priority:"));
        priorityCombo = new JComboBox<>(new String[]{"All", "Normal", "Emergency", "Senior Citizen", "Disabled"});
        priorityCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(priorityCombo);
        headerPanel.add(topPanel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);

        JPanel currentPanel = new JPanel(new GridBagLayout());
        currentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        currentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        counterNameLabel = new JLabel("Counter: --");
        counterNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        currentTokenLabel = new JLabel("Ready");
        currentTokenLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        currentTokenLabel.setForeground(new Color(30, 80, 150));

        gbc.gridy = 0;
        currentPanel.add(counterNameLabel, gbc);
        gbc.gridy = 1;
        currentPanel.add(currentTokenLabel, gbc);
        centerPanel.add(currentPanel, BorderLayout.NORTH);

        JPanel queuePanel = new JPanel(new BorderLayout());
        queuePanel.setBorder(BorderFactory.createTitledBorder("Waiting Queue"));
        queuePanel.setPreferredSize(new Dimension(0, 200));
        String[] cols = {"Token", "Service", "Priority", "Notes"};
        waitingQueueModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        waitingQueueTable = new JTable(waitingQueueModel);
        waitingQueueTable.setRowHeight(30);
        waitingQueueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        waitingQueueTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (row >= 0 && row < filteredQueues.size()) {
                    Token.Priority priority = filteredQueues.get(row).getToken().getPriority();
                    if (priority == Token.Priority.Emergency) {
                        c.setForeground(Color.RED);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    }
                }
                return c;
            }
        });
        waitingQueueTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = waitingQueueTable.getSelectedRow();
                    if (row >= 0 && row < filteredQueues.size()) {
                        showQueueDetails(filteredQueues.get(row));
                    }
                }
            }
        });
        JScrollPane scroll = new JScrollPane(waitingQueueTable);
        queuePanel.add(scroll, BorderLayout.CENTER);
        centerPanel.add(queuePanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        callNextButton = createButton("Call Next", new Color(40, 180, 40));
        completeButton = createButton("Complete", new Color(0, 120, 200));
        recallButton = createButton("Recall", new Color(230, 150, 30));
        skipButton = createButton("Skip", new Color(200, 50, 50));
        bottom.add(callNextButton);
        bottom.add(completeButton);
        bottom.add(recallButton);
        bottom.add(skipButton);
        add(bottom, BorderLayout.SOUTH);

        loadCounters();
        loadServices();

        counterCombo.addActionListener(e -> updateCounterName());
        serviceCombo.addActionListener(e -> fireQueueRefresh());
        priorityCombo.addActionListener(e -> fireQueueRefresh());
        if (counterCombo.getItemCount() > 0) {
            counterCombo.setSelectedIndex(0);
            updateCounterName();
        }
    }

    private void loadCounters() {
        counterCombo.removeAllItems();
        counterIds.clear();
        try {
            CounterDAO counterDAO = new CounterDAO();
            List<Counter> counters = counterDAO.getActiveCounters();
            if (counters.isEmpty()) {
                counterCombo.addItem("No counters");
                counterIds.add(-1);
            } else {
                for (Counter c : counters) {
                    counterCombo.addItem(c.getCounterName() + " (ID: " + c.getCounterId() + ")");
                    counterIds.add(c.getCounterId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            for (int i = 1; i <= 5; i++) {
                counterCombo.addItem("Counter " + i);
                counterIds.add(i);
            }
        }
    }

    private void loadServices() {
        serviceCombo.removeAllItems();
        serviceIds.clear();
        try {
            ServiceDAO serviceDAO = new ServiceDAO();
            List<ServiceType> services = serviceDAO.getActiveServices();
            if (services.isEmpty()) {
                serviceCombo.addItem("No services");
                serviceIds.add(-1);
            } else {
                for (ServiceType s : services) {
                    serviceCombo.addItem(s.getServiceName() + " (" + s.getServiceCode() + ")");
                    serviceIds.add(s.getServiceId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            serviceCombo.addItem("New Account");
            serviceIds.add(1);
            serviceCombo.addItem("Cash Deposit");
            serviceIds.add(2);
            serviceCombo.addItem("Cash Withdrawal");
            serviceIds.add(3);
            serviceCombo.addItem("Complaint");
            serviceIds.add(4);
            serviceCombo.addItem("General Inquiry");
            serviceIds.add(5);
        }
    }

    private void updateCounterName() {
        int idx = counterCombo.getSelectedIndex();
        if (idx >= 0 && idx < counterIds.size()) {
            int id = counterIds.get(idx);
            counterNameLabel.setText("Counter: " + id);
        }
    }

    private void fireQueueRefresh() {
        if (getParent() != null) {
            getParent().revalidate();
            getParent().repaint();
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void showCurrentToken(String token) {
        currentTokenLabel.setText(token);
    }

    public void clearCurrentToken() {
        currentTokenLabel.setText("Ready");
        currentTokenId = 0;
    }

    public void setActionButtonsEnabled(boolean canCallNext, boolean canComplete, boolean canSkip, boolean canRecall) {
        callNextButton.setEnabled(canCallNext);
        completeButton.setEnabled(canComplete);
        skipButton.setEnabled(canSkip);
        recallButton.setEnabled(canRecall);
    }

    public void updateWaitingQueue(List<Queue> queues) {
        waitingQueueModel.setRowCount(0);
        filteredQueues.clear();
        if (queues == null) return;

        String selectedPriority = (String) priorityCombo.getSelectedItem();
        for (Queue q : queues) {
            Token t = q.getToken();
            if (!"All".equals(selectedPriority) && !matchesPriority(t.getPriority(), selectedPriority)) {
                continue;
            }
            filteredQueues.add(q);
            waitingQueueModel.addRow(new Object[]{
                    t.getTokenNumber(),
                    q.getService().getServiceName(),
                    t.getPriority().getDisplayName(),
                    (t.getNotes() == null || t.getNotes().isBlank()) ? "—" : t.getNotes()
            });
        }
    }

    private boolean matchesPriority(Token.Priority priority, String selectedPriority) {
        switch (selectedPriority) {
            case "Normal": return priority == Token.Priority.Normal;
            case "Emergency": return priority == Token.Priority.Emergency;
            case "Senior Citizen": return priority == Token.Priority.SeniorCitizen;
            case "Disabled": return priority == Token.Priority.Disabled;
            default: return true;
        }
    }

    private void showQueueDetails(Queue queue) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setText("Token: " + queue.getToken().getTokenNumber() + "\n"
                + "Service: " + queue.getService().getServiceName() + "\n"
                + "Priority: " + queue.getToken().getPriority().getDisplayName() + "\n\n"
                + "Notes:\n" + (queue.getToken().getNotes() == null || queue.getToken().getNotes().isBlank()
                ? "No notes provided." : queue.getToken().getNotes()));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Token Details", JOptionPane.INFORMATION_MESSAGE);
    }

    public int getSelectedCounterId() {
        int idx = counterCombo.getSelectedIndex();
        if (idx >= 0 && idx < counterIds.size()) {
            return counterIds.get(idx);
        }
        return 0;
    }

    public int getSelectedServiceId() {
        int idx = serviceCombo.getSelectedIndex();
        if (idx >= 0 && idx < serviceIds.size()) {
            return serviceIds.get(idx);
        }
        return -1;
    }

    public JComboBox<String> getServiceCombo() { return serviceCombo; }
    public int getCurrentTokenId() { return currentTokenId; }
    public void setCurrentTokenId(int id) { this.currentTokenId = id; }

    public JButton getCallNextButton() { return callNextButton; }
    public JButton getCompleteButton() { return completeButton; }
    public JButton getSkipButton() { return skipButton; }
    public JButton getRecallButton() { return recallButton; }
    public JComboBox<String> getPriorityCombo() { return priorityCombo; }
}