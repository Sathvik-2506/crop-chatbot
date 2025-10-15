package com.cropinfo;

import java.util.List;

public class CropData {
    private String id;
    private String name;
    private String bestTimeToSow;
    private String soilRequired;
    private List<String> toolsNeeded;
    private List<String> fertilizers;
    private List<String> pesticides;
    private List<String> cropTypes;
    private Double marketPrice;
    private String aiSuggestion;

    // Constructors
    public CropData() {}

    public CropData(String id, String name, String bestTimeToSow, String soilRequired,
                   List<String> toolsNeeded, List<String> fertilizers, List<String> pesticides,
                   List<String> cropTypes, Double marketPrice) {
        this.id = id;
        this.name = name;
        this.bestTimeToSow = bestTimeToSow;
        this.soilRequired = soilRequired;
        this.toolsNeeded = toolsNeeded;
        this.fertilizers = fertilizers;
        this.pesticides = pesticides;
        this.cropTypes = cropTypes;
        this.marketPrice = marketPrice;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBestTimeToSow() {
        return bestTimeToSow;
    }

    public void setBestTimeToSow(String bestTimeToSow) {
        this.bestTimeToSow = bestTimeToSow;
    }

    public String getSoilRequired() {
        return soilRequired;
    }

    public void setSoilRequired(String soilRequired) {
        this.soilRequired = soilRequired;
    }

    public List<String> getToolsNeeded() {
        return toolsNeeded;
    }

    public void setToolsNeeded(List<String> toolsNeeded) {
        this.toolsNeeded = toolsNeeded;
    }

    public List<String> getFertilizers() {
        return fertilizers;
    }

    public void setFertilizers(List<String> fertilizers) {
        this.fertilizers = fertilizers;
    }

    public List<String> getPesticides() {
        return pesticides;
    }

    public void setPesticides(List<String> pesticides) {
        this.pesticides = pesticides;
    }

    public List<String> getCropTypes() {
        return cropTypes;
    }

    public void setCropTypes(List<String> cropTypes) {
        this.cropTypes = cropTypes;
    }

    public Double getMarketPrice() {
        return marketPrice;
    }

    public void setMarketPrice(Double marketPrice) {
        this.marketPrice = marketPrice;
    }

    public String getAiSuggestion() {
        return aiSuggestion;
    }

    public void setAiSuggestion(String aiSuggestion) {
        this.aiSuggestion = aiSuggestion;
    }

    @Override
    public String toString() {
        return "CropData{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", bestTimeToSow='" + bestTimeToSow + '\'' +
                ", soilRequired='" + soilRequired + '\'' +
                ", toolsNeeded=" + toolsNeeded +
                ", fertilizers=" + fertilizers +
                ", pesticides=" + pesticides +
                ", cropTypes=" + cropTypes +
                ", marketPrice=" + marketPrice +
                ", aiSuggestion='" + aiSuggestion + '\'' +
                '}';
    }
}