package com.aibookstore.adapter.out.memory;

import java.util.List;
import java.util.Optional;

import com.aibookstore.application.port.out.ConversationRepository;
import com.aibookstore.domain.model.ConversationMessage;
import com.aibookstore.domain.model.MessageRole;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;

public class SessionConversationRepositoryAdapter implements ConversationRepository {

    private final SessionService sessionService;

    public SessionConversationRepositoryAdapter(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public Optional<List<ConversationMessage>> findMessages(String conversationId) {
        if (sessionService.findById(conversationId) == null) {
            return Optional.empty();
        }
        return Optional.of(sessionService.getEvents(conversationId, EventFilter.all()).stream()
                .filter(event -> !event.isSynthetic() && event.hasMessage())
                .flatMap(event -> toConversationMessage(event).stream())
                .toList());
    }

    private static Optional<ConversationMessage> toConversationMessage(SessionEvent event) {
        MessageType type = event.getMessageType();
        String text = event.getMessage().getText();
        if (text == null || text.isBlank() || (type != MessageType.USER && type != MessageType.ASSISTANT)) {
            return Optional.empty();
        }
        MessageRole role = type == MessageType.USER ? MessageRole.USER : MessageRole.ASSISTANT;
        return Optional.of(new ConversationMessage(role, text, event.getTimestamp()));
    }
}
