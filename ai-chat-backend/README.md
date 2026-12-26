# 📚 AI Book Store · AI Chat Backend

Backend de chat com IA do e-commerce AI Book Store. Expõe o assistente **Livreiro**, um agente conversacional com skills e guardrails.

Este projeto é **apenas o chat**: não guarda catálogo, preços, estoque, carrinho nem pedidos. O único conhecimento sobre livros e sobre a loja está nos prompts. Catálogo e carrinho ficarão em outro projeto.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F)
![Spring AI](https://img.shields.io/badge/Spring%20AI-2.1.1-6DB33F)
![OpenAI](https://img.shields.io/badge/LLM-OpenAI-412991)
![Coverage](https://img.shields.io/badge/cobertura%20m%C3%ADnima-90%25-brightgreen)

> Padrões de código e de contribuição: [AGENT.md](AGENT.md).

## Sumário

- [Como rodar](#como-rodar)
- [Arquitetura hexagonal](#arquitetura-hexagonal)
- [Fluxo de uma mensagem no chat](#fluxo-de-uma-mensagem-no-chat)
- [Agent e skills](#agent-e-skills)
- [Guardrails](#guardrails)
- [API](#api)
- [Configuração](#configuração)
- [Testes e cobertura](#testes-e-cobertura)
- [Estado atual do projeto](#estado-atual-do-projeto)
- [Lembretes para o futuro](#lembretes-para-o-futuro)

## Como rodar

**Pré-requisito:** JDK 25 (ex.: Eclipse Temurin 25). O Maven vem pelo wrapper.

```powershell
Copy-Item .env.example .env
```

Edite o `.env` e preencha `OPENAI_API_KEY`. Depois:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação lê o `.env` da pasta onde é executada (`spring.config.import: optional:file:.env[.properties]`), então rode os comandos dentro de `ai-chat-backend`. Variáveis de ambiente do sistema têm prioridade sobre o `.env`. O `.env` está no `.gitignore` e nunca deve ser commitado; o `.env.example` é o modelo versionado.

Teste rápido do streaming:

```powershell
curl.exe -N -X POST http://localhost:8080/api/chat/stream -H "Content-Type: application/json" -d '{\"message\":\"Me indica um livro de misterio\"}'
```

## Arquitetura hexagonal

O núcleo (domínio + aplicação) não conhece Spring, OpenAI nem HTTP. Tudo que é externo entra ou sai por **ports**, implementados por **adapters**. A tool do LLM (`loadSkill`) vive dentro do adapter de IA, mas só fala com o núcleo pelo port de entrada `SkillUseCase`.

```mermaid
flowchart LR
    classDef in fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef core fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef out fill:#dcfce7,stroke:#16a34a,color:#14532d

    subgraph IN[Adapters de entrada]
        CC[ChatController<br/>SSE + JSON]:::in
        SC[SkillController]:::in
        VC[ConversationController]:::in
    end

    subgraph CORE[Núcleo]
        UC[Ports de entrada<br/>ChatUseCase · SkillUseCase<br/>ConversationUseCase]:::core
        SV[Services<br/>ChatService · SkillService<br/>ConversationService]:::core
        DM[Domain<br/>Skill · ConversationMessage · Guardrails]:::core
        PO[Ports de saída<br/>ChatAssistantPort · SkillRepository<br/>ConversationRepository]:::core
    end

    subgraph OUT[Adapters de saída]
        AI[SpringAiChatAssistantAdapter<br/>ChatClient + Advisors]:::out
        T[SkillTools<br/>loadSkill]:::out
        SK[ClasspathSkillRepositoryAdapter<br/>prompts/skills]:::out
        CV[SessionConversationRepositoryAdapter<br/>Session Memory]:::out
        OAI[(OpenAI)]:::out
    end

    CC & SC & VC --> UC --> SV --> DM
    SV --> PO
    T --> UC
    AI -. implementa .-> PO
    SK -. implementa .-> PO
    CV -. implementa .-> PO
    AI --> OAI
    AI -- tool calling --> T
```

```
src/main/java/com/aibookstore
├── domain               Skill, guardrails e normalização de texto (Java puro)
├── application
│   ├── port/in          ChatUseCase, SkillUseCase, ConversationUseCase
│   ├── port/out         ChatAssistantPort, SkillRepository, ConversationRepository
│   └── service          ChatService, SkillService, ConversationService
├── adapter
│   ├── in/web           ChatController, SkillController, ConversationController, DTOs, ApiExceptionHandler
│   └── out              ai (Spring AI, SkillTools, GuardrailAdvisor), skill (leitura dos SKILL.md), memory (consulta das conversas)
└── config               wiring dos beans e @ConfigurationProperties

src/main/resources/prompts
├── system/bookstore-assistant.md   system prompt do agente (Livreiro)
└── skills/<nome>/SKILL.md
```

## Fluxo de uma mensagem no chat

```mermaid
sequenceDiagram
    autonumber
    actor U as Cliente
    participant C as ChatController
    participant S as ChatService
    participant A as SpringAiChatAssistantAdapter
    participant G as GuardrailAdvisor
    participant M as Session Memory (RAM)
    participant L as OpenAI
    participant T as SkillTools

    U->>C: POST /api/chat/stream { message }
    C-->>U: event: start (conversationId)
    C->>S: streamReply(conversationId, message)
    S->>A: stream(...)
    A->>G: prompt + conversationId
    alt entrada bloqueada
        G-->>U: event: token (mensagem de recusa)
    else entrada permitida ou mascarada
        G->>M: histórico da conversa
        M->>L: prompt completo
        opt pedido corresponde a uma skill
            L->>T: loadSkill(nome)
            T-->>L: instruções da skill
        end
        L-->>G: tokens em streaming
        G-->>U: event: token (corta se vazar o system prompt)
    end
    C-->>U: event: done
```

## Agent e skills

O agente é um `ChatClient` do Spring AI com system prompt, a tool `loadSkill` e os advisors de guardrail, de memória e de log.

**Memória:** usa a Session API do Spring AI (`SessionService` com `InMemorySessionRepository`), uma sessão por `conversationId`. Só as últimas `bookstore.ai.memory-window` mensagens voltam ao modelo. As sessões vivem apenas na RAM da aplicação.

**Skills** seguem o formato Agent Skills: cada pasta em `prompts/skills/` tem um `SKILL.md` com `name` e `description` no frontmatter e as instruções em markdown. Só nome e descrição vão para o system prompt; o corpo entra no contexto quando o modelo chama `loadSkill` (*progressive disclosure*).

```mermaid
flowchart LR
    A[Startup] --> B[ClasspathSkillRepositoryAdapter<br/>lê prompts/skills/*/SKILL.md]
    B --> C[SystemPromptFactory<br/>injeta nome + descrição]
    C --> D[System prompt]
    E[Pedido do cliente] --> F{Combina com<br/>uma skill?}
    F -- sim --> G[loadSkill nome] --> H[Instruções completas<br/>entram no contexto]
    F -- não --> I[Responde direto]
```

| Skill | Quando é usada |
|---|---|
| `book-recommendation` | recomendar livros por gosto, ocasião ou perfil de leitura, só com livros retornados por tools |
| `order-support` | políticas de frete, prazos, trocas e devoluções |
| `reading-guide` | contexto e temas de um livro citado pelo cliente, sem spoilers |

### Regra de ouro dos livros

O agente só indica, recomenda ou cita como disponível um livro que tenha sido **retornado por uma tool** na conversa. Se nenhuma tool atender ao pedido, ele responde que no momento não pode ajudar com o que foi solicitado, sem sugerir títulos. A regra está no system prompt (`prompts/system/bookstore-assistant.md`) e é reforçada nas skills, que nunca a ampliam.

Para criar uma skill nova basta adicionar uma pasta com `SKILL.md`, sem mudar código.

## Guardrails

Regras de domínio (`domain/guardrail`) executadas pelo `GuardrailAdvisor`, que roda **antes** da memória e do modelo.

```mermaid
flowchart TD
    IN[Mensagem do cliente] --> L{MaxLength}
    L -- vazia ou longa --> X[Recusa]
    L -- ok --> P{PromptInjection}
    P -- injection --> X
    P -- ok --> D{SensitiveData}
    D -- cartão --> X
    D -- CPF / e-mail --> MASK[Mascara] --> B
    D -- ok --> B{BlockedTerms}
    B -- termo proibido --> X
    B -- ok --> LLM[Memória + OpenAI]
    LLM --> O{SystemPromptLeak<br/>canary token}
    O -- vazou --> CUT[Corta a resposta]
    O -- ok --> OUT[Resposta ao cliente]
    X --> OUT
```

| Guardrail | Tipo | Ação |
|---|---|---|
| `MaxLengthGuardrail` | entrada | bloqueia mensagem vazia ou acima de `max-input-chars` |
| `PromptInjectionGuardrail` | entrada | bloqueia padrões de injection e jailbreak (PT/EN) |
| `SensitiveDataGuardrail` | entrada | bloqueia número de cartão (Luhn); mascara CPF e e-mail |
| `BlockedTermsGuardrail` | entrada | bloqueia termos configuráveis |
| `SystemPromptLeakGuardrail` | saída | interrompe a resposta, inclusive no streaming, se o canary token vazar |

Uma entrada bloqueada não chega à OpenAI nem é gravada na memória.

## API

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/chat/stream` | chat em streaming (SSE) |
| POST | `/api/chat` | chat com resposta completa (JSON) |
| GET | `/api/skills` | skills disponíveis |
| GET | `/api/conversations/{conversationId}/messages` | mensagens guardadas na memória de uma conversa (404 se não existir) |
| GET | `/` | redireciona para o Swagger UI |
| GET | `/swagger-ui.html` | documentação interativa (Swagger UI) |
| GET | `/v3/api-docs` | especificação OpenAPI em JSON |
| GET | `/actuator/health` | health check |

### Swagger

A documentação interativa abre direto em `http://localhost:8080` (a raiz redireciona para `/swagger-ui.html`) e a especificação em `/v3/api-docs`, gerada pelo springdoc a partir das anotações dos controllers (inclui o fluxo SSE do `/api/chat/stream`).

### Consultar uma conversa

```powershell
curl.exe http://localhost:8080/api/conversations/<conversationId>/messages
```

```json
{
  "conversationId": "c-1",
  "messages": [
    { "role": "USER", "text": "Olá", "timestamp": "2026-12-18T00:00:00Z" },
    { "role": "ASSISTANT", "text": "Olá! Como posso ajudar?", "timestamp": "2026-12-18T00:00:01Z" }
  ]
}
```

Só mensagens do usuário e do assistente são devolvidas (sem system prompt nem resultados de tools). O texto do usuário aparece já sanitizado pelos guardrails (CPF e e-mail mascarados). Conversas cuja primeira mensagem foi bloqueada não são gravadas e retornam 404.

### Chat

Corpo da requisição:

```json
{ "conversationId": "opcional, reutilize o recebido no evento start", "message": "Me indica um romance brasileiro" }
```

Eventos SSE de `/api/chat/stream`, todos com payload `{ "conversationId": "...", "text": "..." }`:

| Evento | Quando |
|---|---|
| `start` | início; traz o `conversationId` |
| `token` | cada pedaço de texto gerado |
| `done` | fim da resposta |
| `error` | falha na geração |

## Configuração

| Propriedade | Variável | Padrão |
|---|---|---|
| `spring.ai.openai.api-key` | `OPENAI_API_KEY` | (obrigatória para o chat; vazia no `.env.example`) |
| `spring.ai.openai.chat.model` | `OPENAI_MODEL` | `gpt-6-luna` |
| `spring.ai.openai.chat.reasoning-effort` | | `none` (exigido pelo `gpt-6-luna` para usar tools no Chat Completions) |
| `bookstore.ai.system-prompt` | | `classpath:prompts/system/bookstore-assistant.md` |
| `bookstore.ai.skills-location` | | `classpath*:prompts/skills/*/SKILL.md` |
| `bookstore.ai.memory-window` | | `20` (mensagens enviadas de volta ao modelo) |
| `bookstore.guardrails.enabled` | | `true` |
| `bookstore.guardrails.max-input-chars` | | `2000` |
| `bookstore.guardrails.canary-token` | `GUARDRAIL_CANARY` | defina um valor aleatório por ambiente |
| `bookstore.guardrails.blocked-terms` | | `[]` |
| `server.port` | `PORT` | `8080` |

## Testes e cobertura

```powershell
.\mvnw.cmd verify
```

- JUnit 5 + AssertJ + Mockito (carregado como `-javaagent`). Nenhum teste chama a OpenAI: o modelo é substituído por um `FakeChatModel`.
- O JaCoCo **falha o build** se a cobertura de linhas ou de branches ficar abaixo de 90%.
- Relatório HTML: `target/site/jacoco/index.html`.

## Estado atual do projeto

Situação em 17/12/2026: escopo reduzido a chat, agent e skills, e projeto auditado contra o [AGENT.md](AGENT.md).

### Conformidade com o AGENT.md

| Regra | Situação |
|---|---|
| Arquitetura hexagonal, `domain` e `application` sem Spring | ✅ verificado por busca de imports |
| Adapters só dependem de ports | ✅ nenhum import entre adapters |
| Implementações de port de saída com sufixo `*Adapter` | ✅ |
| Controllers retornam DTOs, não entidades | ✅ `ChatReply`, `StreamChunk`, `SkillResponse` |
| Identificadores em inglês (incl. nomes de skills e de arquivos de prompt) | ✅ |
| Prompts em português, em `src/main/resources/prompts/` | ✅ exceto descrições de `@Tool`, que o Java exige como constantes |
| Nenhum dado de livros fora dos prompts | ✅ |
| Comentários mínimos | ✅ nenhum comentário no código |
| JUnit + cobertura ≥ 90% (linhas e branches) | ✅ 83 testes, 99,7% de linhas, 92,1% de branches |
| README como fonte principal, com diagramas | ✅ |

```mermaid
pie showData
    title Testes por camada (83)
    "Domain" : 27
    "Application" : 5
    "Adapters de entrada (web)" : 11
    "Adapters de saída (IA, skills e memória)" : 29
    "Integração (contexto, memória e OpenAPI)" : 11
```

### O que já funciona

- Chat com o Livreiro em streaming (SSE) e em resposta completa, com memória por conversa (Session Memory em RAM, janela configurável).
- 3 skills carregadas sob demanda pela tool `loadSkill`.
- Consulta das conversas da memória por `conversationId` e documentação Swagger/OpenAPI.
- 5 guardrails de entrada e saída, incluindo corte do streaming em caso de vazamento do system prompt.

### Limitações conhecidas

| Item | Impacto |
|---|---|
| Ainda não testado com uma chave real da OpenAI | os testes usam `FakeChatModel`; validar o uso de skills com o modelo real |
| Sem tools de catálogo, preços, estoque ou pedidos | o agente só indica livros retornados por tools; hoje a única tool é `loadSkill`, então ele não recomenda nenhum livro e responde que no momento não pode ajudar com o pedido |
| Memória da conversa só em RAM | o histórico se perde ao reiniciar e as sessões não expiram sozinhas |
| Duas requisições simultâneas na mesma conversa não são serializadas | a Session API pede que a aplicação evite chamadas concorrentes na mesma sessão |
| Sem autenticação nem rate limiting | qualquer cliente pode abrir conversas, e quem souber um `conversationId` consegue ler as mensagens dessa conversa |

## Lembretes para o futuro

- **Persistência da memória em banco, para auditoria:** hoje as conversas ficam só na RAM. Quando for necessário auditar conversas, trocar o `InMemorySessionRepository` (em `config/SessionMemoryConfig`) por um repositório JDBC. A Session API do Spring AI já oferece o starter `spring-ai-starter-model-session-jdbc` (tabelas próprias, TTL configurável em `spring.ai.session.time-to-live`). Ao fazer isso, definir também retenção dos dados e mascaramento de dados pessoais (LGPD).
