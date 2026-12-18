package com.aibookstore.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import com.aibookstore.adapter.in.web.dto.StreamChunk;
import com.aibookstore.application.port.in.ChatUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class ChatControllerTest {

    private final ChatUseCase chatUseCase = mock(ChatUseCase.class);
    private final WebTestClient client = WebTestClients.forController(new ChatController(chatUseCase));

    @Test
    void shouldReturnFullReplyKeepingConversationId() {
        when(chatUseCase.reply("c-1", "oi")).thenReturn(Mono.just("Olá!"));

        client.post().uri("/api/chat").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("conversationId", "c-1", "message", "oi"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.conversationId").isEqualTo("c-1")
                .jsonPath("$.answer").isEqualTo("Olá!");
    }

    @Test
    void shouldReturnBadGatewayWhenAssistantFails() {
        when(chatUseCase.reply(anyString(), eq("oi"))).thenReturn(Mono.error(new IllegalStateException("401")));

        client.post().uri("/api/chat").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("message", "oi"))
                .exchange()
                .expectStatus().isEqualTo(502);
    }

    @Test
    void shouldRejectInvalidRequests() {
        client.post().uri("/api/chat").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("conversationId", "invalid id!", "message", ""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2);
    }

    @Test
    void shouldStreamStartTokensAndDoneEvents() {
        when(chatUseCase.streamReply(anyString(), eq("oi"))).thenReturn(Flux.just("Olá", "", " leitor"));

        List<ServerSentEvent<StreamChunk>> events = streamEvents(Map.of("message", "oi"));

        assertThat(events).extracting(ServerSentEvent::event).containsExactly("start", "token", "token", "done");
        assertThat(events.get(1).data().text()).isEqualTo("Olá");
        assertThat(events.get(2).data().text()).isEqualTo(" leitor");
        assertThat(events).extracting(event -> event.data().conversationId()).doesNotContainNull().hasSize(4)
                .allMatch(id -> id.equals(events.getFirst().data().conversationId()));
    }

    @Test
    void shouldEmitErrorEventWhenStreamFails() {
        when(chatUseCase.streamReply("c-1", "oi")).thenReturn(Flux.error(new IllegalStateException("boom")));

        List<ServerSentEvent<StreamChunk>> events = streamEvents(Map.of("conversationId", "c-1", "message", "oi"));

        assertThat(events).extracting(ServerSentEvent::event).containsExactly("start", "error");
        assertThat(events.getLast().data().text()).isEqualTo(ChatController.GENERATION_ERROR_MESSAGE);
    }

    private List<ServerSentEvent<StreamChunk>> streamEvents(Map<String, String> body) {
        return client.post().uri("/api/chat/stream")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(body)
                .exchange()
                .expectStatus().isOk()
                .returnResult(new ParameterizedTypeReference<ServerSentEvent<StreamChunk>>() {
                })
                .getResponseBody()
                .collectList()
                .block();
    }
}
