tripackage com.cropinfo;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

public class DataStore {
    private static DataStore instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> usersCollection;
    private MongoCollection<Document> cropsCollection;
    private boolean mongoDBAvailable = true;
    private List<CropData> sampleCrops;

    private DataStore() {
        try {
            // Try to connect to MongoDB
            String defaultUri = "mongodb://127.0.0.1:27017/Crops";
            String uriFromEnv = System.getenv("MONGODB_URI");
            String mongoUri = (uriFromEnv != null && !uriFromEnv.isEmpty()) ? uriFromEnv : defaultUri;
            mongoClient = MongoClients.create(mongoUri);

            // If db name not explicitly present in URI, fallback to 'Crops'
            String dbName = "Crops";
            try {
                String afterSlash = mongoUri.substring(mongoUri.lastIndexOf('/') + 1);
                if (afterSlash != null && !afterSlash.isEmpty() && !afterSlash.contains("?")) {
                    dbName = afterSlash;
                }
            } catch (Exception ignored) { }

            database = mongoClient.getDatabase(dbName);
            usersCollection = database.getCollection("users");
            cropsCollection = database.getCollection("crops");
            
            // Initialize sample data if collections are empty
            if (usersCollection.countDocuments() == 0) {
                initializeSampleUsers();
            }
            if (cropsCollection.countDocuments() == 0) {
                initializeSampleCrops();
            }
        } catch (Exception e) {
            System.err.println("Failed to connect to MongoDB: " + e.getMessage());
            System.err.println("Using sample data instead.");
            mongoDBAvailable = false;
            initializeSampleCropsInMemory();
        }
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // User methods
    public Optional<User> findUserByEmailAndPassword(String email, String password) {
        if (!mongoDBAvailable) {
            // For demo purposes, return a default user
            User user = new User();
            user.setId("1");
            user.setName("Demo User");
            user.setEmail(email);
            user.setPassword(password);
            return Optional.of(user);
        }
        
        try {
            Document doc = usersCollection.find(Filters.and(
                Filters.eq("email", email),
                Filters.eq("password", password)
            )).first();
            
            if (doc != null) {
                User user = documentToUser(doc);
                return Optional.of(user);
            }
        } catch (Exception e) {
            System.err.println("Error finding user: " + e.getMessage());
        }
        return Optional.empty();
    }

    public Optional<User> findUserByEmail(String email) {
        if (!mongoDBAvailable) {
            // For demo purposes, return a default user
            User user = new User();
            user.setId("1");
            user.setName("Demo User");
            user.setEmail(email);
            user.setPassword("password");
            return Optional.of(user);
        }
        
        try {
            Document doc = usersCollection.find(Filters.eq("email", email)).first();
            if (doc != null) {
                User user = documentToUser(doc);
                return Optional.of(user);
            }
        } catch (Exception e) {
            System.err.println("Error finding user by email: " + e.getMessage());
        }
        return Optional.empty();
    }

    public User saveUser(User user) {
        if (!mongoDBAvailable) {
            // For demo purposes, just return the user
            if (user.getId() == null || user.getId().isEmpty()) {
                user.setId("1");
            }
            return user;
        }
        
        try {
            Document doc = userToDocument(user);
            
            if (user.getId() != null && !user.getId().isEmpty()) {
                // Update existing user
                usersCollection.replaceOne(Filters.eq("_id", new ObjectId(user.getId())), doc);
            } else {
                // Insert new user
                user.setId(new ObjectId().toHexString());
                doc.append("_id", new ObjectId(user.getId()));
                usersCollection.insertOne(doc);
            }
            
            return user;
        } catch (Exception e) {
            System.err.println("Error saving user: " + e.getMessage());
            return null;
        }
    }

    public List<User> getAllUsers() {
        if (!mongoDBAvailable) {
            // Return empty list for demo
            return new ArrayList<>();
        }
        
        List<User> users = new ArrayList<>();
        try {
            for (Document doc : usersCollection.find()) {
                users.add(documentToUser(doc));
            }
        } catch (Exception e) {
            System.err.println("Error getting all users: " + e.getMessage());
        }
        return users;
    }

    // Crop methods
    public Optional<CropData> findCropByName(String name) {
        if (!mongoDBAvailable) {
            // Search in sample crops
            for (CropData crop : sampleCrops) {
                if (crop.getName().equalsIgnoreCase(name)) {
                    return Optional.of(crop);
                }
            }
            return Optional.empty();
        }
        
        try {
            // Make the search case-insensitive
            Document doc = cropsCollection.find(Filters.regex("name", "^" + name + "$", "i")).first();
            if (doc != null) {
                CropData crop = documentToCropData(doc);
                return Optional.of(crop);
            }
        } catch (Exception e) {
            System.err.println("Error finding crop by name: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<CropData> getAllCrops() {
        if (!mongoDBAvailable) {
            return new ArrayList<>(sampleCrops);
        }
        
        List<CropData> crops = new ArrayList<>();
        try {
            for (Document doc : cropsCollection.find()) {
                crops.add(documentToCropData(doc));
            }
        } catch (Exception e) {
            System.err.println("Error getting all crops: " + e.getMessage());
        }
        return crops;
    }

    public CropData saveCrop(CropData crop) {
        if (!mongoDBAvailable) {
            // For demo purposes, just return the crop
            if (crop.getId() == null || crop.getId().isEmpty()) {
                crop.setId("1");
            }
            return crop;
        }
        
        try {
            Document doc = cropDataToDocument(crop);
            
            if (crop.getId() != null && !crop.getId().isEmpty()) {
                // Update existing crop
                cropsCollection.replaceOne(Filters.eq("_id", new ObjectId(crop.getId())), doc);
            } else {
                // Insert new crop
                crop.setId(new ObjectId().toHexString());
                doc.append("_id", new ObjectId(crop.getId()));
                cropsCollection.insertOne(doc);
            }
            
            return crop;
        } catch (Exception e) {
            System.err.println("Error saving crop: " + e.getMessage());
            return null;
        }
    }

    // Helper methods for User
    private Document userToDocument(User user) {
        return new Document()
                .append("name", user.getName())
                .append("email", user.getEmail())
                .append("password", user.getPassword());
    }

    private User documentToUser(Document doc) {
        User user = new User();
        user.setId(doc.getObjectId("_id").toHexString());
        user.setName(doc.getString("name"));
        user.setEmail(doc.getString("email"));
        user.setPassword(doc.getString("password"));
        return user;
    }

    // Helper methods for CropData
    private Document cropDataToDocument(CropData crop) {
        return new Document()
                .append("name", crop.getName())
                .append("bestTimeToSow", crop.getBestTimeToSow())
                .append("soilRequired", crop.getSoilRequired())
                .append("toolsNeeded", crop.getToolsNeeded())
                .append("fertilizers", crop.getFertilizers())
                .append("pesticides", crop.getPesticides())
                .append("cropTypes", crop.getCropTypes())
                .append("marketPrice", crop.getMarketPrice())
                .append("aiSuggestion", crop.getAiSuggestion());
    }

    private CropData documentToCropData(Document doc) {
        CropData crop = new CropData();
        crop.setId(doc.getObjectId("_id").toHexString());
        crop.setName(doc.getString("name"));
        crop.setBestTimeToSow(doc.getString("bestTimeToSow"));
        crop.setSoilRequired(doc.getString("soilRequired"));
        crop.setToolsNeeded(doc.getList("toolsNeeded", String.class));
        crop.setFertilizers(doc.getList("fertilizers", String.class));
        crop.setPesticides(doc.getList("pesticides", String.class));
        crop.setCropTypes(doc.getList("cropTypes", String.class));
        crop.setMarketPrice(doc.getDouble("marketPrice"));
        crop.setAiSuggestion(doc.getString("aiSuggestion"));
        return crop;
    }

    private void initializeSampleUsers() {
        // No sample users needed for now
    }

    private void initializeSampleCropsInMemory() {
        sampleCrops = new ArrayList<>();
        
        // Sample crop data - Rice
        CropData rice = new CropData();
        rice.setId("1");
        rice.setName("Rice");
        rice.setBestTimeToSow("June-July (Monsoon season)");
        rice.setSoilRequired("Clay or loamy soil with good water retention");
        rice.setToolsNeeded(Arrays.asList("Plow", "Leveler", "Transplanter", "Combine Harvester"));
        rice.setFertilizers(Arrays.asList("Urea", "DAP", "Potash", "Zinc Sulfate"));
        rice.setPesticides(Arrays.asList("Chlorpyrifos", "Carbofuran", "Cartap Hydrochloride"));
        rice.setCropTypes(Arrays.asList("Basmati", "Non-Basmati", "Aromatic Rice"));
        rice.setMarketPrice(2100.0);
        sampleCrops.add(rice);

        // Sample crop data - Wheat
        CropData wheat = new CropData();
        wheat.setId("2");
        wheat.setName("Wheat");
        wheat.setBestTimeToSow("November-December (Rabi season)");
        wheat.setSoilRequired("Well-drained loamy soil");
        wheat.setToolsNeeded(Arrays.asList("Seed Drill", "Cultivator", "Harrow", "Combine Harvester"));
        wheat.setFertilizers(Arrays.asList("Urea", "DAP", "MOP", "SSP"));
        wheat.setPesticides(Arrays.asList("Mancozeb", "Propiconazole", "Tebuconazole"));
        wheat.setCropTypes(Arrays.asList("Durum Wheat", "Bread Wheat", "Club Wheat"));
        wheat.setMarketPrice(2150.0);
        sampleCrops.add(wheat);

        // Sample crop data - Corn
        CropData corn = new CropData();
        corn.setId("3");
        corn.setName("Corn");
        corn.setBestTimeToSow("February-March or June-July");
        corn.setSoilRequired("Deep, well-drained fertile loamy soil");
        corn.setToolsNeeded(Arrays.asList("Planter", "Cultivator", "Corn Picker", "Sheller"));
        corn.setFertilizers(Arrays.asList("Nitrogen", "Phosphorus", "Potassium", "Zinc"));
        corn.setPesticides(Arrays.asList("Atrazine", "Glyphosate", "Chlorpyrifos"));
        corn.setCropTypes(Arrays.asList("Sweet Corn", "Field Corn", "Popcorn"));
        corn.setMarketPrice(1850.0);
        sampleCrops.add(corn);
    }

    private void initializeSampleCrops() {
        // Sample crop data - Rice
        CropData rice = new CropData();
        rice.setName("Rice");
        rice.setBestTimeToSow("June-July (Monsoon season)");
        rice.setSoilRequired("Clay or loamy soil with good water retention");
        rice.setToolsNeeded(Arrays.asList("Plow", "Leveler", "Transplanter", "Combine Harvester"));
        rice.setFertilizers(Arrays.asList("Urea", "DAP", "Potash", "Zinc Sulfate"));
        rice.setPesticides(Arrays.asList("Chlorpyrifos", "Carbofuran", "Cartap Hydrochloride"));
        rice.setCropTypes(Arrays.asList("Basmati", "Non-Basmati", "Aromatic Rice"));
        rice.setMarketPrice(2100.0);
        saveCrop(rice);

        // Sample crop data - Wheat
        CropData wheat = new CropData();
        wheat.setName("Wheat");
        wheat.setBestTimeToSow("November-December (Rabi season)");
        wheat.setSoilRequired("Well-drained loamy soil");
        wheat.setToolsNeeded(Arrays.asList("Seed Drill", "Cultivator", "Harrow", "Combine Harvester"));
        wheat.setFertilizers(Arrays.asList("Urea", "DAP", "MOP", "SSP"));
        wheat.setPesticides(Arrays.asList("Mancozeb", "Propiconazole", "Tebuconazole"));
        wheat.setCropTypes(Arrays.asList("Durum Wheat", "Bread Wheat", "Club Wheat"));
        wheat.setMarketPrice(2150.0);
        saveCrop(wheat);

        // Sample crop data - Corn
        CropData corn = new CropData();
        corn.setName("Corn");
        corn.setBestTimeToSow("February-March or June-July");
        corn.setSoilRequired("Deep, well-drained fertile loamy soil");
        corn.setToolsNeeded(Arrays.asList("Planter", "Cultivator", "Corn Picker", "Sheller"));
        corn.setFertilizers(Arrays.asList("Nitrogen", "Phosphorus", "Potassium", "Zinc"));
        corn.setPesticides(Arrays.asList("Atrazine", "Glyphosate", "Chlorpyrifos"));
        corn.setCropTypes(Arrays.asList("Sweet Corn", "Field Corn", "Popcorn"));
        corn.setMarketPrice(1850.0);
        saveCrop(corn);
    }

    // Close MongoDB connection
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}