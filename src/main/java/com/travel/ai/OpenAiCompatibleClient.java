package com.travel.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class OpenAiCompatibleClient {
    private static final int MAX_RESPONSE_BYTES = 1024 * 1024;
    private final ObjectMapper mapper;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public OpenAiCompatibleClient(ObjectMapper mapper,
                                  @Value("${ai.connect-timeout-ms:10000}") int connectTimeoutMs,
                                  @Value("${ai.read-timeout-ms:30000}") int readTimeoutMs) {
        this.mapper = mapper;
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    public String chat(AiProviderConfig provider, String systemPrompt, String userPrompt)
            throws AiClientException {
        if (!provider.isConfigured()) throw new AiClientException("API key is not configured");
        HttpURLConnection connection = null;
        try {
            connection = open(provider.getApiUrl());
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(connectTimeoutMs);
            connection.setReadTimeout(readTimeoutMs);
            connection.setRequestProperty("Authorization", "Bearer " + provider.getApiKey());
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", provider.getModel());
            body.put("temperature", 0.7);
            body.put("stream", false);
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(message("system", systemPrompt));
            messages.add(message("user", userPrompt));
            body.put("messages", messages);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(mapper.writeValueAsBytes(body));
            }

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String response = readLimited(stream);
            if (status < 200 || status >= 300) {
                throw new AiClientException("Provider returned HTTP " + status, status);
            }
            JsonNode root = mapper.readTree(response);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            if (content.trim().isEmpty()) throw new AiClientException("Response content is missing");
            return content.trim();
        } catch (AiClientException e) {
            throw e;
        } catch (Exception e) {
            throw new AiClientException("Provider request failed", e);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    protected HttpURLConnection open(String apiUrl) throws IOException {
        URL url = new URL(apiUrl);
        if (!"https".equalsIgnoreCase(url.getProtocol()) &&
                !"http".equalsIgnoreCase(url.getProtocol())) {
            throw new IOException("Unsupported API protocol");
        }
        return (HttpURLConnection) url.openConnection();
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> value = new LinkedHashMap<>();
        value.put("role", role);
        value.put("content", content);
        return value;
    }

    private String readLimited(InputStream input) throws IOException, AiClientException {
        if (input == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > MAX_RESPONSE_BYTES) throw new AiClientException("Provider response is too large");
            out.write(buffer, 0, count);
        }
        return out.toString(StandardCharsets.UTF_8.name());
    }
}
