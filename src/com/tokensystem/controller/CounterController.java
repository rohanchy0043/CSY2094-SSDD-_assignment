package com.tokensystem.controller;

import com.tokensystem.model.Queue;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;
import com.tokensystem.service.CounterManager;
import com.tokensystem.service.DisplayBoardService;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.CounterDashboardView;
import java.util.List;
import javax.swing.*;

public class CounterController {
    private CounterDashboardView view;
    private User currentUser;
    private CounterManager counterManager;
    private DisplayBoardService displayService;
    private Timer queueRefreshTimer;
    private int skippedTokenId;

    public CounterController(CounterDashboardView view, User user) {
        this.view = view;
        this.currentUser = user;
        this.counterManager = new CounterManager();
        this.displayService = new DisplayBoardService();
        this.skippedTokenId = 0;
        initListeners();
        startQueueRefresh();
        view.setActionButtonsEnabled(true, false, false, false);
    }

    private void initListeners() {
        view.getCallNextButton().addActionListener(e -> callNext());
        view.getCompleteButton().addActionListener(e -> completeCurrent());
        view.getSkipButton().addActionListener(e -> skipCurrent());
        view.getRecallButton().addActionListener(e -> recallCurrent());
        view.getServiceCombo().addActionListener(e -> refreshWaitingQueue());
        view.getPriorityCombo().addActionListener(e -> refreshWaitingQueue());
    }

    private void callNext() {
        try {
            int counterId = view.getSelectedCounterId();
            int serviceId = view.getSelectedServiceId();
            if (counterId <= 0) {
                JOptionPane.showMessageDialog(view, "Please select a counter.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Token token = counterManager.callNext(counterId, serviceId);
            if (token != null) {
                view.showCurrentToken(token.getTokenNumber());
                view.setCurrentTokenId(token.getTokenId());
                view.setActionButtonsEnabled(false, true, true, true);
            } else {
                view.showCurrentToken("Ready");
                view.setCurrentTokenId(0);
                view.setActionButtonsEnabled(true, false, false, false);
            }
            refreshWaitingQueue();
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completeCurrent() {
        int tokenId = view.getCurrentTokenId();
        if (tokenId <= 0) {
            JOptionPane.showMessageDialog(view, "No token being served.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            counterManager.completeService(tokenId);
            view.clearCurrentToken();
            view.setActionButtonsEnabled(true, false, false, false);
            JOptionPane.showMessageDialog(view, "Service completed!", "Success", JOptionPane.INFORMATION_MESSAGE);
            callNext();
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void skipCurrent() {
        int tokenId = view.getCurrentTokenId();
        if (tokenId <= 0) {
            JOptionPane.showMessageDialog(view, "No token to skip.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            counterManager.skipToken(tokenId);
            view.clearCurrentToken();
            skippedTokenId = tokenId;
            view.setActionButtonsEnabled(false, false, false, true);
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recallCurrent() {
        int tokenId = view.getCurrentTokenId();
        if (tokenId <= 0 && skippedTokenId <= 0) {
            JOptionPane.showMessageDialog(view, "No token to recall.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            int recallId = tokenId > 0 ? tokenId : skippedTokenId;
            counterManager.recallToken(recallId);
            Token token = counterManager.getTokenById(recallId);
            if (token != null) {
                view.showCurrentToken(token.getTokenNumber());
                view.setCurrentTokenId(token.getTokenId());
                view.setActionButtonsEnabled(false, true, true, true);
                skippedTokenId = 0;
                JOptionPane.showMessageDialog(view, "Token " + token.getTokenNumber() + " recalled.", "Recall", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (TokenSystemException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startQueueRefresh() {
        queueRefreshTimer = new Timer(3000, e -> refreshWaitingQueue());
        queueRefreshTimer.start();
    }

    private void refreshWaitingQueue() {
        try {
            int serviceId = view.getSelectedServiceId();
            if (serviceId <= 0) {
                view.updateWaitingQueue(null);
                return;
            }
            List<Queue> queues = counterManager.getTokenQueueByService(serviceId);
            view.updateWaitingQueue(queues);
        } catch (TokenSystemException ex) {
            view.updateWaitingQueue(null);
        }
    }
}