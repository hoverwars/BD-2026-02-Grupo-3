package com.grupo3.flights;

import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FlightsApplication {

    public static void main(String[] args) {
        // Swagger UI and OpenAPI docs are exposed only when ENVIRONMENT=DEV.
        boolean dev = "DEV".equals(System.getenv("ENVIRONMENT"));

        SpringApplication app = new SpringApplication(FlightsApplication.class);
        app.setDefaultProperties(Map.of(
                "springdoc.api-docs.enabled", dev,
                "springdoc.swagger-ui.enabled", dev));
        app.run(args);
    }
}
