package com.minidiscord.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CorsConfig - Configures CORS (Cross-Origin Resource Sharing)
 * 
 * ANALOGY: Think of CORS like a security guard at a building.
 * 
 * Problem: Your React frontend runs on http://localhost:3000
 *          Your Java backend runs on http://localhost:8080
 *          These are different "origins" (different ports = different origins)
 * 
 * Browser Security: Browsers block requests between different origins
 *                   (for security - prevents malicious websites from accessing your data)
 * 
 * Solution: CORS tells the browser "it's okay, allow requests from this origin"
 * 
 * This is like the security guard having a list of approved visitors.
 * 
 * @Configuration tells Spring this configures the application
 */
@Configuration
public class CorsConfig {
    
    /**
     * Configure CORS settings
     * 
     * This allows your React frontend to make requests to the backend.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")  // Apply to all /api/* endpoints
                    .allowedOrigins("http://localhost:3000")  // Allow React app
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // Allow these HTTP methods
                    .allowedHeaders("*")  // Allow all headers
                    .allowCredentials(true);  // Allow cookies/authentication
                
                // Also allow WebSocket connections
                registry.addMapping("/ws/**")
                    .allowedOrigins("http://localhost:3000")
                    .allowedMethods("*")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}

