package com.codeanalyzer.controller;

import com.codeanalyzer.model.request.AnalyzeRequest;
import com.codeanalyzer.model.response.AnalysisResponse;
import com.codeanalyzer.model.response.ErrorResponse;
import com.codeanalyzer.service.CodeAnalyzerService;
import com.codeanalyzer.service.OllamaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * Controller REST para análise de código com IA.
 *
 * Expõe os endpoints da API para análise síncrona e por streaming,
 * além de endpoints auxiliares como health check e detecção de linguagem.
 *
 * Todos os endpoints seguem o padrão /api/v1/ para versionamento.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Code Analyzer", description = "Endpoints para análise inteligente de código")
public class AnalyzeController {

    private final CodeAnalyzerService codeAnalyzerService;
    private final OllamaService ollamaService;
    private final com.codeanalyzer.service.LanguageDetectorService languageDetectorService;

    /**
     * Endpoint principal de análise de código.
     *
     * Recebe código-fonte, detecta a linguagem (se não informada),
     * envia para a IA analisar e retorna um relatório completo
     * com problemas, melhorias e scores detalhados.
     */
    @PostMapping("/analyze")
    @Operation(
            summary = "Analisar código",
            description = "Envia código para análise por IA. Detecta linguagem automaticamente, " +
                    "identifica problemas, sugere melhorias e gera scores detalhados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Análise concluída com sucesso",
                    content = @Content(schema = @Schema(implementation = AnalysisResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Serviço de IA indisponível",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<AnalysisResponse> analyzeCode(
            @Valid @RequestBody AnalyzeRequest request) {

        log.info("Recebida requisição de análise. Código: {} chars, Linguagem: {}",
                request.getCode().length(),
                request.getLanguage() != null ? request.getLanguage() : "auto-detect");

        AnalysisResponse response = codeAnalyzerService.analyzeCode(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de análise com resposta em streaming (SSE).
     *
     * Útil para análises longas onde o cliente deseja receber
     * partes da resposta progressivamente.
     */
    @PostMapping(value = "/analyze/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(
            summary = "Analisar código (streaming)",
            description = "Envia código para análise por IA com resposta em tempo real via Server-Sent Events."
    )
    public Flux<String> analyzeCodeStream(@Valid @RequestBody AnalyzeRequest request) {
        log.info("Recebida requisição de análise (streaming). Código: {} chars", request.getCode().length());

        String language = request.getLanguage() != null ?
                request.getLanguage() : languageDetectorService.detect(request.getCode());

        String prompt = buildStreamPrompt(request.getCode(), language);
        return ollamaService.generateStream(prompt);
    }

    /**
     * Endpoint para detectar a linguagem de um código.
     */
    @PostMapping("/detect-language")
    @Operation(
            summary = "Detectar linguagem",
            description = "Detecta automaticamente a linguagem de programação do código enviado."
    )
    public ResponseEntity<Map<String, String>> detectLanguage(
            @RequestBody Map<String, String> body) {

        String code = body.get("code");
        if (code == null || code.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Campo 'code' é obrigatório"));
        }

        String language = languageDetectorService.detect(code);
        return ResponseEntity.ok(Map.of("language", language));
    }

    /**
     * Health check do serviço e do Ollama.
     */
    @GetMapping("/health")
    @Operation(
            summary = "Health Check",
            description = "Verifica o status do serviço e da conexão com o Ollama."
    )
    public ResponseEntity<Map<String, Object>> healthCheck() {
        boolean ollamaHealthy = ollamaService.isHealthy();

        Map<String, Object> health = Map.of(
                "status", ollamaHealthy ? "UP" : "DEGRADED",
                "service", "Code Analyzer AI",
                "version", "1.0.0",
                "ollama", Map.of(
                        "status", ollamaHealthy ? "CONNECTED" : "DISCONNECTED",
                        "url", "http://localhost:11434"
                )
        );

        HttpStatus status = ollamaHealthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(health);
    }

    /**
     * Constrói um prompt simplificado para o modo streaming.
     */
    private String buildStreamPrompt(String code, String language) {
        return String.format(
                "Analise o seguinte código %s e forneça um review detalhado " +
                "com problemas encontrados, sugestões de melhoria e uma nota de 0 a 10:\n\n" +
                "```%s\n%s\n```\n\n" +
                "Forneça a análise de forma estruturada e clara.",
                language, language, code
        );
    }
}
