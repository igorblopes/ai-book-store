package com.aibookstore.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("bookstore.guardrails")
public record GuardrailProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("2000") int maxInputChars,
        @DefaultValue List<String> blockedTerms,
        @DefaultValue("BKS-CANARY-0000") String canaryToken) {
}
