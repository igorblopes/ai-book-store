package com.aibookstore.adapter.in.web;

import com.aibookstore.adapter.in.web.dto.ChatReply;
import com.aibookstore.adapter.in.web.dto.ChatRequest;
import com.aibookstore.adapter.in.web.dto.StreamChunk;
import com.aibookstore.application.port.in.ChatUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "Conversa com o Livreiro, o assistente de IA da livraria")
public class ChatController {

    static final String START_EVENT = "start";
    static final String TOKEN_EVENT = "token";
    static final String DONE_EVENT = "done";
    static final String ERROR_EVENT = "error";
    static final String GENERATION_ERROR_MESSAGE = "Não foi possível gerar a resposta agora. Tente novamente.";

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatUseCase chatUseCase;

    public ChatController(ChatUseCase chatUseCase) {
        this.chatUseCase = chatUseCase;
    }

    @Operation(summary = "Envia uma mensagem e recebe a resposta completa",
            description = "Se conversationId for omitido, uma nova conversa é criada e o id vem na resposta.")
    @ApiResponse(responseCode = "200", description = "Resposta do assistente")
    @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Falha ao gerar a resposta no provedor de IA", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public Mono<ChatReply> chat(@Valid @RequestBody ChatRequest request) {
        String conversationId = request.conversationIdOrNew();
        return chatUseCase.reply(conversationId, request.message())
                .map(answer -> new ChatReply(conversationId, answer))
                .onErrorMap(error -> {
                    log.error("Chat reply failed for conversation {}", conversationId, error);
                    return new ResponseStatusException(HttpStatus.BAD_GATEWAY, GENERATION_ERROR_MESSAGE, error);
                });
    }

    @Operation(summary = "Envia uma mensagem e recebe a resposta em streaming (Server-Sent Events)",
            description = """
                    Eventos emitidos, todos com data `{conversationId, text}`:
                    `start` (traz o conversationId), `token` (pedaço do texto), `done` (fim) e `error` (falha na geração).
                    Entradas bloqueadas pelos guardrails retornam a recusa como um evento `token`.""")
    @ApiResponse(responseCode = "200", description = "Fluxo de eventos SSE",
            content = @Content(mediaType = MediaType.TEXT_EVENT_STREAM_VALUE, schema = @Schema(implementation = StreamChunk.class)))
    @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamChunk>> stream(@Valid @RequestBody ChatRequest request) {
        String conversationId = request.conversationIdOrNew();
        Flux<ServerSentEvent<StreamChunk>> tokens = chatUseCase.streamReply(conversationId, request.message())
                .filter(token -> !token.isEmpty())
                .map(token -> event(TOKEN_EVENT, conversationId, token));

        return Flux.concat(
                        Flux.just(event(START_EVENT, conversationId, "")),
                        tokens,
                        Flux.just(event(DONE_EVENT, conversationId, "")))
                .onErrorResume(error -> {
                    log.error("Chat stream failed for conversation {}", conversationId, error);
                    return Flux.just(event(ERROR_EVENT, conversationId, GENERATION_ERROR_MESSAGE));
                });
    }

    private static ServerSentEvent<StreamChunk> event(String type, String conversationId, String text) {
        return ServerSentEvent.<StreamChunk>builder()
                .event(type)
                .data(new StreamChunk(conversationId, text))
                .build();
    }
}
