package com.aibookstore.application.port.out;

import reactor.core.publisher.Flux;

public interface ChatAssistantPort {

    Flux<String> stream(String conversationId, String message);

    String reply(String conversationId, String message);
}
