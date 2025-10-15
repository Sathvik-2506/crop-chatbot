package com.cropinfo;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;
    
    public MainWindow() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setTitle("CropInfo - Agricultural Information System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // Center the window
        setResizable(true);
    }
    
    private void setupLayout() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Add different views as cards
        mainPanel.add(new LoginPanel(this), "LOGIN");
        mainPanel.add(new RegisterPanel(this), "REGISTER");
        mainPanel.add(new DashboardPanel(this), "DASHBOARD");
        
        add(mainPanel);
        
        // Show login panel by default
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    private void setupEventHandlers() {
        // Event handlers will be set up in individual panels
    }
    
    public void showLoginPanel() {
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    public void showRegisterPanel() {
        cardLayout.show(mainPanel, "REGISTER");
    }
    
    public void showDashboardPanel() {
        cardLayout.show(mainPanel, "DASHBOARD");
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    public User getCurrentUser() {
        return this.currentUser;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainWindow().setVisible(true);
        });
    }
}