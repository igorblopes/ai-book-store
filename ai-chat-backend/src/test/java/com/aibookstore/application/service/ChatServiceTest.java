package com.aibookstore.application.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aibookstore.application.port.out.ChatAssistantPort;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

class ChatServiceTest {

    private final ChatAssistantPort chatAssistant = mock(ChatAssistantPort.class);
    private final ChatService chatService = new ChatService(chatAssistant);

    @Test
    void shouldStreamReplyFromAssistant() {
        when(chatAssistant.stream("c-1", "oi")).thenReturn(Flux.just("Olá", "!"));
        StepVerifier.create(chatService.streamReply("c-1", "oi")).expectNext("Olá", "!").verifyComplete();
    }

    @Test
    void shouldReplyFromAssistant() {
        when(chatAssistant.reply("c-1", "oi")).thenReturn("Olá!");
        StepVerifier.create(chatService.reply("c-1", "oi")).expectNext("Olá!").verifyComplete();
    }
}
