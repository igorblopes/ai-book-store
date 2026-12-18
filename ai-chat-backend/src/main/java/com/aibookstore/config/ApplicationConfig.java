package com.aibookstore.config;

import com.aibookstore.adapter.out.memory.SessionConversationRepositoryAdapter;
import com.aibookstore.adapter.out.skill.ClasspathSkillRepositoryAdapter;
import com.aibookstore.application.port.in.ChatUseCase;
import com.aibookstore.application.port.in.ConversationUseCase;
import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.application.port.out.ChatAssistantPort;
import com.aibookstore.application.port.out.ConversationRepository;
import com.aibookstore.application.port.out.SkillRepository;
import com.aibookstore.application.service.ChatService;
import com.aibookstore.application.service.ConversationService;
import com.aibookstore.application.service.SkillService;
import org.springframework.ai.session.SessionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    SkillRepository skillRepository(AiProperties aiProperties) {
        return new ClasspathSkillRepositoryAdapter(aiProperties.skillsLocation());
    }

    @Bean
    SkillUseCase skillUseCase(SkillRepository skillRepository) {
        return new SkillService(skillRepository);
    }

    @Bean
    ChatUseCase chatUseCase(ChatAssistantPort chatAssistantPort) {
        return new ChatService(chatAssistantPort);
    }

    @Bean
    ConversationRepository conversationRepository(SessionService sessionService) {
        return new SessionConversationRepositoryAdapter(sessionService);
    }

    @Bean
    ConversationUseCase conversationUseCase(ConversationRepository conversationRepository) {
        return new ConversationService(conversationRepository);
    }
}
