# AGENT.md

Guia de padrões do **ai-chat-backend** (AI Book Store) para pessoas e agentes de IA que trabalham neste módulo.
Siga estas regras em todo código novo ou alterado dentro desta pasta. Em caso de conflito, este arquivo vence.
Cada projeto do repositório tem o seu próprio `AGENT.md` e `README.md`.

> **Escopo:** este projeto é apenas o chat (agent + skills + guardrails). Ele não guarda catálogo, preços, estoque, carrinho nem pedidos. Conhecimento sobre livros e sobre a loja só pode existir nos prompts. Integrações futuras com outros projetos entram por novos ports de saída.

## 1. Visão geral

| Item | Padrão |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.x + Spring AI 2.x (OpenAI) |
| Web | Spring WebFlux, streaming via Server-Sent Events |
| Build | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Testes | JUnit 5 + AssertJ + Mockito, cobertura mínima de **90%** (JaCoCo) |
| Documentação | `README.md` é a fonte principal |

## 2. Arquitetura hexagonal (ports & adapters)

Todo módulo segue a arquitetura hexagonal. As dependências apontam **sempre para dentro**:

```mermaid
flowchart LR
    subgraph adapters_in[Adapters de entrada]
        WEB[REST / SSE]
    end
    subgraph core[Núcleo]
        direction TB
        PIN[Ports de entrada<br/>use cases]
        APP[Application services]
        DOM[Domain<br/>modelos, regras, guardrails]
        POUT[Ports de saída]
        PIN --> APP --> DOM
        APP --> POUT
    end
    subgraph adapters_out[Adapters de saída]
        AI[Spring AI / OpenAI]
        TOOLS[Tools do LLM]
        REPO[Integrações futuras<br/>com outros projetos]
        SKILL[Skills no classpath]
    end
    WEB --> PIN
    TOOLS --> PIN
    AI -. implementa .-> POUT
    AI --> TOOLS
    REPO -. implementa .-> POUT
    SKILL -. implementa .-> POUT
```

### Estrutura de pacotes

```
com.aibookstore
├── domain            # regras de negócio puras: sem Spring, sem Spring AI, sem I/O
│   ├── model
│   ├── exception
│   ├── guardrail
│   └── text
├── application
│   ├── port/in       # interfaces de use case (o que o sistema oferece)
│   ├── port/out      # interfaces do que o núcleo precisa do mundo externo
│   └── service       # implementações dos use cases
├── adapter
│   ├── in/web        # controllers, DTOs, tratamento de erros HTTP
│   └── out           # ai, skill...
└── config            # wiring de beans e @ConfigurationProperties
```

### Regras

1. `domain` não importa nada de `org.springframework`, nem de `application` ou `adapter`.
2. `application` depende apenas de `domain`. Reactor (`Flux`/`Mono`) é a única exceção permitida, para streaming.
3. Adapters dependem de ports, nunca de outros adapters nem de services concretos.
4. Services de `application` não usam anotações do Spring. O wiring fica em `config`.
5. DTOs de entrada/saída ficam no adapter. Não exponha entidades de domínio quando o contrato puder divergir.
6. Integrações com o LLM (ChatClient, advisors, tools) vivem em `adapter/out/ai`. As tools chamam **ports de entrada**.
7. Estado que o modelo não deve controlar (ex.: id do usuário ou da conversa) entra pelo `ToolContext`, nunca por parâmetro da tool.
8. Nenhum dado de livros (catálogo, preços, estoque) no código, em DTOs ou em seeds. Esse conhecimento vive apenas nos prompts.

## 3. Nomenclatura

- **Todo identificador em inglês**: classes, métodos, variáveis, pacotes, campos de JSON, propriedades de configuração e nomes de testes.
- Textos exibidos ao usuário e textos enviados ao LLM ficam em **português do Brasil**.
- Classes: `PascalCase`. Métodos e variáveis: `camelCase`. Constantes: `UPPER_SNAKE_CASE`.
- Sufixos: `*UseCase` (port de entrada), `*Repository` / `*Port` (port de saída), `*Service` (application), `*Controller`, `*Config`, `*Properties`, `*Test`.
- Toda implementação de port de saída termina em `*Adapter` (ex.: `ClasspathSkillRepositoryAdapter`).
- Tools do LLM retornam DTOs próprios ou texto, nunca entidades de domínio.
- Nomes de skills e de arquivos de prompt também são identificadores: em inglês e `kebab-case` (o conteúdo continua em português).

