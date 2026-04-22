package com.codeanalyzer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

/**
 * Configuração do WebClient para comunicação com a API do Ollama.
 *
 * Define timeouts, tamanho máximo de buffer e URL base
 * para garantir estabilidade nas chamadas HTTP.
 */
@Configuration
public class WebClientConfig {

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.timeout.connect}")
    private int connectTimeout;

    @Value("${ollama.timeout.read}")
    private int readTimeout;

    /**
     * Cria um WebClient configurado para comunicação com o Ollama.
     * Buffer aumentado para suportar respostas grandes de análise.
     */
    @Bean
    public WebClient ollamaWebClient() {
        // Configura o HttpClient do Reactor Netty com timeouts
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(readTimeout))
                .option(io.netty.channel.ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        connectTimeout * 1000);

        // Aumenta o buffer para 16MB (respostas de IA podem ser grandes)
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024))
                .build();

        return WebClient.builder()
                .baseUrl(ollamaBaseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .exchangeStrategies(strategies)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
