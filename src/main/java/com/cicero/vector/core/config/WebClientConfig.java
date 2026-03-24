package com.cicero.vector.core.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${vector.ai.base-url}")
    private String vectorAiBaseUrl;

    @Bean
    public WebClient vectorAiWebClient() {
        return WebClient.builder()
                .baseUrl(vectorAiBaseUrl)
                .build();
    }
}
