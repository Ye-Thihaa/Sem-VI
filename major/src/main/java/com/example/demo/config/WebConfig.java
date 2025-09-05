package com.example.demo.config; // Adjust the package name if your structure is different (e.g., com.example.demo)

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Apply CORS rules to all endpoints
                .allowedOrigins(
                    "http://localhost:3000",
                    "http://127.0.0.1:3000",
                    "http://localhost:5173",
                    "http://172.20.10.194:5173",
                    "https://orbi-uit.vercel.app" // Removed potential trailing space
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Explicitly allow common methods and OPTIONS
                .allowedHeaders("*") // Allow all headers
                .allowCredentials(true); // Allow credentials if needed by your frontend
    }
}