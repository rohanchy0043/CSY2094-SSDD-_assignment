package com.tokensystem.view;

import com.tokensystem.controller.DisplayBoardController;
import com.tokensystem.model.Token;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public class DisplayBoardView extends JFrame {
    private JPanel mainPanel;
    private JLabel[] counterLabels; // 6 labels
    private JLabel nextTokensLabel;

    public DisplayBoardView() {
        setTitle("Digital Token System - Display Board");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(Color.BLACK);

        JLabel title = new JLabel("LIVE QUEUE STATUS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        mainPanel = new JPanel(new GridLayout(0, 3, 25, 25));
        mainPanel.setBackground(Color.BLACK);
        counterLabels = new JLabel[6];
        for (int i = 0; i < 6; i++) {
            JPanel card = new JPanel(new BorderLayout(0, 10));
            card.setBackground(new Color(40, 40, 40));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.WHITE, 2),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));

            JLabel counterName = new JLabel("Counter " + (i + 1), SwingConstants.CENTER);
            counterName.setFont(new Font("Segoe UI", Font.BOLD, 22));
            counterName.setForeground(Color.WHITE);
            card.add(counterName, BorderLayout.NORTH);

            JLabel tokenLabel = new JLabel("Ready", SwingConstants.CENTER);
            tokenLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
            tokenLabel.setForeground(new Color(80, 220, 100));
            counterLabels[i] = tokenLabel;
            card.add(tokenLabel, BorderLayout.CENTER);

            mainPanel.add(card);
        }
        add(mainPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        bottomPanel.setBackground(Color.BLACK);
        JLabel nextLabel = new JLabel("Next tokens: ");
        nextLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nextLabel.setForeground(Color.WHITE);
        bottomPanel.add(nextLabel);
        nextTokensLabel = new JLabel("---");
        nextTokensLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        nextTokensLabel.setForeground(Color.CYAN);
        bottomPanel.add(nextTokensLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // Start the controller (this will start the timer)
        new DisplayBoardController(this);

        setVisible(true);
    }

    public void updateCounterDisplay(int index, String tokenNumber) {
        if (index >= 0 && index < counterLabels.length) {
            counterLabels[index].setText(tokenNumber);
            if ("Ready".equals(tokenNumber)) {
                counterLabels[index].setForeground(Color.GREEN);
            } else {
                counterLabels[index].setForeground(Color.YELLOW);
            }
        }
    }

    public void updateNextTokens(List<Token> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            nextTokensLabel.setText("No waiting tokens");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Token t : tokens) {
            sb.append(t.getTokenNumber()).append("  ");
        }
        nextTokensLabel.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DisplayBoardView());
    }
}