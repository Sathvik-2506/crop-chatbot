package com.cropinfo;

import javax.swing.*;
import java.awt.*;

public abstract class BasePanel extends JPanel {
    protected MainWindow mainWindow;
    
    public BasePanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout());
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    protected abstract void initializeComponents();
    protected abstract void setupLayout();
    protected abstract void setupEventHandlers();
    
    protected JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(120, 30));
        return button;
    }
    
    protected JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setPreferredSize(new Dimension(200, 30));
        return textField;
    }
    
    protected void showMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
    
    protected void showSuccessMessage(String message) {
        showMessage("Success", message, JOptionPane.INFORMATION_MESSAGE);
    }
    
    protected void showErrorMessage(String message) {
        showMessage("Error", message, JOptionPane.ERROR_MESSAGE);
    }
    
    protected void showWarningMessage(String message) {
        showMessage("Warning", message, JOptionPane.WARNING_MESSAGE);
    }
}