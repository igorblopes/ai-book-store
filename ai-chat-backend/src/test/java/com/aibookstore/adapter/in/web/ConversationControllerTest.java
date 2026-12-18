package com.aibookstore.adapter.in.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import com.aibookstore.application.port.in.ConversationUseCase;
import com.aibookstore.domain.exception.ConversationNotFoundException;
import com.aibookstore.domain.model.ConversationMessage;
import com.aibookstore.domain.model.MessageRole;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class ConversationControllerTest {

    private final ConversationUseCase conversationUseCase = mock(ConversationUseCase.class);
    private final WebTestClient client = WebTestClients.forController(new ConversationController(conversationUseCase));

    @Test
    void shouldReturnConversationMessages() {
        when(conversationUseCase.getMessages("c-1")).thenReturn(List.of(
                new ConversationMessage(MessageRole.USER, "oi", Instant.parse("2026-12-18T00:00:00Z")),
                new ConversationMessage(MessageRole.ASSISTANT, "olá!", Instant.parse("2026-12-18T00:00:01Z"))));

        client.get().uri("/api/conversations/c-1/messages").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.conversationId").isEqualTo("c-1")
                .jsonPath("$.messages.length()").isEqualTo(2)
                .jsonPath("$.messages[0].role").isEqualTo("USER")
                .jsonPath("$.messages[0].text").isEqualTo("oi")
                .jsonPath("$.messages[1].role").isEqualTo("ASSISTANT");
    }

    @Test
    void shouldReturn404WhenConversationDoesNotExist() {
        when(conversationUseCase.getMessages("x")).thenThrow(new ConversationNotFoundException("x"));

        client.get().uri("/api/conversations/x/messages").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.detail").isEqualTo("Conversa não encontrada: x");
    }
}
