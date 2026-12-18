package com.aibookstore.application.port.in;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatUseCase {

    Flux<String> streamReply(String conversationId, String message);

    Mono<String> reply(String conversationId, String message);
}