## 4. Prompts

- Todo prompt fica em `src/main/resources/prompts/` e é escrito **em português**.
  - `prompts/system/` → system prompts dos agentes.
  - `prompts/skills/<nome-da-skill>/SKILL.md` → skills do agente (frontmatter `name` e `description` + instruções).
- Nunca escreva prompt longo como string em Java. Carregue o arquivo via `Resource`.
- Placeholders no prompt usam `UPPER_SNAKE_CASE` (ex.: `SKILLS_CATALOG`) e são substituídos no adapter. Evite `{}` no texto, pois o Spring AI os interpreta como template.
- Exceção: descrições de `@Tool` e `@ToolParam` precisam ser constantes de anotação; ficam no código, curtas e em português.
- Uma skill nova = uma pasta nova em `prompts/skills/` (sem mudança de código).

## 5. Guardrails

- Guardrails são regras de domínio (`domain/guardrail`), puras e testáveis sem Spring.
- `InputGuardrail` bloqueia ou sanitiza a entrada; `OutputGuardrail` inspeciona a saída acumulada (inclusive em streaming).
- O `GuardrailAdvisor` (adapter) roda **antes** da memória e do modelo: entrada bloqueada não chega ao provedor nem é persistida.
- Todo guardrail novo precisa de testes com casos que bloqueiam **e** casos legítimos que passam.

## 6. Comentários

- O mínimo possível. O código deve se explicar por nomes claros e métodos pequenos.
- Proibido: comentário que repete o código, código comentado, `TODO` sem issue, Javadoc óbvio.
- Permitido apenas quando explica um **porquê** não óbvio (ex.: restrição de segurança ou de um provedor).

## 7. Testes

- JUnit 5 + AssertJ; Mockito para ports.
- Cobertura mínima de **90% de linhas e de branches**, verificada pelo JaCoCo em `mvnw verify`. O build falha abaixo disso.
- O Mockito roda como `-javaagent` no Surefire (exigência do JDK 25 para mocks inline).
- Testes unitários não chamam a OpenAI: use um `ChatModel` falso ou mocks do port.
- Controllers: `WebTestClient.bindToController(...)`, sem subir o contexto inteiro.
- Nome de teste descreve o comportamento: `shouldBlockCreditCardNumbers`, `shouldListSkillsWithoutInstructions`.
- Um teste de contexto (`@SpringBootTest`) garante que o wiring sobe.

## 8. API e Swagger

- Todo endpoint novo é anotado no controller com `@Tag`, `@Operation` e `@ApiResponse` (incluindo os erros 4xx/5xx e o `text/event-stream` quando houver SSE). As descrições ficam em português.
- A documentação do OpenAPI é gerada pelo springdoc (`/swagger-ui.html` e `/v3/api-docs`). Anotações do OpenAPI só podem aparecer em `adapter/in/web` e em `config`, nunca em `domain` ou `application`.
- O springdoc 3.x exige `swagger-annotations` 3.x; a versão está fixada no `pom.xml` porque dependências do Spring AI trazem uma 2.x que quebra a geração.
- Endpoints que expõem dados de conversa precisam constar nas limitações do README enquanto não houver autenticação.

## 9. Documentação

- O `README.md` deste módulo é a **fonte principal** de documentação. Toda mudança de comportamento, endpoint, configuração ou fluxo atualiza o README no mesmo commit.
- Use recursos visuais: diagramas **Mermaid** (`flowchart`, `sequenceDiagram`) para fluxos e arquitetura, tabelas para endpoints e configurações, imagens em `docs/images/` quando ajudarem.
- Documentação extra, se necessária, fica em `docs/` e é linkada a partir do README.

## 10. Configuração e segredos

- Segredos só por variável de ambiente (`OPENAI_API_KEY`). Nunca commite chaves nem `.env`.
- Propriedades próprias do projeto ficam sob o prefixo `bookstore.*` e são mapeadas em records `@ConfigurationProperties`.

## 11. Checklist antes de entregar

- [ ] `.\mvnw.cmd verify` passa (testes + cobertura ≥ 90%).
- [ ] Nenhuma dependência de `domain` para Spring ou adapters.
- [ ] Identificadores em inglês; prompts em português dentro de `prompts/`.
- [ ] Sem comentários desnecessários.
- [ ] Endpoints novos anotados para o Swagger.
- [ ] README atualizado, com diagrama quando o fluxo mudou.
