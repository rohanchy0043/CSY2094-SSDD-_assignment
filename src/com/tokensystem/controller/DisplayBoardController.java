package com.tokensystem.controller;

import com.tokensystem.model.Token;
import com.tokensystem.service.DisplayBoardService;
import com.tokensystem.util.TokenSystemException;
import com.tokensystem.view.DisplayBoardView;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DisplayBoardController {
    private DisplayBoardView view;
    private DisplayBoardService service;
    private Timer timer;

    public DisplayBoardController(DisplayBoardView view) {
        this.view = view;
        service = new DisplayBoardService();
        timer = new Timer(1500, e -> refresh());
        timer.start();
        refresh();
    }

    private void refresh() {
        try {
            // Update counters (1..6)
            for (int i = 1; i <= 6; i++) {
                Token current = service.getCurrentTokenForCounter(i);
                view.updateCounterDisplay(i - 1, current != null ? current.getTokenNumber() : "Ready");
            }

            // Get next tokens for all services (Map<Integer, List<Token>>)
            Map<Integer, List<Token>> nextMap = service.getNextTokensForAllServices(3);
            // Flatten the map into a single list for display
            List<Token> flatList = new ArrayList<>();
            for (List<Token> tokens : nextMap.values()) {
                flatList.addAll(tokens);
            }
            view.updateNextTokens(flatList);
        } catch (TokenSystemException e) {
            e.printStackTrace();
        }
    }
}