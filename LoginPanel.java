package com.cropinfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

public class LoginPanel extends BasePanel {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    
    public LoginPanel(MainWindow mainWindow) {
        super(mainWindow);
    }
    
    @Override
    protected void initializeComponents() {
        emailField = createStyledTextField();
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(200, 30));
        
        loginButton = createStyledButton("Login");
        registerButton = createStyledButton("Register");
    }
    
    @Override
    protected void setupLayout() {
        // Create main panel with GridBagLayout for better control
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("CropInfo Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(titleLabel, gbc);
        
        // Email label and field
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(new JLabel("Email:"), gbc);
        
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 1; gbc.gridy = 1;
        contentPanel.add(emailField, gbc);
        
        // Password label and field
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0; gbc.gridy = 2;
        contentPanel.add(new JLabel("Password:"), gbc);
        
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 1; gbc.gridy = 2;
        contentPanel.add(passwordField, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        contentPanel.add(buttonPanel, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    @Override
    protected void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainWindow.showRegisterPanel();
            }
        });
        
        // Allow Enter key to trigger login
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }
    
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            showWarningMessage("Please enter both email and password.");
            return;
        }
        
        // Authenticate user
        DataStore dataStore = DataStore.getInstance();
        Optional<User> user = dataStore.findUserByEmailAndPassword(email, password);
        
        if (user.isPresent()) {
            mainWindow.setCurrentUser(user.get());
            showSuccessMessage("Login successful! Welcome to CropInfo.");
            mainWindow.showDashboardPanel();
        } else {
            showErrorMessage("Invalid email or password.");
        }
    }
}