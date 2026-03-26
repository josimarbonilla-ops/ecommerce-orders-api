package com.example.ecommerce_orders_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-commerce Orders API")
                        .version("1.0")
                        .description("Documentación de la API")
                        .contact(new Contact()
                                .name("Soporte")
                                .email("soporte@ejemplo.com")));
    }

    public static class WebConfig {
    }
}