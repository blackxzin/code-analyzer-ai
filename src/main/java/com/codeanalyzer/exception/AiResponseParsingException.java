package com.codeanalyzer.exception;

/**
 * Exceção lançada quando a resposta da IA não pode ser parseada
 * para o formato JSON esperado.
 */
public class AiResponseParsingException extends RuntimeException {

    public AiResponseParsingException(String message) {
        super(message);
    }

    public AiResponseParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
