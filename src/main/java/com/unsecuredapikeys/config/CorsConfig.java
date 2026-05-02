package com.unsecuredapikeys.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS Configuration for Frontend-Backend Communication
 * 
 * Allows requests from:
 * - Local development (localhost:3000, localhost:5173)
 * - Vercel deployments (*.vercel.app)
 * - Custom domains
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns(
                "http://localhost:3000",
                "http://localhost:5173",
                "https://unsecuredapikeys.vercel.app",
                "https://unsecuredapikeys-frontend.vercel.app",
                "https://*.vercel.app"
            )
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);

        // Allow Swagger/OpenAPI endpoints
        registry.addMapping("/swagger-ui/**")
            .allowedOriginPatterns("*")
            .allowedMethods("GET", "OPTIONS")
            .maxAge(3600);

        registry.addMapping("/v3/api-docs")
            .allowedOriginPatterns("*")
            .allowedMethods("GET", "OPTIONS")
            .maxAge(3600);
    }
}
