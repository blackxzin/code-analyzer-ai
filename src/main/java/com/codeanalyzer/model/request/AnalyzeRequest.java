package com.codeanalyzer.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de requisição para análise de código.
 *
 * Contém o código-fonte a ser analisado e opcionalmente a linguagem.
 * Se a linguagem não for informada, será detectada automaticamente.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requisição para análise de código")
public class AnalyzeRequest {

    @NotBlank(message = "O código-fonte não pode estar vazio")
    @Size(min = 10, max = 50000, message = "O código deve ter entre 10 e 50.000 caracteres")
    @Schema(
            description = "Código-fonte a ser analisado",
            example = "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello World\");\n    }\n}",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String code;

    @Schema(
            description = "Linguagem de programação (opcional - será detectada automaticamente se não informada)",
            example = "java"
    )
    private String language;

    @Schema(
            description = "Contexto adicional sobre o código (opcional)",
            example = "Este é um microserviço de autenticação"
    )
    private String context;
}
