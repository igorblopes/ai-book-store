package com.aibookstore.domain.exception;

public class ConversationNotFoundException extends RuntimeException {

    public ConversationNotFoundException(String conversationId) {
        super("Conversa não encontrada: " + conversationId);
    }
}
