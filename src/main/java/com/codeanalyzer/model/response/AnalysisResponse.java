package com.codeanalyzer.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de resposta principal da análise de código.
 *
 * Contém todos os resultados: problemas encontrados, melhorias sugeridas,
 * score geral, score detalhado e metadados da análise.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resultado completo da análise de código")
public class AnalysisResponse {

    @Schema(description = "Identificador único da análise")
    private String analysisId;

    @Schema(description = "Linguagem detectada ou informada")
    private String language;

    @Schema(description = "Score geral do código (0-10)")
    private double overallScore;

    @Schema(description = "Score detalhado por categoria")
    private DetailedScore detailedScore;

    @Schema(description = "Lista de problemas encontrados no código")
    private List<CodeProblem> problems;

    @Schema(description = "Lista de melhorias sugeridas")
    private List<CodeImprovement> improvements;

    @Schema(description = "Resumo geral da análise")
    private String summary;

    @Schema(description = "Número total de linhas analisadas")
    private int linesAnalyzed;

    @Schema(description = "Modelo de IA utilizado")
    @JsonProperty("ai_model")
    private String aiModel;

    @Schema(description = "Tempo de processamento em milissegundos")
    @JsonProperty("processing_time_ms")
    private long processingTimeMs;

    @Schema(description = "Data e hora da análise")
    private LocalDateTime analyzedAt;
}
