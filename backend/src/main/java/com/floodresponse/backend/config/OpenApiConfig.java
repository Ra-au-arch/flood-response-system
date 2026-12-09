package com.floodresponse.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Bean
    public OpenAPI floodResponseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flood Disaster Response & Decision Support REST API")
                        .description("Comprehensive REST API backend for citizen flood distress reporting, machine learning susceptibility predictions, automated decision support, and emergency rescue resource dispatch.")
                        .version("2.0.0 (Week 2 - Authentication & Reporting)")
                        .contact(new Contact()
                                .name("Disaster Management Engineering Team")
                                .email("support@floodresponse.org"))
                        .license(new License()
                                .name("Academic / Project License")
                                .url("https://floodresponse.org/license")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter JWT token generated from /api/v1/auth/login or /api/v1/auth/register")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server (macOS Host)"),
                        new Server().url("http://10.0.2.2:8080").description("Android Emulator Host Gateway")
                ));
    }
}
