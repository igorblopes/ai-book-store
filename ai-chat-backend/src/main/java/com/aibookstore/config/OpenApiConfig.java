package com.aibookstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("AI Book Store · AI Chat Backend")
                .version("0.1.0")
                .description("Chat com o Livreiro: streaming (SSE), skills, guardrails e consulta da memória das conversas."));
    }
}
