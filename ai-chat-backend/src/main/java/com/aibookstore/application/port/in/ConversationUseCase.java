package com.aibookstore.application.port.in;

import java.util.List;

import com.aibookstore.domain.model.ConversationMessage;

public interface ConversationUseCase {

    List<ConversationMessage> getMessages(String conversationId);
}
