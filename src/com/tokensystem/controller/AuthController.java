package com.tokensystem.controller;

import com.tokensystem.model.User;
import com.tokensystem.service.AuthenticationService;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.LoginView;
import com.tokensystem.view.MainDashboardView;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class AuthController {
    private LoginView loginView;
    private AuthenticationService authService;
    private Window parentWindow; // can be JFrame or JDialog

    // Constructor for stand-alone JFrame (original)
    public AuthController(LoginView loginView) {
        this(loginView, null);
    }

    // Constructor with parent window (for dialog mode)
    public AuthController(LoginView loginView, Window parentWindow) {
        this.loginView = loginView;
        this.parentWindow = parentWindow;
        this.authService = new AuthenticationService();
        initListeners();
    }

    private void initListeners() {
        loginView.getLoginButton().addActionListener(e -> performLogin());
        loginView.getCancelButton().addActionListener(e -> {
            if (parentWindow != null) {
                parentWindow.dispose(); // close dialog
            } else {
                System.exit(0); // original behavior
            }
        });
        loginView.getPasswordField().addActionListener(e -> performLogin());
        loginView.getUsernameField().addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String username = loginView.getUsernameField().getText().trim();
        char[] passwordChars = loginView.getPasswordField().getPassword();
        String password = new String(passwordChars).trim();

        // DEBUG
        System.out.println("=== LOGIN INPUT ===");
        System.out.println("Username: '" + username + "'");
        System.out.println("Password string: '" + password + "'");
        System.out.println("Password length: " + password.length());
        System.out.println("Password chars (unicode): " + Arrays.toString(password.toCharArray()));
        StringBuilder hex = new StringBuilder();
        for (char c : password.toCharArray()) {
            hex.append(String.format("%04x ", (int) c));
        }
        System.out.println("Hex codes: " + hex.toString());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginView,
                    "Please enter both username and password.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.login(username, password);
            // Success – close the login dialog/window
            if (parentWindow != null) {
                parentWindow.dispose();
            } else {
                loginView.dispose();
            }
            // Open the main staff dashboard
            MainDashboardView dashboard = new MainDashboardView(user);
            new MainDashboardController(dashboard, user);
            dashboard.setVisible(true);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(loginView,
                    ex.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            loginView.getPasswordField().setText("");
        }
    }
}