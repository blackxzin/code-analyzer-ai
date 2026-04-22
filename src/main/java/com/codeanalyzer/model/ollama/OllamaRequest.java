package com.codeanalyzer.model.ollama;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO de requisição para a API do Ollama.
 *
 * Modela o corpo da requisição POST /api/generate do Ollama,
 * incluindo modelo, prompt e opções de geração.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OllamaRequest {

    /** Nome do modelo a ser utilizado (ex: codellama, llama3) */
    private String model;

    /** Prompt completo a ser enviado para o modelo */
    private String prompt;

    /** Se false, retorna a resposta completa de uma vez (sem streaming) */
    private boolean stream;

    /** Formato da resposta esperada (ex: "json") */
    private String format;

    /** Opções adicionais de geração (temperatura, max_tokens, etc) */
    private Map<String, Object> options;
}
