package com.tokensystem.view;

import com.tokensystem.model.Queue;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.service.QueueManager;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class QueueView extends JPanel {
    private JTable queueTable;
    private DefaultTableModel queueTableModel;
    private JComboBox<String> serviceCombo;
    private JComboBox<String> priorityCombo;
    private JButton refreshButton;
    private JButton closeButton;
    private final List<Integer> serviceIds = new ArrayList<>();
    private List<Queue> allQueues = new ArrayList<>();
    private final List<Queue> filteredQueues = new ArrayList<>();
    private QueueManager queueManager;

    public QueueView() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Queue View"));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Service:"));
        serviceCombo = new JComboBox<>();
        serviceCombo.addItem("All Services");
        serviceCombo.addActionListener(e -> applyFilters());
        topPanel.add(serviceCombo);

        topPanel.add(new JLabel("Priority:"));
        priorityCombo = new JComboBox<>(new String[]{"All", "Normal", "Emergency", "Senior Citizen", "Disabled"});
        priorityCombo.addActionListener(e -> applyFilters());
        topPanel.add(priorityCombo);

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshQueueData());
        topPanel.add(refreshButton);
        add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Position", "Token", "Service", "Priority", "Notes", "Customer", "Wait Time (min)"};
        queueTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        queueTable = new JTable(queueTableModel);
        queueTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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
        queueTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = queueTable.getSelectedRow();
                    if (row >= 0 && row < filteredQueues.size()) {
                        showQueueDetails(filteredQueues.get(row));
                    }
                }
            }
        });
        add(new JScrollPane(queueTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closeButton = new JButton("Close");
        bottomPanel.add(closeButton);
        add(bottomPanel, BorderLayout.SOUTH);

        queueManager = new QueueManager();
    }

    public void populateServices(List<ServiceType> services) {
        serviceCombo.removeAllItems();
        serviceIds.clear();
        serviceCombo.addItem("All Services");
        if (services == null) return;
        for (ServiceType service : services) {
            serviceCombo.addItem(service.getServiceName() + " (" + service.getServiceCode() + ")");
            serviceIds.add(service.getServiceId());
        }
    }

    public void setQueueData(List<Queue> queues) {
        allQueues = queues == null ? new ArrayList<>() : new ArrayList<>(queues);
        applyFilters();
    }

    public void refreshQueueData() {
        try {
            setQueueData(queueManager.getAllQueues(0));
        } catch (Exception ex) {
            setQueueData(new ArrayList<>());
        }
    }

    private void applyFilters() {
        queueTableModel.setRowCount(0);
        filteredQueues.clear();
        if (allQueues == null) return;

        int selectedServiceIndex = serviceCombo.getSelectedIndex();
        int serviceFilterId = selectedServiceIndex > 0 && selectedServiceIndex - 1 < serviceIds.size()
                ? serviceIds.get(selectedServiceIndex - 1)
                : 0;
        Token.Priority priorityFilter = parsePriorityFilter((String) priorityCombo.getSelectedItem());

        int pos = 1;
        for (Queue q : allQueues) {
            if (serviceFilterId > 0 && q.getService().getServiceId() != serviceFilterId) continue;
            if (priorityFilter != null && q.getToken().getPriority() != priorityFilter) continue;

            filteredQueues.add(q);
            long waitMillis = System.currentTimeMillis() - q.getEnqueuedAt().getTime();
            double waitMinutes = waitMillis / 60000.0;
            queueTableModel.addRow(new Object[]{
                    pos++,
                    q.getToken().getTokenNumber(),
                    q.getService().getServiceName(),
                    q.getToken().getPriority().getDisplayName(),
                    (q.getToken().getNotes() == null || q.getToken().getNotes().isBlank()) ? "—" : q.getToken().getNotes(),
                    q.getToken().getCustomerName() != null ? q.getToken().getCustomerName() : "-",
                    String.format("%.1f", waitMinutes)
            });
        }
    }

    private Token.Priority parsePriorityFilter(String value) {
        if (value == null || "All".equals(value)) return null;
        switch (value) {
            case "Normal": return Token.Priority.Normal;
            case "Emergency": return Token.Priority.Emergency;
            case "Senior Citizen": return Token.Priority.SeniorCitizen;
            case "Disabled": return Token.Priority.Disabled;
            default: return null;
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

    public JComboBox<String> getServiceCombo() { return serviceCombo; }
    public JComboBox<String> getPriorityCombo() { return priorityCombo; }
    public JButton getRefreshButton() { return refreshButton; }
    public JButton getCloseButton() { return closeButton; }
}