package com.study.assistant.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// imports: Value, Configuration, CorsRegistry, WebMvcConfigurer


import org.springframework.context.annotation.Configuration;

@Configuration                                // marks this as a Spring configuration class
public class WebConfig implements WebMvcConfigurer {

    private final String allowedOrigins;

    public WebConfig(@Value("${app.cors.allowed-origins}") String allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                 // which paths
                .allowedOrigins(allowedOrigins)               // from the property
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
    }
}
