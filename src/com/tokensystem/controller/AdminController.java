package com.tokensystem.controller;

import com.tokensystem.dao.*;
import com.tokensystem.model.*;
import com.tokensystem.service.CounterManager;
import com.tokensystem.service.QueueManager;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.AdminDashboardView;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

public class AdminController {

    private final AdminDashboardView view;
    private final User currentUser;
    private final CounterManager counterManager;
    private final UserDAO userDAO;
    private final ServiceDAO serviceDAO;
    private final AuditDAO auditDAO;
    private final QueueManager queueManager;

    public AdminController(AdminDashboardView view, User user,
                           CounterManager counterManager,
                           UserDAO userDAO,
                           ServiceDAO serviceDAO,
                           AuditDAO auditDAO,
                           QueueManager queueManager) {

        if (user == null || !"Administrator".equalsIgnoreCase(user.getRole().getRoleName())) {
            throw new SecurityException("Access denied: Administrator role required.");
        }

        this.view = view;
        this.currentUser = user;
        this.counterManager = counterManager;
        this.userDAO = userDAO;
        this.serviceDAO = serviceDAO;
        this.auditDAO = auditDAO;
        this.queueManager = queueManager;

        initListeners();
        refreshAllData();
        view.setStatus("Admin controller ready.");
    }

    private void initListeners() {
        view.getAddCounterBtn().addActionListener(e -> showAddCounterDialog());
        view.getDeleteCounterBtn().addActionListener(e -> deleteSelectedCounter());
        view.getRefreshCountersBtn().addActionListener(e -> refreshCounters());
        view.getCounterSearchBtn().addActionListener(e -> searchCounters());
        view.getCounterStatusFilter().addActionListener(e -> filterCounters());
        view.addPropertyChangeListener("editCounter", evt -> showEditCounterDialog((int) evt.getNewValue()));

        view.getAddUserBtn().addActionListener(e -> showAddUserDialog());
        view.getDeleteUserBtn().addActionListener(e -> deleteSelectedUser());
        view.getResetPasswordBtn().addActionListener(e -> resetSelectedUserPassword());
        view.getRefreshUsersBtn().addActionListener(e -> refreshUsers());
        view.getUserRoleFilter().addActionListener(e -> filterUsers());
        view.addPropertyChangeListener("editUser", evt -> showEditUserDialog((int) evt.getNewValue()));

        view.getAddServiceBtn().addActionListener(e -> showAddServiceDialog());
        view.getDeleteServiceBtn().addActionListener(e -> deleteSelectedService());
        view.getRefreshServicesBtn().addActionListener(e -> refreshServices());
        view.addPropertyChangeListener("toggleService", evt -> toggleService((int) evt.getNewValue()));

        view.getRefreshAuditBtn().addActionListener(e -> refreshAudit());

        view.getBackupNowBtn().addActionListener(e -> performBackup());
        view.getRestoreBtn().addActionListener(e -> performRestore());

        view.getSuspendQueueBtn().addActionListener(e -> suspendQueue());
        view.getResumeQueueBtn().addActionListener(e -> resumeQueue());
        view.getArchiveDataBtn().addActionListener(e -> archiveData());
    }

    private void refreshAllData() {
        refreshCounters();
        refreshUsers();
        refreshServices();
        refreshAudit();
        refreshDashboardSummary();
        view.setBackupStatus("Last backup: Not performed yet.");
    }

    // ----- Counters -----
    private void refreshCounters() {
        try {
            view.updateCounterTable(counterManager.getAllCounters());
            refreshDashboardSummary();
        } catch (TokenSystemException ex) {
            showError("Refresh counters", ex);
        }
    }

    private void searchCounters() {
        String query = view.getCounterSearchField().getText().trim().toLowerCase();
        if (query.isEmpty()) { refreshCounters(); return; }
        try {
            List<Counter> all = counterManager.getAllCounters();
            List<Counter> filtered = all.stream()
                    .filter(c -> c.getCounterName().toLowerCase().contains(query))
                    .collect(Collectors.toList());
            view.updateCounterTable(filtered);
        } catch (TokenSystemException ex) {
            showError("Search counters", ex);
        }
    }

