package com.codeanalyzer.service;

import com.codeanalyzer.exception.AiServiceException;
import com.codeanalyzer.model.ollama.OllamaRequest;
import com.codeanalyzer.model.ollama.OllamaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * Serviço de integração com a API do Ollama.
 *
 * Responsável por enviar prompts para o modelo de IA local
 * e processar as respostas, tanto no modo síncrono quanto streaming.
 *
 * Princípio de Responsabilidade Única (SRP): Este serviço
 * foca APENAS na comunicação com o Ollama, sem lógica de negócio.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OllamaService {

    private final WebClient ollamaWebClient;

    @Value("${ollama.model}")
    private String model;

    @Value("${ollama.temperature}")
    private double temperature;

    @Value("${ollama.max-tokens}")
    private int maxTokens;

    /**
     * Envia um prompt para o Ollama e retorna a resposta completa (síncrono).
     *
     * @param prompt texto do prompt a ser enviado
     * @return resposta completa do modelo
     * @throws AiServiceException se houver erro na comunicação
     */
    public String generate(String prompt) {
        log.info("Enviando prompt para Ollama (modelo: {}, tamanho: {} chars)", model, prompt.length());

        OllamaRequest request = buildRequest(prompt, false);

        try {
            OllamaResponse response = ollamaWebClient
                    .post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .timeout(Duration.ofSeconds(120))
                    .block();

            if (response == null || response.getResponse() == null) {
                throw new AiServiceException("Resposta vazia do Ollama");
            }

            log.info("Resposta recebida do Ollama ({} tokens gerados)",
                    response.getEvalCount() != null ? response.getEvalCount() : "N/A");

            return response.getResponse();

        } catch (WebClientRequestException e) {
            log.error("Erro de conexão com Ollama: {}", e.getMessage());
            throw new AiServiceException(
                    "Não foi possível conectar ao Ollama. Verifique se o serviço está rodando em " +
                    "http://localhost:11434 e se o modelo '" + model + "' está disponível.", e);

        } catch (WebClientResponseException e) {
            log.error("Erro na resposta do Ollama: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new AiServiceException(
                    "Ollama retornou erro " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);

        } catch (AiServiceException e) {
            throw e;

        } catch (Exception e) {
            log.error("Erro inesperado ao comunicar com Ollama: {}", e.getMessage(), e);
            throw new AiServiceException("Erro inesperado na comunicação com a IA: " + e.getMessage(), e);
        }
    }

    /**
     * Envia um prompt para o Ollama e retorna a resposta em streaming (reativo).
     *
     * Útil para respostas longas onde o cliente quer receber dados
     * progressivamente via Server-Sent Events (SSE).
     *
     * @param prompt texto do prompt a ser enviado
     * @return Flux de strings com partes da resposta
     */
    public Flux<String> generateStream(String prompt) {
        log.info("Iniciando streaming com Ollama (modelo: {})", model);

        OllamaRequest request = buildRequest(prompt, true);

        return ollamaWebClient
                .post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(OllamaResponse.class)
                .map(OllamaResponse::getResponse)
                .filter(text -> text != null && !text.isEmpty())
                .timeout(Duration.ofSeconds(120))
                .doOnError(e -> log.error("Erro durante streaming: {}", e.getMessage()))
                .onErrorResume(e -> Flux.just("[ERRO] Falha no streaming: " + e.getMessage()));
    }

    /**
     * Verifica se o serviço Ollama está disponível e saudável.
     *
     * @return true se o Ollama está respondendo
     */
    public boolean isHealthy() {
        try {
            ollamaWebClient
                    .get()
                    .uri("/api/tags")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
            return true;
        } catch (Exception e) {
            log.warn("Ollama health check falhou: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Constrói o objeto de requisição para o Ollama com as configurações padrão.
     */
    private OllamaRequest buildRequest(String prompt, boolean stream) {
        return OllamaRequest.builder()
                .model(model)
                .prompt(prompt)
                .stream(stream)
                .format("json")
                .options(Map.of(
                        "temperature", temperature,
                        "num_predict", maxTokens,
                        "top_p", 0.9,
                        "top_k", 40
                ))
                .build();
    }
}
