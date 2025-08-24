package com.example.order_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

    @Bean
    public RestClient inventoryClient(@Value("${inventory.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}