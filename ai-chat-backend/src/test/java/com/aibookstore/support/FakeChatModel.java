package com.aibookstore.support;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

public class FakeChatModel implements ChatModel {

    private final List<String> chunks;
    private final AtomicReference<Prompt> lastPrompt = new AtomicReference<>();

    public FakeChatModel(String... chunks) {
        this.chunks = List.of(chunks);
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        lastPrompt.set(prompt);
        return response(String.join("", chunks));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        lastPrompt.set(prompt);
        return Flux.fromIterable(chunks).map(FakeChatModel::response);
    }

    public Prompt lastPrompt() {
        return lastPrompt.get();
    }

    private static ChatResponse response(String text) {
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
    }
}
