package com.cropinfo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Import the PriceTrendChart from the correct package
import com.cropinfo.ui.PriceTrendChart;

// Simple test class to demonstrate the PriceTrendChart functionality
public class TestChartApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Price Trend Chart Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            // Create a simple chart component
            PriceTrendChart chart = new PriceTrendChart("Wheat");
            
            // Generate sample data for 90 days
            List<PriceTrendChart.DataPoint> sampleData = generateSampleData();
            chart.setData(sampleData);
            
            frame.add(chart);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
    
    private static List<PriceTrendChart.DataPoint> generateSampleData() {
        List<PriceTrendChart.DataPoint> data = new ArrayList<>();
        Random random = new Random();
        
        // Generate 90 days of data
        double basePrice = 25.0;
        for (int i = 0; i < 90; i++) {
            // Create a date string (simplified for testing)
            String date = String.format("2025-%02d-%02d", 7 + (i / 30), 1 + (i % 30));
            
            // Generate a price with some variation
            double price = basePrice + (random.nextDouble() - 0.5) * 10;
            
            data.add(new PriceTrendChart.DataPoint(date, price, i));
        }
        
        return data;
    }
}