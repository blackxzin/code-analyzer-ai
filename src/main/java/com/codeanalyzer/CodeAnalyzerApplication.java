package com.codeanalyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação Code Analyzer AI.
 *
 * Sistema inteligente de análise de código que utiliza IA (Ollama)
 * para detectar problemas, sugerir melhorias e gerar scores detalhados.
 *
 * @author Code Analyzer AI Team
 * @version 1.0.0
 */
@SpringBootApplication
public class CodeAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeAnalyzerApplication.class, args);
    }
}
