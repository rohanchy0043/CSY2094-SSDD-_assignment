package com.tokensystem.main;

import com.tokensystem.controller.PublicController;
import com.tokensystem.view.PublicDashboardView;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { /* ignore */ }

        SwingUtilities.invokeLater(() -> {
            PublicDashboardView publicView = new PublicDashboardView();
            new PublicController(publicView);
            publicView.setVisible(true);
        });
    }
}