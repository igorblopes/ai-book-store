package com.aibookstore.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.aibookstore.application.port.out.ConversationRepository;
import com.aibookstore.domain.exception.ConversationNotFoundException;
import com.aibookstore.domain.model.ConversationMessage;
import com.aibookstore.domain.model.MessageRole;
import org.junit.jupiter.api.Test;

class ConversationServiceTest {

    private final ConversationRepository conversationRepository = mock(ConversationRepository.class);
    private final ConversationService conversationService = new ConversationService(conversationRepository);

    @Test
    void shouldReturnMessagesOfExistingConversation() {
        var messages = List.of(new ConversationMessage(MessageRole.USER, "oi", Instant.EPOCH));
        when(conversationRepository.findMessages("c-1")).thenReturn(Optional.of(messages));

        assertThat(conversationService.getMessages("c-1")).isEqualTo(messages);
    }

    @Test
    void shouldThrowWhenConversationDoesNotExist() {
        when(conversationRepository.findMessages("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> conversationService.getMessages("x"))
                .isInstanceOf(ConversationNotFoundException.class)
                .hasMessageContaining("x");
    }
}
