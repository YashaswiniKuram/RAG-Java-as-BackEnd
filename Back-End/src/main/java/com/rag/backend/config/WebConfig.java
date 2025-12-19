package com.rag.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*") // Allow all origins for dev
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve the Front-End folder as static resources
        // This allows accessing http://localhost:8080/index.html to view the app 
        // and solves CORS/Relative Path issues with /api
        
        String frontEndPath = Paths.get("..", "Front-End").toAbsolutePath().toUri().toString();
        
        registry.addResourceHandler("/**")
                .addResourceLocations(frontEndPath);
    }
}
