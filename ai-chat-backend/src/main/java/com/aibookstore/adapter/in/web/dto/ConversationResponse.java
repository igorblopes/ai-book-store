package com.aibookstore.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;

import com.aibookstore.domain.model.ConversationMessage;

public record ConversationResponse(String conversationId, List<Message> messages) {

    public record Message(String role, String text, Instant timestamp) {
    }

    public static ConversationResponse from(String conversationId, List<ConversationMessage> messages) {
        return new ConversationResponse(conversationId, messages.stream()
                .map(message -> new Message(message.role().name(), message.text(), message.timestamp()))
                .toList());
    }
}
