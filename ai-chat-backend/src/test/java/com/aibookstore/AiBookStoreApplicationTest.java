package com.aibookstore;

import static org.assertj.core.api.Assertions.assertThat;

import com.aibookstore.adapter.out.ai.SpringAiChatAssistantAdapter;
import com.aibookstore.application.port.in.ChatUseCase;
import com.aibookstore.application.port.out.ChatAssistantPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
class AiBookStoreApplicationTest {

    @Autowired
    ChatAssistantPort chatAssistantPort;

    @Autowired
    ChatUseCase chatUseCase;

    @Test
    void shouldWireHexagonalLayers() {
        assertThat(chatAssistantPort).isInstanceOf(SpringAiChatAssistantAdapter.class);
        assertThat(chatUseCase).isNotNull();
    }
}
