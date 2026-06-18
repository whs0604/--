package com.travel.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiProviderRegistry {
    private final String activeProvider;
    private final AiProviderConfig agnes;
    private final AiProviderConfig deepSeek;

    public AiProviderRegistry(
            @Value("${ai.provider:agnes}") String activeProvider,
            @Value("${agnes.api.url}") String agnesUrl,
            @Value("${agnes.api.model}") String agnesModel,
            @Value("${agnes.api.key:}") String agnesKey,
            @Value("${deepseek.api.url}") String deepSeekUrl,
            @Value("${deepseek.api.model}") String deepSeekModel,
            @Value("${deepseek.api.key:}") String deepSeekKey) {
        this.activeProvider = "deepseek".equalsIgnoreCase(activeProvider) ? "deepseek" : "agnes";
        this.agnes = new AiProviderConfig("agnes", "Agnes AI", agnesUrl, agnesModel, agnesKey);
        this.deepSeek = new AiProviderConfig("deepseek", "DeepSeek", deepSeekUrl, deepSeekModel, deepSeekKey);
    }

    public AiProviderConfig getActive() {
        return "deepseek".equals(activeProvider) ? deepSeek : agnes;
    }

    public String getActiveProvider() { return activeProvider; }
}
