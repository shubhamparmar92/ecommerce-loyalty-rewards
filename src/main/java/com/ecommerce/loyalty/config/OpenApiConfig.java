package com.ecommerce.loyalty.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "E-Commerce Loyalty Rewards API",
                version = "1.0.0",
                description = "API specification for the Smart Loyalty Point Redemption feature",
                contact = @Contact(
                        name = "E-Commerce API Support",
                        email = "api-support@ecommerce.example.com"
                ),
                license = @License(name = "Proprietary")
        ),
        servers = {
                @Server(url = "https://api.ecommerce.example.com/v1", description = "Production server"),
                @Server(url = "https://staging-api.ecommerce.example.com/v1", description = "Staging server"),
                @Server(url = "http://localhost:8080/api/v1", description = "Development server")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT token obtained from authentication endpoint"
)
public class OpenApiConfig {
}