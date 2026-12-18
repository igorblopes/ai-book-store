package com.aibookstore.config;

import com.aibookstore.adapter.out.ai.SpringAiChatAssistantAdapter;
import com.aibookstore.adapter.out.ai.SystemPromptFactory;
import com.aibookstore.adapter.out.ai.guardrail.GuardrailAdvisor;
import com.aibookstore.adapter.out.ai.tools.SkillTools;
import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.application.port.out.ChatAssistantPort;
import com.aibookstore.domain.guardrail.GuardrailChain;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class AiAssistantConfig {

    @Bean
    GuardrailAdvisor guardrailAdvisor(GuardrailChain guardrailChain, GuardrailProperties guardrailProperties) {
        return new GuardrailAdvisor(guardrailChain, guardrailProperties.enabled());
    }

    @Bean
    ChatClient bookStoreChatClient(ChatClient.Builder builder,
                                   AiProperties aiProperties,
                                   GuardrailProperties guardrailProperties,
                                   GuardrailAdvisor guardrailAdvisor,
                                   SessionService sessionService,
                                   SkillUseCase skillUseCase) {
        String systemPrompt = SystemPromptFactory.create(
                aiProperties.systemPrompt(), skillUseCase.listSkills(), guardrailProperties.canaryToken());
        List<Advisor> advisors = new ArrayList<>();
        advisors.add(guardrailAdvisor);
        advisors.addAll(SessionAdvisors.builder(sessionService)
                .memory(memory -> memory.eventFilter(EventFilter.lastN(aiProperties.memoryWindow())))
                .build());
        advisors.add(new SimpleLoggerAdvisor());
        return builder
                .defaultSystem(systemPrompt)
                .defaultTools(new SkillTools(skillUseCase))
                .defaultAdvisors(advisors)
                .build();
    }

    @Bean
    ChatAssistantPort chatAssistantPort(ChatClient bookStoreChatClient) {
        return new SpringAiChatAssistantAdapter(bookStoreChatClient);
    }
}
