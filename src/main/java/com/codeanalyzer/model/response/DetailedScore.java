package com.codeanalyzer.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Score detalhado da análise de código.
 *
 * Divide a avaliação em categorias específicas para fornecer
 * feedback mais granular e útil ao desenvolvedor.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Score detalhado por categoria (0-10)")
public class DetailedScore {

    @Schema(description = "Score de performance/eficiência do código", example = "7.5")
    private double performance;

    @Schema(description = "Score de segurança (vulnerabilidades, injection, etc)", example = "8.0")
    private double security;

    @Schema(description = "Score de legibilidade e clareza do código", example = "6.5")
    private double readability;

    @Schema(description = "Score de manutenibilidade e organização", example = "7.0")
    private double maintainability;

    @Schema(description = "Score de boas práticas e padrões de design", example = "8.5")
    private double bestPractices;
}
