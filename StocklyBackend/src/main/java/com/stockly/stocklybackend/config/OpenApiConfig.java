package com.stockly.stocklybackend.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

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
