package com.cropinfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class DashboardPanel extends BasePanel {
    private JTextField searchField;
    private JButton searchButton;
    private JButton logoutButton;
    private JPanel cropListPanel;
    private JPanel cropDetailsPanel;
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    
    // Data store
    private DataStore dataStore;
    private GroqApiService groqApiService;
    
    // Initialize data store in constructor
    {
        this.dataStore = DataStore.getInstance();
    }
    
    public DashboardPanel(MainWindow mainWindow) {
        super(mainWindow);
        this.groqApiService = new GroqApiService();
        // dataStore is initialized in instance initializer block
    }
    
    @Override
    protected void initializeComponents() {
        searchField = createStyledTextField();
        searchButton = createStyledButton("Search");
        logoutButton = createStyledButton("Logout");
        
        // Create main content panel with CardLayout
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        
        // Create crop list panel
        cropListPanel = new JPanel();
        cropListPanel.setLayout(new BoxLayout(cropListPanel, BoxLayout.Y_AXIS));
        
        // Create crop details panel
        cropDetailsPanel = new JPanel();
        cropDetailsPanel.setLayout(new BorderLayout());
        
        // Add panels to card layout
        mainContentPanel.add(cropListPanel, "CROP_LIST");
        mainContentPanel.add(cropDetailsPanel, "CROP_DETAILS");
    }
    
    @Override
    protected void setupLayout() {
        // Create header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("CropInfo Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Create search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search Crop:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(logoutButton);
        
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Add main content panel
        add(mainContentPanel, BorderLayout.CENTER);
        
        // Show crop list after components are fully initialized
        SwingUtilities.invokeLater(() -> showCropList());
    }
    
    @Override
    protected void setupEventHandlers() {
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearch();
            }
        });
        
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });
        
        // Allow Enter key to trigger search
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearch();
            }
        });
    }
    
    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            showWarningMessage("Please enter a crop name to search.");
            return;
        }
        
        // Find crop by name (case insensitive)
        CropData foundCrop = dataStore.findCropByName(query).orElse(null);
        
        if (foundCrop != null) {
            showCropDetails(foundCrop);
        } else {
            showErrorMessage("Crop not found. Try searching for Rice, Wheat, or Corn.");
        }
    }
    
    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            mainWindow.setCurrentUser(null);
            mainWindow.showLoginPanel();
        }
    }
    
    private void showCropList() {
        // Make sure cropListPanel is not null
        if (cropListPanel == null) {
            return;
        }
        // Clear the crop list panel
        cropListPanel.removeAll();
        
        // Add title
        JLabel titleLabel = new JLabel("Available Crops");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cropListPanel.add(titleLabel);
        cropListPanel.add(Box.createVerticalStrut(20));
        
        // Add crop buttons
        List<CropData> crops = dataStore.getAllCrops();
        if (crops != null) {
            for (CropData crop : crops) {
                if (crop == null) continue;
                JButton cropButton = new JButton(crop.getName());
                cropButton.setAlignmentX(Component.LEFT_ALIGNMENT);
                cropButton.setMaximumSize(new Dimension(300, 40));
                cropButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        showCropDetails(crop);
                    }
                });
                cropListPanel.add(cropButton);
                cropListPanel.add(Box.createVerticalStrut(10));
            }
        }
        
        cropListPanel.revalidate();
        cropListPanel.repaint();
        
        cardLayout.show(mainContentPanel, "CROP_LIST");
    }
    
    private void showCropDetails(CropData crop) {
        // Make sure cropDetailsPanel is not null
        if (cropDetailsPanel == null || crop == null) {
            return;
        }
        // Clear the crop details panel
        cropDetailsPanel.removeAll();
        
        // Create a scroll pane for the details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Crop name and market price
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel nameLabel = new JLabel(crop.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerPanel.add(nameLabel, BorderLayout.WEST);
        
        if (crop.getMarketPrice() != null) {
            JLabel priceLabel = new JLabel("Market Price: ₹" + String.format("%.2f", crop.getMarketPrice()) + "/quintal");
            priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
            priceLabel.setForeground(Color.BLUE);
            headerPanel.add(priceLabel, BorderLayout.EAST);
        }
        
        detailsPanel.add(headerPanel);
        detailsPanel.add(Box.createVerticalStrut(20));
        
        // Best time to sow
        addDetailSection(detailsPanel, "Best Time to Sow", crop.getBestTimeToSow());
        
        // Soil required
        addDetailSection(detailsPanel, "Soil Required", crop.getSoilRequired());
        
        // Tools needed
        if (crop.getToolsNeeded() != null) {
            addDetailSection(detailsPanel, "Tools Needed", String.join(", ", crop.getToolsNeeded()));
        }
        
        // Fertilizers
        if (crop.getFertilizers() != null) {
            addDetailSection(detailsPanel, "Fertilizers", String.join(", ", crop.getFertilizers()));
        }
        
        // Pesticides
        if (crop.getPesticides() != null) {
            addDetailSection(detailsPanel, "Pesticides", String.join(", ", crop.getPesticides()));
        }
        
        // Crop types
        if (crop.getCropTypes() != null) {
            addDetailSection(detailsPanel, "Crop Types", String.join(", ", crop.getCropTypes()));
        }
        
        // AI Suggestions
        if (crop.getAiSuggestion() != null && !crop.getAiSuggestion().isEmpty()) {
            addDetailSection(detailsPanel, "AI-Powered Suggestions", crop.getAiSuggestion());
        } else {
            // Get AI suggestion from Groq API
            String aiSuggestion = groqApiService.getAISuggestion(crop);
            addDetailSection(detailsPanel, "AI-Powered Suggestions", aiSuggestion);
        }
        
        // Back button
        JButton backButton = new JButton("Back to Crop List");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCropList();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(backButton);
        detailsPanel.add(buttonPanel);
        
        JScrollPane scrollPane = new JScrollPane(detailsPanel);
        cropDetailsPanel.add(scrollPane, BorderLayout.CENTER);
        
        cropDetailsPanel.revalidate();
        cropDetailsPanel.repaint();
        
        cardLayout.show(mainContentPanel, "CROP_DETAILS");
    }
    
    private void addDetailSection(JPanel panel, String title, String content) {
        if (panel == null || title == null || content == null || content.isEmpty()) {
            return;
        }
        
        JPanel sectionPanel = new JPanel();
        sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
        sectionPanel.setBorder(BorderFactory.createTitledBorder(title));
        sectionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea contentArea = new JTextArea(content);
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(sectionPanel.getBackground());
        contentArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Set preferred size based on content
        int lines = content.split("\n").length;
        contentArea.setPreferredSize(new Dimension(600, Math.max(60, lines * 20)));
        
        sectionPanel.add(contentArea);
        panel.add(sectionPanel);
        panel.add(Box.createVerticalStrut(15));
    }
}