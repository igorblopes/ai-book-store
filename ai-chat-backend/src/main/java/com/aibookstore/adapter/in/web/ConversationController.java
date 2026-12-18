package com.aibookstore.adapter.in.web;

import com.aibookstore.adapter.in.web.dto.ConversationResponse;
import com.aibookstore.application.port.in.ConversationUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/conversations")
@Tag(name = "Conversas", description = "Consulta das conversas guardadas na memória do chat")
public class ConversationController {

    private final ConversationUseCase conversationUseCase;

    public ConversationController(ConversationUseCase conversationUseCase) {
        this.conversationUseCase = conversationUseCase;
    }

    @Operation(summary = "Lista as mensagens de uma conversa",
            description = "Retorna as mensagens do usuário e do assistente, em ordem cronológica. "
                    + "Conversas bloqueadas pelos guardrails na primeira mensagem não são gravadas.")
    @ApiResponse(responseCode = "200", description = "Mensagens da conversa")
    @ApiResponse(responseCode = "404", description = "Conversa não encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{conversationId}/messages")
    public Mono<ConversationResponse> getMessages(
            @Parameter(description = "Id recebido no evento start ou na resposta do chat") @PathVariable String conversationId) {
        return Mono.fromCallable(() -> ConversationResponse.from(
                        conversationId, conversationUseCase.getMessages(conversationId)))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
