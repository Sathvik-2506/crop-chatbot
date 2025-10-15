package com.cropinfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GroqApiService {
    private static final String GROQ_API_KEY = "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";
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    public String getAISuggestion(CropData crop) {
        try {
            // Handle null values
            String bestTimeToSow = crop.getBestTimeToSow() != null ? crop.getBestTimeToSow() : "Not specified";
            String soilRequired = crop.getSoilRequired() != null ? crop.getSoilRequired() : "Not specified";
            String toolsNeeded = crop.getToolsNeeded() != null ? String.join(", ", crop.getToolsNeeded()) : "Not specified";
            String fertilizers = crop.getFertilizers() != null ? String.join(", ", crop.getFertilizers()) : "Not specified";
            double marketPrice = crop.getMarketPrice() != null ? crop.getMarketPrice() : 0.0;
            
            String prompt = String.format(
                "Based on this crop information for %s:\n" +
                "- Best time to sow: %s\n" +
                "- Soil required: %s\n" +
                "- Tools needed: %s\n" +
                "- Fertilizers: %s\n" +
                "- Market price: ₹%.2f/quintal\n\n" +
                "Please provide specific recommendations for:\n" +
                "1. Optimal farming practices\n" +
                "2. Yield improvement tips\n" +
                "3. Cost optimization strategies\n" +
                "4. Current market insights\n\n" +
                "Keep the response concise and practical.",
                crop.getName(),
                bestTimeToSow,
                soilRequired,
                toolsNeeded,
                fertilizers,
                marketPrice
            );

            String jsonInputString = String.format(
                "{" +
                "\"model\": \"llama-3.3-70b-versatile\"," +
                "\"messages\": [" +
                "  {\"role\": \"system\", \"content\": \"You are an agricultural expert AI assistant. Provide helpful, practical suggestions for farmers based on crop data.\"}," +
                "  {\"role\": \"user\", \"content\": \"%s\"}" +
                "]," +
                "\"temperature\": 0.7," +
                "\"max_tokens\": 800" +
                "}",
                prompt.replace("\"", "\\\"")
            );

            URL url = new URL(GROQ_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    
                    // Parse the JSON response to extract the content
                    String jsonResponse = response.toString();
                    int contentStart = jsonResponse.indexOf("\"content\":\"") + 11;
                    int contentEnd = jsonResponse.indexOf("\"", contentStart);
                    
                    if (contentStart > 10 && contentEnd > contentStart) {
                        String content = jsonResponse.substring(contentStart, contentEnd);
                        // Unescape the JSON string
                        return content.replace("\\n", "\n").replace("\\\"", "\"");
                    }
                }
            } else {
                return "AI suggestion temporarily unavailable. Please try again later.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "AI suggestion temporarily unavailable. Please try again later.";
        }
        
        return "Unable to generate suggestion at this time.";
    }
}