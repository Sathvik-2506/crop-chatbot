import com.cropinfo.model.CropData;
import com.cropinfo.service.GroqApiService;

import java.util.Arrays;

public class ActualDataTest {
    public static void main(String[] args) {
        System.out.println("Testing Actual Data Fetch from Groq API");
        System.out.println("=====================================");
        
        // Create a sample crop data
        CropData crop = new CropData();
        crop.setName("Rice");
        crop.setBestTimeToSow("June to July");
        crop.setSoilRequired("Clay soil with good water retention");
        crop.setToolsNeeded(Arrays.asList("Tractor", "Seeder", "Harvester"));
        crop.setFertilizers(Arrays.asList("Nitrogen fertilizer", "Phosphorus fertilizer"));
        
        System.out.println("Crop: " + crop.getName());
        System.out.println("Best Time to Sow: " + crop.getBestTimeToSow());
        System.out.println("Soil Required: " + crop.getSoilRequired());
        System.out.println();
        
        // Create Groq API service
        GroqApiService service = new GroqApiService();
        
        System.out.println("Fetching historical price data from Groq API...");
        System.out.println("This may take a few seconds...");
        System.out.println();
        
        try {
            // Fetch historical price data
            String priceData = service.getHistoricalPriceData(crop);
            
            System.out.println("Raw API Response:");
            System.out.println("=================");
            System.out.println(priceData);
            System.out.println();
            
            if (priceData != null && !priceData.isEmpty() && !priceData.contains("error")) {
                System.out.println("SUCCESS: Received data from Groq API!");
                System.out.println("In the full application, this data would be parsed and displayed in a graph.");
            } else {
                System.out.println("ERROR: Failed to get data from Groq API");
                System.out.println("Response: " + priceData);
            }
        } catch (Exception e) {
            System.err.println("Exception occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}