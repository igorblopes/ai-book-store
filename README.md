# 📚 AI Book Store

E-commerce de livros com inteligência artificial. Este repositório reúne os projetos da loja; cada projeto tem a sua própria pasta, o seu `README.md` e o seu `AGENT.md`.

## Projetos

| Projeto | O que faz | Documentação |
|---|---|---|
| [`ai-chat-backend`](ai-chat-backend) | Backend de chat com IA: o assistente **Livreiro** conversa com o cliente em streaming (SSE), usa skills sob demanda e é protegido por guardrails de prompt | [README do ai-chat-backend](ai-chat-backend/README.md) |

### ai-chat-backend

Backend em Java 25 com Spring Boot 4 e Spring AI, usando a API da OpenAI.

- **Escopo:** apenas o chat (agent, skills e guardrails). Não guarda catálogo, preços, estoque, carrinho nem pedidos; o assistente só indica livros que venham de tools e, sem elas, diz que não pode ajudar no momento.
- **API:** chat com resposta completa ou em streaming, listagem de skills e consulta das conversas guardadas na memória. A raiz (`http://localhost:8080`) abre o Swagger UI.
- **Memória:** as conversas ficam na RAM da aplicação e se perdem ao reiniciar.
- **Arquitetura e padrões:** hexagonal, testes com JUnit e cobertura mínima de 90% verificada no build, identificadores em inglês e prompts em português.

#### Para rodar

Pré-requisito: JDK 25 e uma chave da OpenAI.

```powershell
cd ai-chat-backend
Copy-Item .env.example .env
.\mvnw.cmd spring-boot:run
```

Preencha `OPENAI_API_KEY` no `.env` antes de subir. O passo a passo completo, a arquitetura com diagramas, a API e as limitações estão no [README do ai-chat-backend](ai-chat-backend/README.md); as regras de contribuição estão no [AGENT.md](ai-chat-backend/AGENT.md).

## Estrutura do repositório

```
ai-book-store/
├── README.md              este arquivo
└── ai-chat-backend/       backend de chat com IA (README.md e AGENT.md próprios)
```

Novos projetos entram como pastas irmãs de `ai-chat-backend`, cada uma com o seu `README.md` e o seu `AGENT.md`.
