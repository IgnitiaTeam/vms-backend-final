package com.vms_backend.vms_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

    @Bean
    WebMvcConfigurer corsConfigurer() {

        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry.addMapping("/**")
                        .allowedOrigins(
                        		"https://ai.ignitiainfotech.com",
                                "http://localhost:4200",
                                "http://172.16.1.40:4200",
                                "https://vms-frontend-production-1b50.up.railway.app",
                                "http://172.16.1.40:8080",
                                "http://148.66.156.126:8080",
                                "http://172.16.1.34:4200",
                                "http://172.16.1.34:8080"
                        )
                        .allowedMethods(
                                "GET",
                                "POST",
                                "PUT",
                                "PATCH",
                                "DELETE",
                                "OPTIONS"
                        )
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}