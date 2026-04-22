package com.codeanalyzer.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa um problema encontrado no código analisado.
 *
 * Cada problema inclui tipo, severidade, descrição, localização
 * e uma sugestão de correção.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Problema identificado no código")
public class CodeProblem {

    @Schema(description = "Tipo do problema", example = "SECURITY")
    private String type;

    @Schema(description = "Severidade: CRITICAL, HIGH, MEDIUM, LOW", example = "HIGH")
    private String severity;

    @Schema(description = "Descrição detalhada do problema")
    private String description;

    @Schema(description = "Linha aproximada onde o problema foi encontrado", example = "15")
    private Integer line;

    @Schema(description = "Sugestão de como corrigir o problema")
    private String suggestion;
}
