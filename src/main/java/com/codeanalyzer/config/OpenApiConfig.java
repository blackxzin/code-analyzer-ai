package com.codeanalyzer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do Swagger/OpenAPI para documentação automática da API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI codeAnalyzerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Code Analyzer AI - API")
                        .description("API REST para análise inteligente de código usando IA (Ollama). " +
                                "Detecta problemas, sugere melhorias e gera scores detalhados.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Code Analyzer AI Team")
                                .email("contato@codeanalyzer.dev"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor de Desenvolvimento")));
    }
}
