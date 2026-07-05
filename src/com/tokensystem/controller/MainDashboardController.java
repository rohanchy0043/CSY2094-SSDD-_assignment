package com.tokensystem.controller;

import com.tokensystem.dao.AuditDAO;
import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.dao.UserDAO;
import com.tokensystem.model.User;
import com.tokensystem.service.CounterManager;
import com.tokensystem.service.QueueManager;
import com.tokensystem.view.AdminDashboardView;
import com.tokensystem.view.CounterDashboardView;
import com.tokensystem.view.MainDashboardView;
import com.tokensystem.view.SupervisorDashboardView;

import javax.swing.*;

/**
 * MainDashboardController initializes the appropriate role‑based dashboard
 * and attaches the corresponding controller.
 */
public class MainDashboardController {

    private final MainDashboardView view;
    private final User currentUser;

    public MainDashboardController(MainDashboardView view, User user) {
        this.view = view;
        this.currentUser = user;

        // Determine role and attach appropriate sub‑controller
        String role = user.getRole().getRoleName();

        if ("Administrator".equalsIgnoreCase(role)) {
            AdminDashboardView adminView = view.getAdminView();
            if (adminView != null) {
                new AdminController(
                        adminView,
                        currentUser,
                        new CounterManager(),
                        new UserDAO(),
                        new ServiceDAO(),
                        new AuditDAO(),
                        new QueueManager()
                );
            } else {
                showError("Admin dashboard view is not available.");
            }
        } else if ("Supervisor".equalsIgnoreCase(role)) {
            SupervisorDashboardView supView = view.getSupervisorView();
            if (supView != null) {
                new SupervisorController(supView, currentUser);
            } else {
                showError("Supervisor dashboard view is not available.");
            }
        } else if ("CounterStaff".equalsIgnoreCase(role)) {
            CounterDashboardView counterView = view.getCounterView();
            if (counterView != null) {
                new CounterController(counterView, currentUser);
            } else {
                showError("Counter dashboard view is not available.");
            }
        } else {
            showError("Unknown role: " + role + ". No dashboard available.");
        }
    }

    /**
     * Displays an error message dialog to the user.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(view,
                message,
                "Dashboard Initialization Error",
                JOptionPane.ERROR_MESSAGE);
    }
}