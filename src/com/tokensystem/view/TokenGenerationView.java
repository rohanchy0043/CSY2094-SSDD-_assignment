package com.tokensystem.view;

import com.tokensystem.model.ServiceType;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TokenGenerationView extends JPanel {
    private JComboBox<String> serviceCombo;
    private JComboBox<String> priorityCombo;
    private JTextField customerNameField;
    private JTextField contactField;
    private JTextArea notesArea;
    private JButton generateButton;
    private JButton cancelButton;

    public TokenGenerationView() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Generate Token"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        // Service
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel("Service:"), gbc);
        gbc.gridx = 1;
        serviceCombo = new JComboBox<>();
        add(serviceCombo, gbc);

        // Priority
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        priorityCombo = new JComboBox<>(new String[]{"Normal", "Priority", "Emergency"});
        add(priorityCombo, gbc);

        // Customer Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1;
        customerNameField = new JTextField(15);
        add(customerNameField, gbc);

        // Contact
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1;
        contactField = new JTextField(15);
        add(contactField, gbc);

        // Notes
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        notesArea = new JTextArea(3, 15);
        notesArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(notesArea);
        add(scroll, gbc);

        // Buttons
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        generateButton = new JButton("Generate");
        cancelButton = new JButton("Cancel");
        btnPanel.add(generateButton);
        btnPanel.add(cancelButton);
        add(btnPanel, gbc);
    }

    public void populateServices(List<ServiceType> services) {
        serviceCombo.removeAllItems();
        for (ServiceType s : services) {
            serviceCombo.addItem(s.getServiceName() + " (" + s.getServiceCode() + ")");
        }
        if (services.size() > 0) serviceCombo.setSelectedIndex(0);
    }

    public int getSelectedServiceId() {
        // In real implementation, you'd map the selected index to actual ID.
        // For now, return index+1 (assuming IDs start at 1)
        return serviceCombo.getSelectedIndex() + 1;
    }

    public String getSelectedPriority() {
        return (String) priorityCombo.getSelectedItem();
    }

    public String getCustomerName() { return customerNameField.getText().trim(); }
    public String getContact() { return contactField.getText().trim(); }
    public String getNotes() { return notesArea.getText().trim(); }

    public JButton getGenerateButton() { return generateButton; }
    public JButton getCancelButton() { return cancelButton; }
}