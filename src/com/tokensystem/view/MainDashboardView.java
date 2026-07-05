package com.tokensystem.view;

import com.tokensystem.model.User;
import java.awt.*;
import javax.swing.*;

public class MainDashboardView extends JFrame {
    private final JPanel cardPanel;
    private final CardLayout cardLayout;
    private final User currentUser;

    private AdminDashboardView adminView;
    private SupervisorDashboardView supervisorView;
    private CounterDashboardView counterView;

    public MainDashboardView(User user) {
        this.currentUser = user;
        setTitle("Dashboard - " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        fileMenu.add(logoutItem);
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        // Main content with CardLayout
        cardPanel = new JPanel();
        cardLayout = new CardLayout();
        cardPanel.setLayout(cardLayout);

        // Role-based views
        String role = user.getRole().getRoleName();
        if ("Administrator".equalsIgnoreCase(role)) {
            adminView = new AdminDashboardView(user);
            cardPanel.add(adminView, "Administrator");
        } else if ("Supervisor".equalsIgnoreCase(role)) {
            supervisorView = new SupervisorDashboardView(user);
            cardPanel.add(supervisorView, "Supervisor");
        } else { // CounterStaff
            counterView = new CounterDashboardView(user);
            cardPanel.add(counterView, "CounterStaff");
        }

        add(cardPanel, BorderLayout.CENTER);
        cardLayout.show(cardPanel, role);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginView().setVisible(true);
        }
    }

    // Getters for sub-views
    public AdminDashboardView getAdminView() { return adminView; }
    public SupervisorDashboardView getSupervisorView() { return supervisorView; }
    public CounterDashboardView getCounterView() { return counterView; }

}