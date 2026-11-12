package com.stockly.stocklybackend.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI stocklyOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }

    @Bean
    GroupedOpenApi accesoApi() {
        return GroupedOpenApi.builder()
                .group("acceso")
                .packagesToScan("com.stockly.stocklybackend.acceso.controller")
                .build();
    }

    @Bean
    GroupedOpenApi catalogoApi() {
        return GroupedOpenApi.builder()
                .group("catalogo")
                .packagesToScan("com.stockly.stocklybackend.catalogo.controller")
                .build();
    }
}
