# 🤖 Code Analyzer AI

Sistema inteligente de análise de código que utiliza **IA local (Ollama)** para detectar problemas, sugerir melhorias e gerar scores detalhados de qualidade.

## 📋 Funcionalidades

- **Análise inteligente de código** via IA (Ollama)
- **Detecção automática** de 13+ linguagens de programação
- **Score detalhado** (performance, segurança, legibilidade, manutenibilidade, boas práticas)
- **Identificação de problemas** com severidade e sugestões de correção
- **Sugestões de melhoria** com código comparativo
- **Streaming** de resposta via SSE (Server-Sent Events)
- **API REST** documentada com Swagger/OpenAPI
- **Tratamento robusto** de erros

## 🏗️ Arquitetura

```
src/main/java/com/codeanalyzer/
├── CodeAnalyzerApplication.java    # Entry point
├── config/
│   ├── WebClientConfig.java        # Configuração do WebClient (Ollama)
│   └── OpenApiConfig.java          # Configuração do Swagger
├── controller/
│   ├── AnalyzeController.java      # Endpoints REST
│   └── GlobalExceptionHandler.java # Tratamento global de erros
├── exception/
│   ├── AiServiceException.java     # Exceção do serviço de IA
│   └── AiResponseParsingException.java
├── model/
│   ├── request/
│   │   └── AnalyzeRequest.java     # DTO de entrada
│   ├── response/
│   │   ├── AnalysisResponse.java   # DTO de saída principal
│   │   ├── DetailedScore.java      # Score detalhado
│   │   ├── CodeProblem.java        # Problema encontrado
│   │   ├── CodeImprovement.java    # Melhoria sugerida
│   │   └── ErrorResponse.java     # Erro padronizado
│   └── ollama/
│       ├── OllamaRequest.java      # Request para Ollama
│       └── OllamaResponse.java     # Response do Ollama
└── service/
    ├── CodeAnalyzerService.java     # Serviço principal de análise
    ├── OllamaService.java          # Integração com Ollama
    └── LanguageDetectorService.java # Detector de linguagem
```

## 🚀 Como Executar

### Pré-requisitos

1. **Java 17+** instalado
2. **Maven 3.8+** instalado
3. **Ollama** instalado e rodando

### 1. Instalar o Ollama

```bash
# Windows (via PowerShell)
winget install Ollama.Ollama

# Linux
curl -fsSL https://ollama.com/install.sh | sh

# macOS
brew install ollama
```

### 2. Baixar um modelo de código

```bash
# CodeLlama (recomendado para análise de código)
ollama pull codellama

# OU Llama 3 (mais genérico, mas também funciona)
ollama pull llama3
```

### 3. Iniciar o Ollama

```bash
ollama serve
```

### 4. Rodar o projeto

```bash
cd code-analyzer-ai
mvn spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

## 📡 Endpoints da API

| Método | Endpoint                | Descrição                          |
|--------|-------------------------|------------------------------------|
| POST   | `/api/v1/analyze`       | Análise completa de código         |
| POST   | `/api/v1/analyze/stream`| Análise com streaming (SSE)        |
| POST   | `/api/v1/detect-language`| Detectar linguagem do código      |
| GET    | `/api/v1/health`        | Health check do serviço            |

### Swagger UI
Acesse: `http://localhost:8080/swagger-ui.html`

## 📝 Exemplo de Uso

### Requisição

```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Main {\n    public static void main(String[] args) {\n        String password = \"12345\";\n        System.out.println(password);\n    }\n}",
    "context": "Sistema de autenticação"
  }'
```

### Resposta

```json
{
  "analysisId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "language": "java",
  "overallScore": 3.5,
  "detailedScore": {
    "performance": 6.0,
    "security": 1.0,
    "readability": 5.0,
    "maintainability": 4.0,
    "bestPractices": 2.5
  },
  "problems": [
    {
      "type": "SECURITY",
      "severity": "CRITICAL",
      "description": "Senha hardcoded no código-fonte",
      "line": 3,
      "suggestion": "Use variáveis de ambiente ou um serviço de secrets"
    }
  ],
  "improvements": [
    {
      "category": "SECURITY",
      "priority": "HIGH",
      "description": "Nunca armazene senhas em texto puro no código",
      "currentCode": "String password = \"12345\";",
      "suggestedCode": "String password = System.getenv(\"APP_PASSWORD\");",
      "impact": "Elimina vulnerabilidade crítica de exposição de credenciais"
    }
  ],
  "summary": "Código com vulnerabilidade crítica de segurança...",
  "linesAnalyzed": 6,
  "ai_model": "codellama",
  "processing_time_ms": 4523,
  "analyzedAt": "2026-04-22T19:10:00"
}
```

## ⚙️ Configuração

Edite `src/main/resources/application.yml`:

```yaml
ollama:
  base-url: http://localhost:11434   # URL do Ollama
  model: codellama                    # Modelo a utilizar
  temperature: 0.3                    # Criatividade (0-1)
  max-tokens: 4096                    # Máximo de tokens na resposta
  timeout:
    connect: 10                       # Timeout de conexão (s)
    read: 120                         # Timeout de leitura (s)
```

## 🛠️ Tecnologias

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring WebFlux** (WebClient + Streaming)
- **Spring Validation** (Bean Validation)
- **SpringDoc OpenAPI** (Swagger UI)
- **Spring Actuator** (Monitoramento)
- **Lombok** (Redução de boilerplate)
- **Ollama** (IA Local)

## 📄 Licença

MIT License
