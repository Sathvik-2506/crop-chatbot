import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimpleChartTest {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Crop Price Trend - Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            
            // Create a panel to hold our chart
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Create title
            JLabel titleLabel = new JLabel("Wheat Price Trend (Last 90 Days)", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            panel.add(titleLabel, BorderLayout.NORTH);
            
            // Create a simple chart component
            SimpleChart chart = new SimpleChart();
            
            // Generate sample data for 90 days
            List<SimpleChart.DataPoint> sampleData = generateSampleData();
            chart.setData(sampleData);
            
            panel.add(chart, BorderLayout.CENTER);
            
            // Add instructions
            JLabel instructions = new JLabel(
                "<html><center>" +
                "<b>Crop Price Analysis Feature Preview</b><br><br>" +
                "This preview shows the 90-day price trend chart functionality.<br>" +
                "In the full application, this chart displays real data from the Groq API.<br><br>" +
                "<b>Features:</b><br>" +
                "• 90 days of historical price data<br>" +
                "• Price trends visualization<br>" +
                "• Date labels on X-axis<br>" +
                "• Price values on Y-axis in ₹/kg<br>" +
                "</center></html>", 
                JLabel.CENTER);
            instructions.setFont(new Font("Arial", Font.PLAIN, 12));
            instructions.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
            panel.add(instructions, BorderLayout.SOUTH);
            
            frame.add(panel);
            frame.setVisible(true);
        });
    }
    
    private static List<SimpleChart.DataPoint> generateSampleData() {
        List<SimpleChart.DataPoint> data = new ArrayList<>();
        Random random = new Random();
        
        // Generate 90 days of data with some realistic fluctuations
        double basePrice = 25.0;
        for (int i = 0; i < 90; i++) {
            // Create a date string (simplified for testing)
            String date = String.format("2025-%02d-%02d", 7 + (i / 30), 1 + (i % 30));
            
            // Generate a price with some variation to simulate market fluctuations
            double price = basePrice + (random.nextDouble() - 0.5) * 15 + 
                          5 * Math.sin(i * 0.1); // Add a sine wave for trend simulation
            
            data.add(new SimpleChart.DataPoint(date, price, i));
        }
        
        return data;
    }
    
    // Simplified version of our PriceTrendChart for demo purposes
    static class SimpleChart extends JPanel {
        private List<DataPoint> dataPoints;
        private double minY;
        private double maxY;
        private int minX;
        private int maxX;

        static class DataPoint {
            public final String date;
            public final double price;
            public final int index;

            public DataPoint(String date, double price, int index) {
                this.date = date;
                this.price = price;
                this.index = index;
            }
        }

        public SimpleChart() {
            this.dataPoints = new ArrayList<>();
            this.minY = 0;
            this.maxY = 100;
            this.minX = 0;
            this.maxX = 90;
        }

        public void setData(List<DataPoint> dataPoints) {
            this.dataPoints = dataPoints;
            if (!dataPoints.isEmpty()) {
                // Calculate min and max values for scaling
                minY = dataPoints.stream().mapToDouble(dp -> dp.price).min().orElse(0);
                maxY = dataPoints.stream().mapToDouble(dp -> dp.price).max().orElse(100);
                
                // Add some padding to the Y axis
                double range = maxY - minY;
                minY = Math.max(0, minY - range * 0.1);
                maxY = maxY + range * 0.1;
                
                minX = 0;
                maxX = dataPoints.size() - 1;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            
            // Enable antialiasing for smoother lines
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            
            // Add margins
            int marginLeft = 60;
            int marginRight = 20;
            int marginTop = 20;
            int marginBottom = 40;
            
            int chartWidth = width - marginLeft - marginRight;
            int chartHeight = height - marginTop - marginBottom;
            
            // Draw chart background
            g2d.setColor(new Color(245, 245, 245));
            g2d.fillRect(marginLeft, marginTop, chartWidth, chartHeight);
            
            // Draw grid lines
            g2d.setColor(new Color(200, 200, 200));
            // Horizontal grid lines
            int gridLines = 5;
            for (int i = 0; i <= gridLines; i++) {
                int y = marginTop + (int) (chartHeight * i / (double) gridLines);
                g2d.drawLine(marginLeft, y, marginLeft + chartWidth, y);
                
                // Draw Y axis labels
                double priceValue = maxY - (maxY - minY) * i / (double) gridLines;
                String label = String.format("₹%.2f", priceValue);
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                g2d.setColor(Color.BLACK);
                g2d.drawString(label, marginLeft - labelWidth - 5, y + fm.getAscent() / 2);
                g2d.setColor(new Color(200, 200, 200));
            }
            
            // Draw chart title
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            String title = "Wheat Price Trend (Last 90 Days)";
            FontMetrics fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.drawString(title, marginLeft + (chartWidth - titleWidth) / 2, marginTop - 5);
            
            // Draw X and Y axes
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(marginLeft, marginTop + chartHeight, marginLeft + chartWidth, marginTop + chartHeight); // X-axis
            g2d.drawLine(marginLeft, marginTop, marginLeft, marginTop + chartHeight); // Y-axis
            
            // Draw data points and lines
            if (dataPoints.size() > 0) {
                g2d.setColor(new Color(30, 144, 255)); // Blue color for the line
                g2d.setStroke(new BasicStroke(3));
                
                // Draw line connecting data points
                for (int i = 0; i < dataPoints.size() - 1; i++) {
                    DataPoint current = dataPoints.get(i);
                    DataPoint next = dataPoints.get(i + 1);
                    
                    int x1 = marginLeft + (int) ((current.index - minX) * chartWidth / (double) (maxX - minX));
                    int y1 = marginTop + chartHeight - (int) ((current.price - minY) * chartHeight / (double) (maxY - minY));
                    int x2 = marginLeft + (int) ((next.index - minX) * chartWidth / (double) (maxX - minX));
                    int y2 = marginTop + chartHeight - (int) ((next.price - minY) * chartHeight / (double) (maxY - minY));
                    
                    g2d.drawLine(x1, y1, x2, y2);
                }
                
                // Draw data points
                g2d.setColor(new Color(220, 20, 60)); // Crimson color for points
                g2d.setStroke(new BasicStroke(1));
                for (DataPoint point : dataPoints) {
                    int x = marginLeft + (int) ((point.index - minX) * chartWidth / (double) (maxX - minX));
                    int y = marginTop + chartHeight - (int) ((point.price - minY) * chartHeight / (double) (maxY - minY));
                    
                    // Draw a circle for each data point
                    java.awt.geom.Ellipse2D.Double circle = new java.awt.geom.Ellipse2D.Double(x - 4, y - 4, 8, 8);
                    g2d.fill(circle);
                }
                
                // Draw X axis labels (dates)
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                if (dataPoints.size() > 0) {
                    // Show first date
                    DataPoint first = dataPoints.get(0);
                    String firstDate = formatDate(first.date);
                    int firstX = marginLeft;
                    fm = g2d.getFontMetrics();
                    int firstLabelWidth = fm.stringWidth(firstDate);
                    g2d.drawString(firstDate, firstX - firstLabelWidth / 2, marginTop + chartHeight + 20);
                    
                    // Show last date
                    DataPoint last = dataPoints.get(dataPoints.size() - 1);
                    String lastDate = formatDate(last.date);
                    int lastX = marginLeft + chartWidth;
                    fm = g2d.getFontMetrics();
                    int lastLabelWidth = fm.stringWidth(lastDate);
                    g2d.drawString(lastDate, lastX - lastLabelWidth / 2, marginTop + chartHeight + 20);
                    
                    // Show middle dates if there are enough points
                    if (dataPoints.size() > 30) {
                        DataPoint quarter1 = dataPoints.get(dataPoints.size() / 4);
                        String quarter1Date = formatDate(quarter1.date);
                        int quarter1X = marginLeft + chartWidth / 4;
                        fm = g2d.getFontMetrics();
                        int quarter1LabelWidth = fm.stringWidth(quarter1Date);
                        g2d.drawString(quarter1Date, quarter1X - quarter1LabelWidth / 2, marginTop + chartHeight + 20);
                        
                        DataPoint middle = dataPoints.get(dataPoints.size() / 2);
                        String middleDate = formatDate(middle.date);
                        int middleX = marginLeft + chartWidth / 2;
                        fm = g2d.getFontMetrics();
                        int middleLabelWidth = fm.stringWidth(middleDate);
                        g2d.drawString(middleDate, middleX - middleLabelWidth / 2, marginTop + chartHeight + 20);
                        
                        DataPoint quarter3 = dataPoints.get(3 * dataPoints.size() / 4);
                        String quarter3Date = formatDate(quarter3.date);
                        int quarter3X = marginLeft + 3 * chartWidth / 4;
                        fm = g2d.getFontMetrics();
                        int quarter3LabelWidth = fm.stringWidth(quarter3Date);
                        g2d.drawString(quarter3Date, quarter3X - quarter3LabelWidth / 2, marginTop + chartHeight + 20);
                    }
                }
                
                // Draw Y axis label
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                String yAxisLabel = "Price (₹/kg)";
                fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(yAxisLabel);
                g2d.drawString(yAxisLabel, 10, marginTop + chartHeight / 2);
            }
            
            g2d.dispose();
        }
        
        /**
         * Format date for display (extract just the day/month)
         */
        private String formatDate(String dateStr) {
            // Assuming date format is YYYY-MM-DD
            if (dateStr != null && dateStr.length() >= 10) {
                // Extract MM-DD
                return dateStr.substring(5, 10);
            }
            return dateStr;
        }
        
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(800, 400);
        }
    }
}