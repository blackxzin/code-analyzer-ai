package com.codeanalyzer.model.ollama;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de resposta da API do Ollama.
 *
 * Modela o corpo da resposta do endpoint POST /api/generate,
 * incluindo o texto gerado e metadados de execução.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OllamaResponse {

    /** Texto gerado pelo modelo */
    private String response;

    /** Nome do modelo utilizado */
    private String model;

    /** Indica se a geração foi concluída */
    private boolean done;

    /** Tempo total de processamento em nanosegundos */
    @JsonProperty("total_duration")
    private Long totalDuration;

    /** Número de tokens gerados na resposta */
    @JsonProperty("eval_count")
    private Integer evalCount;

    /** Tempo de avaliação em nanosegundos */
    @JsonProperty("eval_duration")
    private Long evalDuration;
}
