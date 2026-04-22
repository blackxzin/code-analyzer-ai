package com.codeanalyzer.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO padronizado para respostas de erro da API.
 *
 * Garante que todos os erros retornem um formato consistente,
 * facilitando o tratamento no frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta de erro padronizada")
public class ErrorResponse {

    @Schema(description = "Código HTTP do erro", example = "400")
    private int status;

    @Schema(description = "Tipo do erro", example = "VALIDATION_ERROR")
    private String error;

    @Schema(description = "Mensagem descritiva do erro")
    private String message;

    @Schema(description = "Caminho da requisição que gerou o erro", example = "/api/v1/analyze")
    private String path;

    @Schema(description = "Data e hora do erro")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
}
