package com.codeanalyzer.service;

import com.codeanalyzer.exception.AiResponseParsingException;
import com.codeanalyzer.model.request.AnalyzeRequest;
import com.codeanalyzer.model.response.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Serviço principal de análise de código.
 *
 * Orquestra todo o fluxo de análise:
 * 1. Detecção de linguagem
 * 2. Construção do prompt estruturado
 * 3. Chamada ao serviço de IA (Ollama)
 * 4. Parsing e validação da resposta
 * 5. Montagem do resultado final
 *
 * Princípio Aberto/Fechado (OCP): Novos tipos de análise podem ser
 * adicionados sem alterar a lógica existente.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeAnalyzerService {

    private final OllamaService ollamaService;
    private final LanguageDetectorService languageDetectorService;
    private final ObjectMapper objectMapper;

    @Value("${ollama.model}")
    private String aiModel;

    /**
     * Analisa o código recebido usando IA e retorna um relatório completo.
     *
     * @param request requisição contendo o código e metadados
     * @return resposta com problemas, melhorias e scores
     */
    public AnalysisResponse analyzeCode(AnalyzeRequest request) {
        long startTime = System.currentTimeMillis();
        String analysisId = UUID.randomUUID().toString();

        log.info("[{}] Iniciando análise de código ({} linhas)",
                analysisId, countLines(request.getCode()));

        // 1. Detectar linguagem (ou usar a informada pelo usuário)
        String language = resolveLanguage(request);

        // 2. Construir o prompt estruturado para a IA
        String prompt = buildAnalysisPrompt(request.getCode(), language, request.getContext());

        // 3. Enviar para a IA e obter resposta
        String aiResponse = ollamaService.generate(prompt);
        log.debug("[{}] Resposta bruta da IA: {}", analysisId, aiResponse);

        // 4. Parsear a resposta JSON da IA
        AnalysisResponse response = parseAiResponse(aiResponse, analysisId);

        // 5. Enriquecer resposta com metadados
        long processingTime = System.currentTimeMillis() - startTime;
        response.setAnalysisId(analysisId);
        response.setLanguage(language);
        response.setLinesAnalyzed(countLines(request.getCode()));
        response.setAiModel(aiModel);
        response.setProcessingTimeMs(processingTime);
        response.setAnalyzedAt(LocalDateTime.now());

        log.info("[{}] Análise concluída em {}ms. Score: {}/10, {} problemas, {} melhorias",
                analysisId, processingTime, response.getOverallScore(),
                response.getProblems() != null ? response.getProblems().size() : 0,
                response.getImprovements() != null ? response.getImprovements().size() : 0);

        return response;
    }

    /**
     * Resolve a linguagem: usa a informada pelo usuário ou detecta automaticamente.
     */
    private String resolveLanguage(AnalyzeRequest request) {
        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            log.info("Linguagem informada pelo usuário: {}", request.getLanguage());
            return request.getLanguage().toLowerCase().trim();
        }

        String detected = languageDetectorService.detect(request.getCode());
        log.info("Linguagem detectada automaticamente: {}", detected);
        return detected;
    }

    /**
     * Constrói o prompt de análise estruturado para a IA.
     *
     * O prompt é cuidadosamente elaborado para obter respostas
     * consistentes e no formato JSON esperado.
     */
    private String buildAnalysisPrompt(String code, String language, String context) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Você é um engenheiro de software sênior especializado em code review.\n");
        prompt.append("Analise o código abaixo de forma RIGOROSA e DETALHADA.\n\n");

        prompt.append("## CÓDIGO PARA ANÁLISE\n");
        prompt.append("Linguagem: ").append(language).append("\n");

        if (context != null && !context.isBlank()) {
            prompt.append("Contexto: ").append(context).append("\n");
        }

        prompt.append("```").append(language).append("\n");
        prompt.append(code).append("\n");
        prompt.append("```\n\n");

        prompt.append("## INSTRUÇÕES\n");
        prompt.append("Analise o código considerando:\n");
        prompt.append("1. **Problemas**: bugs, vulnerabilidades, code smells, anti-patterns\n");
        prompt.append("2. **Melhorias**: otimizações, refatorações, boas práticas\n");
        prompt.append("3. **Score detalhado**: nota de 0 a 10 em cada categoria\n\n");

        prompt.append("## FORMATO DE RESPOSTA (JSON OBRIGATÓRIO)\n");
        prompt.append("Responda EXATAMENTE neste formato JSON:\n");
        prompt.append("```json\n");
        prompt.append("{\n");
        prompt.append("  \"overall_score\": 7.5,\n");
        prompt.append("  \"detailed_score\": {\n");
        prompt.append("    \"performance\": 8.0,\n");
        prompt.append("    \"security\": 7.0,\n");
        prompt.append("    \"readability\": 7.5,\n");
        prompt.append("    \"maintainability\": 7.0,\n");
        prompt.append("    \"best_practices\": 8.0\n");
        prompt.append("  },\n");
        prompt.append("  \"problems\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"type\": \"SECURITY|PERFORMANCE|BUG|CODE_SMELL|STYLE\",\n");
        prompt.append("      \"severity\": \"CRITICAL|HIGH|MEDIUM|LOW\",\n");
        prompt.append("      \"description\": \"Descrição clara do problema\",\n");
        prompt.append("      \"line\": 10,\n");
        prompt.append("      \"suggestion\": \"Como corrigir o problema\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"improvements\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"category\": \"PERFORMANCE|SECURITY|READABILITY|MAINTAINABILITY|BEST_PRACTICE\",\n");
        prompt.append("      \"priority\": \"HIGH|MEDIUM|LOW\",\n");
        prompt.append("      \"description\": \"Descrição da melhoria\",\n");
        prompt.append("      \"current_code\": \"trecho atual\",\n");
        prompt.append("      \"suggested_code\": \"trecho melhorado\",\n");
        prompt.append("      \"impact\": \"Impacto esperado\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"summary\": \"Resumo geral da qualidade do código\"\n");
        prompt.append("}\n");
        prompt.append("```\n\n");

        prompt.append("IMPORTANTE: Responda APENAS com o JSON, sem texto adicional.\n");
        prompt.append("Os scores devem refletir a real qualidade do código.\n");
        prompt.append("Liste TODOS os problemas e melhorias que encontrar.\n");

        return prompt.toString();
    }

    /**
     * Parseia a resposta JSON da IA e constrói o objeto AnalysisResponse.
     *
     * Inclui tratamento robusto de erros e fallback para respostas mal formatadas.
     */
    private AnalysisResponse parseAiResponse(String aiResponse, String analysisId) {
        try {
            // Tenta extrair JSON da resposta (pode vir com texto extra)
            String jsonContent = extractJson(aiResponse);
            JsonNode root = objectMapper.readTree(jsonContent);

            // Parsear score geral
            double overallScore = clampScore(root.path("overall_score").asDouble(5.0));

            // Parsear score detalhado
            DetailedScore detailedScore = parseDetailedScore(root.path("detailed_score"));

            // Parsear problemas
            List<CodeProblem> problems = parseProblems(root.path("problems"));

            // Parsear melhorias
            List<CodeImprovement> improvements = parseImprovements(root.path("improvements"));

            // Resumo
            String summary = root.path("summary").asText("Análise concluída sem resumo disponível.");

            return AnalysisResponse.builder()
                    .overallScore(overallScore)
                    .detailedScore(detailedScore)
                    .problems(problems)
                    .improvements(improvements)
                    .summary(summary)
                    .build();

        } catch (JsonProcessingException e) {
            log.error("[{}] Erro ao parsear resposta da IA: {}", analysisId, e.getMessage());
            log.debug("[{}] Resposta bruta que falhou no parse: {}", analysisId, aiResponse);

            // Retorna resposta de fallback em vez de lançar exceção
            return buildFallbackResponse(aiResponse);
        }
    }

    /**
     * Extrai o conteúdo JSON da resposta da IA.
     * Lida com casos onde a IA retorna texto extra antes/depois do JSON.
     */
    private String extractJson(String response) {
        if (response == null || response.isBlank()) {
            throw new AiResponseParsingException("Resposta da IA está vazia");
        }

        String trimmed = response.trim();

        // Se já começa com {, é JSON direto
        if (trimmed.startsWith("{")) {
            return trimmed;
        }

        // Tenta extrair JSON entre ```json e ```
        int jsonStart = trimmed.indexOf("```json");
        if (jsonStart != -1) {
            int start = trimmed.indexOf("{", jsonStart);
            int end = trimmed.lastIndexOf("}");
            if (start != -1 && end != -1 && end > start) {
                return trimmed.substring(start, end + 1);
            }
        }

        // Tenta extrair qualquer bloco JSON
        int start = trimmed.indexOf("{");
        int end = trimmed.lastIndexOf("}");
        if (start != -1 && end != -1 && end > start) {
            return trimmed.substring(start, end + 1);
        }

        throw new AiResponseParsingException(
                "Não foi possível extrair JSON da resposta da IA: " +
                trimmed.substring(0, Math.min(200, trimmed.length())));
    }

    /**
     * Parseia o score detalhado do JSON.
     */
    private DetailedScore parseDetailedScore(JsonNode node) {
        if (node.isMissingNode() || node.isNull()) {
            return DetailedScore.builder()
                    .performance(5.0)
                    .security(5.0)
                    .readability(5.0)
                    .maintainability(5.0)
                    .bestPractices(5.0)
                    .build();
        }

        return DetailedScore.builder()
                .performance(clampScore(node.path("performance").asDouble(5.0)))
                .security(clampScore(node.path("security").asDouble(5.0)))
                .readability(clampScore(node.path("readability").asDouble(5.0)))
                .maintainability(clampScore(node.path("maintainability").asDouble(5.0)))
                .bestPractices(clampScore(node.path("best_practices").asDouble(5.0)))
                .build();
    }

    /**
     * Parseia a lista de problemas do JSON.
     */
    private List<CodeProblem> parseProblems(JsonNode node) {
        List<CodeProblem> problems = new ArrayList<>();

        if (node.isArray()) {
            for (JsonNode item : node) {
                problems.add(CodeProblem.builder()
                        .type(item.path("type").asText("UNKNOWN"))
                        .severity(item.path("severity").asText("MEDIUM"))
                        .description(item.path("description").asText())
                        .line(item.has("line") ? item.path("line").asInt() : null)
                        .suggestion(item.path("suggestion").asText())
                        .build());
            }
        }

        return problems;
    }

    /**
     * Parseia a lista de melhorias do JSON.
     */
    private List<CodeImprovement> parseImprovements(JsonNode node) {
        List<CodeImprovement> improvements = new ArrayList<>();

        if (node.isArray()) {
            for (JsonNode item : node) {
                improvements.add(CodeImprovement.builder()
                        .category(item.path("category").asText("GENERAL"))
                        .priority(item.path("priority").asText("MEDIUM"))
                        .description(item.path("description").asText())
                        .currentCode(item.path("current_code").asText(null))
                        .suggestedCode(item.path("suggested_code").asText(null))
                        .impact(item.path("impact").asText(null))
                        .build());
            }
        }

        return improvements;
    }

    /**
     * Constrói uma resposta de fallback quando o parse da IA falha.
     * Inclui a resposta bruta como resumo para que o usuário
     * ainda receba alguma informação útil.
     */
    private AnalysisResponse buildFallbackResponse(String rawResponse) {
        log.warn("Usando resposta de fallback - parse da IA falhou");

        return AnalysisResponse.builder()
                .overallScore(0.0)
                .detailedScore(DetailedScore.builder()
                        .performance(0.0)
                        .security(0.0)
                        .readability(0.0)
                        .maintainability(0.0)
                        .bestPractices(0.0)
                        .build())
                .problems(List.of(CodeProblem.builder()
                        .type("PARSE_ERROR")
                        .severity("HIGH")
                        .description("Não foi possível parsear a resposta da IA. " +
                                "A análise retornou dados em formato inesperado.")
                        .suggestion("Tente novamente. Se o erro persistir, verifique o modelo do Ollama.")
                        .build()))
                .improvements(List.of())
                .summary("Falha no processamento da análise. Resposta bruta: " +
                        rawResponse.substring(0, Math.min(500, rawResponse.length())))
                .build();
    }

    /**
     * Garante que o score está entre 0 e 10.
     */
    private double clampScore(double score) {
        return Math.max(0.0, Math.min(10.0, Math.round(score * 10.0) / 10.0));
    }

    /**
     * Conta o número de linhas do código.
     */
    private int countLines(String code) {
        if (code == null || code.isEmpty()) return 0;
        return code.split("\n").length;
    }
}
