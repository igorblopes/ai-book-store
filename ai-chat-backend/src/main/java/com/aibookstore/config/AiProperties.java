package com.aibookstore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;

@ConfigurationProperties("bookstore.ai")
public record AiProperties(
        @DefaultValue("classpath:prompts/system/bookstore-assistant.md") Resource systemPrompt,
        @DefaultValue("classpath*:prompts/skills/*/SKILL.md") String skillsLocation,
        @DefaultValue("20") int memoryWindow) {
}