    private void filterCounters() {
        String filter = (String) view.getCounterStatusFilter().getSelectedItem();
        try {
            List<Counter> all = counterManager.getAllCounters();
            List<Counter> filtered = all.stream()
                    .filter(c -> "All".equals(filter) ||
                            ("Active".equals(filter) && c.isActive()) ||
                            ("Inactive".equals(filter) && !c.isActive()))
                    .collect(Collectors.toList());
            view.updateCounterTable(filtered);
        } catch (TokenSystemException ex) {
            showError("Filter counters", ex);
        }
    }

    private void showAddCounterDialog() {
        JTextField nameField = new JTextField(20);
        JCheckBox activeCheck = new JCheckBox("Active", true);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Counter Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Status:"));
        panel.add(activeCheck);

        int result = JOptionPane.showConfirmDialog(view, panel, "Add Counter",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Counter name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Counter c = new Counter();
            c.setCounterName(name);
            c.setActive(activeCheck.isSelected());
            counterManager.addCounter(c);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("COUNTER_ADDED");
            log.setDescription("Added counter: " + name + " (Active: " + activeCheck.isSelected() + ")");
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshCounters();
            view.setStatus("Counter added: " + name);
        } catch (Exception ex) {
            showError("Add counter", ex);
        }
    }

    private void deleteSelectedCounter() {
        int row = view.getCounterTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Select a counter to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = getSelectedId(view.getCounterTable());
        int confirm = JOptionPane.showConfirmDialog(view, "Delete counter ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            counterManager.deleteCounter(id, currentUser);
            refreshCounters();
            view.setStatus("Counter deleted.");
        } catch (TokenSystemException ex) {
            showError("Delete counter", ex);
        }
    }

    private int getSelectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        Object value = table.getValueAt(row, 1);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private void showEditCounterDialog(int counterId) {
        try {
            List<Counter> all = counterManager.getAllCounters();
            Counter c = all.stream().filter(ct -> ct.getCounterId() == counterId).findFirst().orElse(null);
            if (c == null) {
                JOptionPane.showMessageDialog(view, "Counter not found.");
                return;
            }
            String name = JOptionPane.showInputDialog(view, "Edit name:", c.getCounterName());
            if (name == null) return;
            int activeOpt = JOptionPane.showConfirmDialog(view, "Is counter active?", "Active", JOptionPane.YES_NO_OPTION);
            boolean active = (activeOpt == JOptionPane.YES_OPTION);

            c.setCounterName(name.trim());
            c.setActive(active);
            counterManager.updateCounter(c);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("COUNTER_UPDATED");
            log.setDescription("Updated counter ID " + counterId + " to: " + name + " (Active: " + active + ")");
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshCounters();
            view.setStatus("Counter updated: " + c.getCounterName());
        } catch (Exception ex) {
            showError("Edit counter", ex);
        }
    }

    // ----- Users -----
    private void refreshUsers() {
        try {
            List<Counter> counters = counterManager.getAllCounters();
            view.updateUserTable(userDAO.getAllUsers(), counters);
            refreshDashboardSummary();
        } catch (Exception ex) {
            showError("Refresh users", ex);
        }
    }

    private void filterUsers() {
        String role = (String) view.getUserRoleFilter().getSelectedItem();
        if ("All".equals(role)) { refreshUsers(); return; }
        try {
            List<Counter> counters = counterManager.getAllCounters();
            List<User> all = userDAO.getAllUsers();
            List<User> filtered = all.stream()
                    .filter(u -> u.getRole().getRoleName().equalsIgnoreCase(role))
                    .collect(Collectors.toList());
            view.updateUserTable(filtered, counters);
        } catch (Exception ex) {
            showError("Filter users", ex);
        }
    }

