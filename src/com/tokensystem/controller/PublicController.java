package com.tokensystem.controller;

import com.tokensystem.model.Token;
import com.tokensystem.service.DisplayBoardService;
import com.tokensystem.service.QueueManager;
import com.tokensystem.service.TokenGenerator;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.LoginView;
import com.tokensystem.view.PublicDashboardView;
import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public class PublicController {
    private final PublicDashboardView view;
    private final TokenGenerator tokenGenerator;
    private final QueueManager queueManager;
    private final DisplayBoardService displayService;
    private Timer refreshTimer;

    public PublicController(PublicDashboardView view) {
        this.view = view;
        tokenGenerator = new TokenGenerator();
        queueManager = new QueueManager();
        displayService = new DisplayBoardService();

        initListeners();
        refreshDisplay();
        startAutoRefresh();
    }

    private void initListeners() {
        view.getGenerateButton().addActionListener(e -> generateToken());
        view.getViewQueueButton().addActionListener(e -> view.showQueueDialog());
        view.getStaffLoginButton().addActionListener(e -> openStaffLogin());
    }

    private void openStaffLogin() {
        LoginView loginView = new LoginView();
        AuthController authController = new AuthController(loginView);
        authController.toString();
        loginView.setVisible(true);
    }

    private void generateToken() {
        try {
            int serviceId = view.getSelectedServiceId();
            if (serviceId <= 0) {
                throw new TokenSystemException("Please select a valid service.");
            }
            Token.Priority priority = view.getSelectedPriority();
            String notes = view.getNotesArea().getText().trim();

            Token token = tokenGenerator.generateToken(serviceId, "Anonymous", "", notes, priority);
            queueManager.enqueueToken(token);

            view.showGeneratedToken(token.getTokenNumber());
            refreshDisplay();
        } catch (TokenSystemException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void refreshDisplay() {
        try {
            for (int i = 1; i <= 6; i++) {
                Token current = displayService.getCurrentTokenForCounter(i);
                if (current != null) {
                    view.updateCounterDisplay(i - 1, current.getTokenNumber(), Color.BLUE);
                } else {
                    view.updateCounterDisplay(i - 1, "Ready", new Color(0, 150, 0));
                }
            }

            //  Get next tokens for ALL services (limit 3 per service)
            Map<Integer, List<Token>> nextMap = displayService.getNextTokensForAllServices(3);
            view.updateNextTokens(nextMap);

        } catch (TokenSystemException e) {
            System.err.println("Display refresh failed: " + e.getMessage());
        }
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(2000, e -> refreshDisplay());
        refreshTimer.start();
    }

}