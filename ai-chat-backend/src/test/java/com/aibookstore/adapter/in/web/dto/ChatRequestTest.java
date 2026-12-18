package com.aibookstore.adapter.in.web.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChatRequestTest {

    @Test
    void shouldKeepProvidedConversationId() {
        assertThat(new ChatRequest("c-1", "oi").conversationIdOrNew()).isEqualTo("c-1");
    }

    @Test
    void shouldGenerateConversationIdWhenMissingOrBlank() {
        assertThat(new ChatRequest(null, "oi").conversationIdOrNew()).isNotBlank();
        assertThat(new ChatRequest(" ", "oi").conversationIdOrNew()).isNotBlank().isNotEqualTo(" ");
    }
}