    private void showAddUserDialog() {
        JTextField usernameField = new JTextField(15);
        JTextField fullNameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"CounterStaff", "Supervisor", "Administrator"});
        JCheckBox activeCheck = new JCheckBox("Active", true);

        // Assigned counter selection
        JComboBox<String> assignedCounterCombo = new JComboBox<>();
        assignedCounterCombo.addItem("None");
        try {
            for (Counter c : counterManager.getAllCounters()) {
                assignedCounterCombo.addItem(c.getCounterId() + ": " + c.getCounterName());
            }
        } catch (TokenSystemException ignore) {}

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Username:")); panel.add(usernameField);
        panel.add(new JLabel("Full Name:")); panel.add(fullNameField);
        panel.add(new JLabel("Password:")); panel.add(passwordField);
        panel.add(new JLabel("Role:")); panel.add(roleCombo);
        panel.add(new JLabel("Assigned Counter:")); panel.add(assignedCounterCombo);
        panel.add(new JLabel("Status:")); panel.add(activeCheck);

        int result = JOptionPane.showConfirmDialog(view, panel, "Add New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String username = usernameField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String roleName = (String) roleCombo.getSelectedItem();

                int roleId = "Administrator".equals(roleName) ? 1 :
                    "Supervisor".equals(roleName) ? 2 : 3;
                Role role = new Role(roleId, roleName);
            User u = new User();
            u.setUsername(username);
            u.setFullName(fullName);
            u.setPasswordHash(com.tokensystem.util.PasswordHasher.hash(password));
            u.setRole(role);
                u.setActive(activeCheck.isSelected());
                String assigned = (String) assignedCounterCombo.getSelectedItem();
                if (assigned != null && !assigned.equals("None") && assigned.contains(":")) {
                try { u.setAssignedCounterId(Integer.parseInt(assigned.split(":" )[0])); } catch (NumberFormatException ignored) {}
                }
            userDAO.createUser(u);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("USER_ADDED");
            log.setDescription("Added user: " + username + " with role " + roleName);
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshUsers();
            view.setStatus("User added: " + username);
        } catch (Exception ex) {
            showError("Add user", ex);
        }
    }

    private void deleteSelectedUser() {
        int row = view.getUserTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Select a user to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = getSelectedId(view.getUserTable());
        int confirm = JOptionPane.showConfirmDialog(view, "Delete user ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            // Prevent self-deletion
            if (id == currentUser.getUserId()) {
                JOptionPane.showMessageDialog(view, "You cannot delete your own account.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            userDAO.deleteUser(id);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("USER_DELETED");
            log.setDescription("Deleted user ID " + id);
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshUsers();
            view.setStatus("User deleted.");
        } catch (SQLException ex) {
            showError("Delete user", ex);
        }
    }

    private void resetSelectedUserPassword() {
        int row = view.getUserTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Select a user.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int) view.getUserTable().getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(view, "Reset password for user ID " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        JPasswordField newPasswordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("New Password:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(view, panel, "Create New Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String newPassword = new String(newPasswordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();
        if (newPassword.isEmpty() || !newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(view, "Passwords must match and cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User u = userDAO.getUserById(id);
            if (u == null) return;
            u.setPasswordHash(com.tokensystem.util.PasswordHasher.hash(newPassword));
            userDAO.updatePassword(id, u.getPasswordHash());
            JOptionPane.showMessageDialog(view, "Password updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshUsers();
            view.setStatus("Password reset for user: " + u.getUsername());
        } catch (Exception ex) {
            showError("Reset password", ex);
        }
    }

    private void showEditUserDialog(int userId) {
        try {
            User u = userDAO.getUserById(userId);
            if (u == null) {
                JOptionPane.showMessageDialog(view, "User not found.");
                return;
            }
            JTextField usernameField = new JTextField(u.getUsername(), 15);
            JTextField fullNameField = new JTextField(u.getFullName(), 15);
            JComboBox<String> roleCombo = new JComboBox<>(new String[]{"CounterStaff", "Supervisor", "Administrator"});
            roleCombo.setSelectedItem(u.getRole().getRoleName());
            JCheckBox activeCheck = new JCheckBox("Active", u.isActive());

            JComboBox<String> assignedCounterCombo = new JComboBox<>();
            assignedCounterCombo.addItem("None");
            try {
                for (Counter c : counterManager.getAllCounters()) assignedCounterCombo.addItem(c.getCounterId() + ": " + c.getCounterName());
            } catch (TokenSystemException ignore) {}
            if (u.getAssignedCounterId() != null) assignedCounterCombo.setSelectedItem(u.getAssignedCounterId() + ": " + (u.getAssignedCounterId()));

            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            panel.add(new JLabel("Username:")); panel.add(usernameField);
            panel.add(new JLabel("Full Name:")); panel.add(fullNameField);
            panel.add(new JLabel("Role:")); panel.add(roleCombo);
            panel.add(new JLabel("Assigned Counter:")); panel.add(assignedCounterCombo);
            panel.add(new JLabel("Status:")); panel.add(activeCheck);

            int result = JOptionPane.showConfirmDialog(view, panel, "Edit User",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            u.setUsername(usernameField.getText().trim());
            u.setFullName(fullNameField.getText().trim());
            String roleName = (String) roleCombo.getSelectedItem();
            int roleId = "Administrator".equals(roleName) ? 1 :
                    "Supervisor".equals(roleName) ? 2 : 3;
            u.setRole(new Role(roleId, roleName));
            u.setActive(activeCheck.isSelected());
            String assigned = (String) assignedCounterCombo.getSelectedItem();
            if (assigned != null && !assigned.equals("None") && assigned.contains(":")) {
                try { u.setAssignedCounterId(Integer.parseInt(assigned.split(":" )[0])); } catch (NumberFormatException ignored) {}
            } else {
                u.setAssignedCounterId(null);
            }
            userDAO.updateUser(u);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("USER_UPDATED");
            log.setDescription("Updated user ID " + userId);
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshUsers();
            view.setStatus("User updated.");
        } catch (Exception ex) {
            showError("Edit user", ex);
        }
    }

    // ----- Services -----
    private void refreshServices() {
        try {
            view.updateServiceTable(serviceDAO.getAllServices());
            refreshDashboardSummary();
        } catch (SQLException ex) {
            showError("Refresh services", ex);
        }
    }

    private void showAddServiceDialog() {
        String name = JOptionPane.showInputDialog(view, "Enter service name:");
        if (name == null || name.trim().isEmpty()) return;
        try {
            ServiceType s = new ServiceType();
            s.setServiceName(name.trim());
            s.setServiceCode(name.substring(0, Math.min(2, name.length())).toUpperCase());
            s.setActive(true);
            serviceDAO.createService(s);
            refreshServices();
            try {
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("SERVICE_ADDED");
                log.setDescription("Added service: " + name);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            } catch (Exception ignored) {
                // don't block the UI if audit logging fails
            }
            view.setStatus("Service added: " + name);
        } catch (Exception ex) {
            showError("Add service", ex);
        }
    }

    private void deleteSelectedService() {
        int row = view.getServiceTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Select a service to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int) view.getServiceTable().getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(view, "Delete service ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            serviceDAO.deleteService(id);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("SERVICE_DELETED");
            log.setDescription("Deleted service ID " + id);
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshServices();
            view.setStatus("Service deleted.");
        } catch (SQLException ex) {
            showError("Delete service", ex);
        }
    }

    private void toggleService(int serviceId) {
        try {
            ServiceType s = serviceDAO.getServiceById(serviceId);
            if (s == null) return;
            s.setActive(!s.isActive());
            serviceDAO.updateService(s);
            AuditLog log = new AuditLog();
            log.setUser(currentUser);
            log.setAction("SERVICE_TOGGLED");
            log.setDescription("Service " + s.getServiceName() + " set to " + (s.isActive() ? "Enabled" : "Disabled"));
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);
            refreshServices();
            view.setStatus("Service toggled: " + s.getServiceName() + " -> " + (s.isActive() ? "Enabled" : "Disabled"));
        } catch (Exception ex) {
            showError("Toggle service", ex);
        }
    }

    // ----- Audit -----
    private void refreshAudit() {
        try {
            view.updateAuditLog(auditDAO.getAllAuditLogs());
        } catch (SQLException ex) {
            showError("Refresh audit", ex);
        }
    }

    private void refreshDashboardSummary() {
        try {
            List<Counter> counters = counterManager.getAllCounters();
            List<User> users = userDAO.getAllUsers();
            List<ServiceType> services = serviceDAO.getAllServices();
            List<AuditLog> logs = auditDAO.getAllAuditLogs();
            int activeCounters = (int) counters.stream().filter(Counter::isActive).count();
            int activeUsers = (int) users.stream().filter(User::isActive).count();
            int activeServices = (int) services.stream().filter(ServiceType::isActive).count();
            view.updateDashboardSummary(counters.size(), activeCounters, users.size(), activeUsers,
                    services.size(), activeServices, logs.size(), logs);
        } catch (Exception ex) {
            showError("Refresh dashboard", ex);
        }
    }

    // ----- Backup & Restore -----
    private void performBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Backup File");
        chooser.setSelectedFile(new java.io.File("token_system_backup.sql"));
        int choice = chooser.showSaveDialog(view);
        if (choice != JFileChooser.APPROVE_OPTION) return;
        String filePath = chooser.getSelectedFile().getAbsolutePath();

        try {
            String dbUser = "root";
            String dbPassword = "";
            String dbName = "token_system";
            String command = String.format("mysqldump -u %s -p%s %s --add-drop-table --skip-extended-insert --no-tablespaces > \"%s\"",
                    dbUser, dbPassword, dbName, filePath);
            Process process = Runtime.getRuntime().exec(new String[]{"cmd", "/c", command});
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                JOptionPane.showMessageDialog(view, "Backup created successfully: " + filePath, "Success", JOptionPane.INFORMATION_MESSAGE);
                view.setBackupStatus("Last backup: " + new java.util.Date());
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("BACKUP_CREATED");
                log.setDescription("Manual backup: " + filePath);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            } else {
                JOptionPane.showMessageDialog(view, "Backup failed. Check mysqldump path and credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Backup", ex);
        }
    }

    private void performRestore() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Backup File to Restore");
        int choice = chooser.showOpenDialog(view);
        if (choice != JFileChooser.APPROVE_OPTION) return;
        String filePath = chooser.getSelectedFile().getAbsolutePath();

        int confirm = JOptionPane.showConfirmDialog(view,
                "WARNING: This will overwrite ALL current data. Continue?",
                "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            String dbUser = "root";
            String dbPassword = "";
            String dbName = "token_system";
            String command = String.format("mysql -u %s -p%s %s < \"%s\"", dbUser, dbPassword, dbName, filePath);
            Process process = Runtime.getRuntime().exec(new String[]{"cmd", "/c", command});
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                JOptionPane.showMessageDialog(view, "Restore successful! Refreshing data...", "Success", JOptionPane.INFORMATION_MESSAGE);
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("RESTORE_PERFORMED");
                log.setDescription("Restored from: " + filePath);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
                refreshAllData();
                view.setBackupStatus("Restored from: " + filePath);
            } else {
                JOptionPane.showMessageDialog(view, "Restore failed. Check mysql path and credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Restore", ex);
        }
    }

    // ----- System Controls -----
    private void suspendQueue() {
        String queue = (String) view.getQueueSelector().getSelectedItem();
        try {
            queueManager.suspendQueue(queue);
            try {
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("QUEUE_SUSPENDED");
                log.setDescription("Suspended queue: " + queue);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            } catch (SQLException ex) {
                showError("Audit log for suspendQueue", ex);
            }
            JOptionPane.showMessageDialog(view, "Queue " + queue + " suspended.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (TokenSystemException ex) {
            showError("Suspend queue", ex);
        }
    }

    private void resumeQueue() {
        String queue = (String) view.getQueueSelector().getSelectedItem();
        try {
            queueManager.resumeQueue(queue);
            try {
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("QUEUE_RESUMED");
                log.setDescription("Resumed queue: " + queue);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            } catch (SQLException ex) {
                showError("Audit log for resumeQueue", ex);
            }
            JOptionPane.showMessageDialog(view, "Queue " + queue + " resumed.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (TokenSystemException ex) {
            showError("Resume queue", ex);
        }
    }

    private void archiveData() {
        int confirm = JOptionPane.showConfirmDialog(view,
                "Archive all tokens older than 1 year?",
                "Confirm Archive", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            int archived = queueManager.archiveOldTokens();
            try {
                AuditLog log = new AuditLog();
                log.setUser(currentUser);
                log.setAction("ARCHIVE_PERFORMED");
                log.setDescription("Archived " + archived + " tokens older than 1 year.");
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            } catch (SQLException ex) {
                showError("Audit log for archiveData", ex);
            }
            JOptionPane.showMessageDialog(view, "Archived " + archived + " records.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (TokenSystemException ex) {
            showError("Archive", ex);
        }
    }

    private void showError(String operation, Exception ex) {
        JOptionPane.showMessageDialog(view,
                operation + " failed: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}