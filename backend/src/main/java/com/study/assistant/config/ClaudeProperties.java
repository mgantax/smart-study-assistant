package com.study.assistant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.claude")
public record ClaudeProperties(String apiKey, String model, int maxTokens) {}