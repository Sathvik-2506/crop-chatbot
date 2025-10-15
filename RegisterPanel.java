package com.cropinfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

public class RegisterPanel extends BasePanel {
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton registerButton;
    private JButton loginButton;
    
    public RegisterPanel(MainWindow mainWindow) {
        super(mainWindow);
    }
    
    @Override
    protected void initializeComponents() {
        nameField = createStyledTextField();
        emailField = createStyledTextField();
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(200, 30));
        
        registerButton = createStyledButton("Register");
        loginButton = createStyledButton("Login");
    }
    
    @Override
    protected void setupLayout() {
        // Create main panel with GridBagLayout for better control
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(titleLabel, gbc);
        
        // Name label and field
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(new JLabel("Name:"), gbc);
        
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 1; gbc.gridy = 1;
        contentPanel.add(nameField, gbc);
        
        // Email label and field
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0; gbc.gridy = 2;
        contentPanel.add(new JLabel("Email:"), gbc);
        
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 1; gbc.gridy = 2;
        contentPanel.add(emailField, gbc);
        
        // Password label and field
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0; gbc.gridy = 3;
        contentPanel.add(new JLabel("Password:"), gbc);
        
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 1; gbc.gridy = 3;
        contentPanel.add(passwordField, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(registerButton);
        buttonPanel.add(loginButton);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        contentPanel.add(buttonPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    @Override
    protected void setupEventHandlers() {
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
        
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainWindow.showLoginPanel();
            }
        });
        
        // Allow Enter key to trigger registration
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
    }
    
    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showWarningMessage("Please fill in all fields.");
            return;
        }
        
        if (password.length() < 6) {
            showWarningMessage("Password must be at least 6 characters long.");
            return;
        }
        
        // Check if user already exists
        DataStore dataStore = DataStore.getInstance();
        Optional<User> existingUser = dataStore.findUserByEmail(email);
        
        if (existingUser.isPresent()) {
            showErrorMessage("Email already exists. Please use a different email.");
            return;
        }
        
        // Create new user
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(password);
        
        User savedUser = dataStore.saveUser(newUser);
        mainWindow.setCurrentUser(savedUser);
        
        showSuccessMessage("Registration successful! Welcome to CropInfo.");
        mainWindow.showDashboardPanel();
    }
}