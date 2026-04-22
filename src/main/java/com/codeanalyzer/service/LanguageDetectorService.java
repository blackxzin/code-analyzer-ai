package com.codeanalyzer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Serviço de detecção automática de linguagem de programação.
 *
 * Utiliza heurísticas baseadas em palavras-chave, sintaxe e padrões
 * característicos de cada linguagem para identificar o código recebido.
 *
 * Suporta as linguagens mais populares: Java, Python, JavaScript,
 * TypeScript, C#, C/C++, Go, Rust, PHP, Ruby, Kotlin, Swift e SQL.
 */
@Slf4j
@Service
public class LanguageDetectorService {

    /**
     * Mapa de padrões regex para detecção de linguagem.
     * Cada entrada associa uma linguagem a um conjunto de padrões característicos.
     * A ordem de verificação importa: linguagens mais específicas primeiro.
     */
    private static final Map<String, Pattern[]> LANGUAGE_PATTERNS = Map.ofEntries(
            // TypeScript: verificado antes de JavaScript por ser mais específico
            Map.entry("typescript", new Pattern[]{
                    Pattern.compile(":\\s*(string|number|boolean|any|void)\\b"),
                    Pattern.compile("interface\\s+\\w+\\s*\\{"),
                    Pattern.compile("type\\s+\\w+\\s*="),
                    Pattern.compile("import\\s+.*from\\s+['\"]"),
                    Pattern.compile("<\\w+>") // generics em TS
            }),

            // Java: palavras-chave específicas
            Map.entry("java", new Pattern[]{
                    Pattern.compile("\\bpublic\\s+class\\s+\\w+"),
                    Pattern.compile("\\bSystem\\.out\\.print"),
                    Pattern.compile("\\bpublic\\s+static\\s+void\\s+main"),
                    Pattern.compile("\\bimport\\s+java\\."),
                    Pattern.compile("@(Override|Autowired|Component|Service|Repository|Controller|Bean)"),
                    Pattern.compile("\\bpackage\\s+[a-z]+(\\.[a-z]+)*;")
            }),

            // Kotlin
            Map.entry("kotlin", new Pattern[]{
                    Pattern.compile("\\bfun\\s+\\w+\\s*\\("),
                    Pattern.compile("\\bval\\s+\\w+\\s*[=:]"),
                    Pattern.compile("\\bvar\\s+\\w+\\s*[=:]"),
                    Pattern.compile("\\bdata\\s+class\\s+"),
                    Pattern.compile("\\bprintln\\s*\\(")
            }),

            // Python: indentação e palavras-chave
            Map.entry("python", new Pattern[]{
                    Pattern.compile("\\bdef\\s+\\w+\\s*\\("),
                    Pattern.compile("\\bimport\\s+\\w+"),
                    Pattern.compile("\\bfrom\\s+\\w+\\s+import"),
                    Pattern.compile("\\bprint\\s*\\("),
                    Pattern.compile("\\bif\\s+__name__\\s*=="),
                    Pattern.compile(":\\s*$", Pattern.MULTILINE)
            }),

            // JavaScript
            Map.entry("javascript", new Pattern[]{
                    Pattern.compile("\\bfunction\\s+\\w+\\s*\\("),
                    Pattern.compile("\\bconst\\s+\\w+\\s*="),
                    Pattern.compile("\\blet\\s+\\w+\\s*="),
                    Pattern.compile("\\bconsole\\.(log|error|warn)\\s*\\("),
                    Pattern.compile("=>\\s*\\{"),
                    Pattern.compile("\\brequire\\s*\\(['\"]"),
                    Pattern.compile("\\bmodule\\.exports")
            }),

            // C#
            Map.entry("csharp", new Pattern[]{
                    Pattern.compile("\\busing\\s+System"),
                    Pattern.compile("\\bnamespace\\s+\\w+"),
                    Pattern.compile("\\bConsole\\.(WriteLine|ReadLine)"),
                    Pattern.compile("\\basync\\s+Task"),
                    Pattern.compile("\\bvar\\s+\\w+\\s*=\\s*new\\s+")
            }),

            // C/C++
            Map.entry("c_cpp", new Pattern[]{
                    Pattern.compile("#include\\s*[<\"]"),
                    Pattern.compile("\\bint\\s+main\\s*\\("),
                    Pattern.compile("\\bprintf\\s*\\("),
                    Pattern.compile("\\bstd::\\w+"),
                    Pattern.compile("\\bcout\\s*<<"),
                    Pattern.compile("\\bmalloc\\s*\\(")
            }),

            // Go
            Map.entry("go", new Pattern[]{
                    Pattern.compile("\\bpackage\\s+main"),
                    Pattern.compile("\\bfunc\\s+\\w+\\s*\\("),
                    Pattern.compile("\\bfmt\\.Print"),
                    Pattern.compile("\\b:=\\s*"),
                    Pattern.compile("\\bgo\\s+func"),
                    Pattern.compile("\\bchan\\s+")
            }),

            // Rust
            Map.entry("rust", new Pattern[]{
                    Pattern.compile("\\bfn\\s+\\w+\\s*\\("),
                    Pattern.compile("\\blet\\s+mut\\s+"),
                    Pattern.compile("\\bprintln!\\s*\\("),
                    Pattern.compile("\\bimpl\\s+\\w+"),
                    Pattern.compile("\\b->\\s*(\\w+|\\()"),
                    Pattern.compile("\\buse\\s+std::")
            }),

            // PHP
            Map.entry("php", new Pattern[]{
                    Pattern.compile("<\\?php"),
                    Pattern.compile("\\$\\w+\\s*="),
                    Pattern.compile("\\becho\\s+"),
                    Pattern.compile("\\bfunction\\s+\\w+\\s*\\(\\$"),
                    Pattern.compile("->\\w+\\s*\\(")
            }),

            // Ruby
            Map.entry("ruby", new Pattern[]{
                    Pattern.compile("\\bdef\\s+\\w+"),
                    Pattern.compile("\\bputs\\s+"),
                    Pattern.compile("\\bend\\b"),
                    Pattern.compile("\\bclass\\s+\\w+\\s*<"),
                    Pattern.compile("\\brequire\\s+['\"]"),
                    Pattern.compile("\\battr_(accessor|reader|writer)")
            }),

            // Swift
            Map.entry("swift", new Pattern[]{
                    Pattern.compile("\\bfunc\\s+\\w+\\s*\\("),
                    Pattern.compile("\\bvar\\s+\\w+\\s*:\\s*\\w+"),
                    Pattern.compile("\\blet\\s+\\w+\\s*:\\s*\\w+"),
                    Pattern.compile("\\bprint\\s*\\("),
                    Pattern.compile("\\bguard\\s+let"),
                    Pattern.compile("\\bimport\\s+Foundation")
            }),

            // SQL
            Map.entry("sql", new Pattern[]{
                    Pattern.compile("\\bSELECT\\b.*\\bFROM\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\bCREATE\\s+TABLE\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\bINSERT\\s+INTO\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\bWHERE\\b.*\\bAND\\b", Pattern.CASE_INSENSITIVE),
                    Pattern.compile("\\bJOIN\\b.*\\bON\\b", Pattern.CASE_INSENSITIVE)
            })
    );

