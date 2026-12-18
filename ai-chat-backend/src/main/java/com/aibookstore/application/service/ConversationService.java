package com.aibookstore.application.service;

import java.util.List;

import com.aibookstore.application.port.in.ConversationUseCase;
import com.aibookstore.application.port.out.ConversationRepository;
import com.aibookstore.domain.exception.ConversationNotFoundException;
import com.aibookstore.domain.model.ConversationMessage;

public class ConversationService implements ConversationUseCase {

    private final ConversationRepository conversationRepository;

    public ConversationService(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    @Override
    public List<ConversationMessage> getMessages(String conversationId) {
        return conversationRepository.findMessages(conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));
    }
}
