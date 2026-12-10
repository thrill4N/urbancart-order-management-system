package com.urbancart.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI urbanCartOpenApi() {
        return new OpenAPI().info(new Info()
                .title("UrbanCart API")
                .description("UrbanCart reporting API")
                .version("0.0.1"));
    }
}