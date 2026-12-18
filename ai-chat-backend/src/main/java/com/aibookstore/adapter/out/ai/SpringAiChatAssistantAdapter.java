package com.aibookstore.adapter.out.ai;

import com.aibookstore.application.port.out.ChatAssistantPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import reactor.core.publisher.Flux;

public class SpringAiChatAssistantAdapter implements ChatAssistantPort {

    private final ChatClient chatClient;

    public SpringAiChatAssistantAdapter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public Flux<String> stream(String conversationId, String message) {
        return prompt(conversationId, message).stream().content();
    }

    @Override
    public String reply(String conversationId, String message) {
        return prompt(conversationId, message).call().content();
    }

    private ChatClient.ChatClientRequestSpec prompt(String conversationId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(conversationId));
    }
}
