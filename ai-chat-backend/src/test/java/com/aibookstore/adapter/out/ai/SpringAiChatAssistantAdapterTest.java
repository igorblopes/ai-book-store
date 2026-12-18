package com.aibookstore.adapter.out.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.aibookstore.support.FakeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import reactor.test.StepVerifier;

class SpringAiChatAssistantAdapterTest {

    private final FakeChatModel chatModel = new FakeChatModel("Olá, ", "leitor!");
    private final SpringAiChatAssistantAdapter assistant = new SpringAiChatAssistantAdapter(ChatClient.builder(chatModel).build());

    @Test
    void shouldStreamTokens() {
        StepVerifier.create(assistant.stream("c-1", "oi")).expectNext("Olá, ", "leitor!").verifyComplete();
        assertThat(chatModel.lastPrompt().getUserMessage().getText()).isEqualTo("oi");
    }

    @Test
    void shouldReturnFullReply() {
        assertThat(assistant.reply("c-1", "oi")).isEqualTo("Olá, leitor!");
    }
}
