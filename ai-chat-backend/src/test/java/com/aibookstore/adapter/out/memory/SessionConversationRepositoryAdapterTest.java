package com.aibookstore.adapter.out.memory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.aibookstore.domain.model.ConversationMessage;
import com.aibookstore.domain.model.MessageRole;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;

class SessionConversationRepositoryAdapterTest {

    private final SessionService sessionService = DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder().build())
            .allowSystemMessages(true)
            .build();
    private final SessionConversationRepositoryAdapter adapter = new SessionConversationRepositoryAdapter(sessionService);

    @Test
    void shouldReturnEmptyWhenSessionDoesNotExist() {
        assertThat(adapter.findMessages("missing")).isEmpty();
    }

    @Test
    void shouldReturnEmptyListForSessionWithoutMessages() {
        sessionService.create(CreateSessionRequest.builder().id("c-0").build());

        assertThat(adapter.findMessages("c-0")).contains(List.of());
    }

    @Test
    void shouldReturnUserAndAssistantMessagesInOrder() {
        sessionService.create(CreateSessionRequest.builder().id("c-1").build());
        sessionService.appendMessage("c-1", new UserMessage("Olá"));
        sessionService.appendMessage("c-1", new AssistantMessage("Oi! Como posso ajudar?"));

        List<ConversationMessage> messages = adapter.findMessages("c-1").orElseThrow();

        assertThat(messages).extracting(ConversationMessage::role, ConversationMessage::text)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(MessageRole.USER, "Olá"),
                        org.assertj.core.groups.Tuple.tuple(MessageRole.ASSISTANT, "Oi! Como posso ajudar?"));
        assertThat(messages).allSatisfy(message -> assertThat(message.timestamp()).isNotNull());
    }

    @Test
    void shouldSkipSystemMessagesAndMessagesWithoutText() {
        sessionService.create(CreateSessionRequest.builder().id("c-2").build());
        sessionService.appendMessage("c-2", new SystemMessage("instruções internas"));
        sessionService.appendMessage("c-2", new AssistantMessage(" "));
        sessionService.appendMessage("c-2", ToolResponseMessage.builder()
                .responses(List.of(new ToolResponseMessage.ToolResponse("t-1", "loadSkill", "resultado")))
                .build());
        sessionService.appendMessage("c-2", new UserMessage("pergunta"));

        assertThat(adapter.findMessages("c-2").orElseThrow()).extracting(ConversationMessage::text)
                .containsExactly("pergunta");
    }
}
