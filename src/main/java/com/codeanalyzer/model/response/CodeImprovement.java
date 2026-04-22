package com.codeanalyzer.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa uma melhoria sugerida para o código analisado.
 *
 * Cada sugestão inclui categoria, prioridade, descrição,
 * o trecho atual e o código sugerido como alternativa.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Melhoria sugerida para o código")
public class CodeImprovement {

    @Schema(description = "Categoria da melhoria", example = "PERFORMANCE")
    private String category;

    @Schema(description = "Prioridade: HIGH, MEDIUM, LOW", example = "MEDIUM")
    private String priority;

    @Schema(description = "Descrição detalhada da melhoria sugerida")
    private String description;

    @Schema(description = "Trecho de código atual (com problema)")
    private String currentCode;

    @Schema(description = "Trecho de código sugerido (melhorado)")
    private String suggestedCode;

    @Schema(description = "Impacto esperado da melhoria")
    private String impact;
}