    /**
     * Detecta a linguagem de programação a partir do código-fonte.
     *
     * Percorre todos os padrões conhecidos e retorna a linguagem
     * com maior número de correspondências. Em caso de empate,
     * a primeira encontrada é retornada.
     *
     * @param code código-fonte a ser analisado
     * @return nome da linguagem detectada ou "unknown"
     */
    public String detect(String code) {
        if (code == null || code.isBlank()) {
            return "unknown";
        }

        String bestMatch = "unknown";
        int bestScore = 0;

        for (Map.Entry<String, Pattern[]> entry : LANGUAGE_PATTERNS.entrySet()) {
            int score = 0;
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(code).find()) {
                    score++;
                }
            }

            if (score > bestScore) {
                bestScore = score;
                bestMatch = entry.getKey();
            }
        }

        // Precisa de pelo menos 2 matches para ter confiança na detecção
        if (bestScore < 2) {
            log.warn("Detecção de linguagem com baixa confiança (score={}). Resultado: {}", bestScore, bestMatch);
            if (bestScore == 0) {
                return "unknown";
            }
        }

        log.info("Linguagem detectada: {} (score de confiança: {}/{})",
                bestMatch, bestScore, LANGUAGE_PATTERNS.get(bestMatch).length);

        return bestMatch;
    }
}
