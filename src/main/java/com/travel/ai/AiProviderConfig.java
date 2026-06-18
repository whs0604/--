package com.travel.ai;

public class AiProviderConfig {
    private final String id;
    private final String displayName;
    private final String apiUrl;
    private final String model;
    private final String apiKey;

    public AiProviderConfig(String id, String displayName, String apiUrl, String model, String apiKey) {
        this.id = id;
        this.displayName = displayName;
        this.apiUrl = apiUrl;
        this.model = model;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getApiUrl() { return apiUrl; }
    public String getModel() { return model; }
    public String getApiKey() { return apiKey; }
    public boolean isConfigured() { return !apiKey.isEmpty(); }
}
