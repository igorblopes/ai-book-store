package com.aibookstore.application.port.out;

import java.util.List;
import java.util.Optional;

import com.aibookstore.domain.model.ConversationMessage;

public interface ConversationRepository {

    Optional<List<ConversationMessage>> findMessages(String conversationId);
}
