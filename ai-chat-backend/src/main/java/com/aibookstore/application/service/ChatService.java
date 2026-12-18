package com.aibookstore.application.service;

import com.aibookstore.application.port.in.ChatUseCase;
import com.aibookstore.application.port.out.ChatAssistantPort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class ChatService implements ChatUseCase {

    private final ChatAssistantPort chatAssistant;

    public ChatService(ChatAssistantPort chatAssistant) {
        this.chatAssistant = chatAssistant;
    }

    @Override
    public Flux<String> streamReply(String conversationId, String message) {
        return chatAssistant.stream(conversationId, message);
    }

    @Override
    public Mono<String> reply(String conversationId, String message) {
        return Mono.fromCallable(() -> chatAssistant.reply(conversationId, message))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
