package com.codeanalyzer.exception;

/**
 * Exceção lançada quando o serviço de IA (Ollama) não está disponível
 * ou retorna um erro inesperado.
 */
public class AiServiceException extends RuntimeException {

    public AiServiceException(String message) {
        super(message);
    }

    public AiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
