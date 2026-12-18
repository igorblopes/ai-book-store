package com.aibookstore.config;

import java.util.List;

import com.aibookstore.domain.guardrail.BlockedTermsGuardrail;
import com.aibookstore.domain.guardrail.GuardrailChain;
import com.aibookstore.domain.guardrail.MaxLengthGuardrail;
import com.aibookstore.domain.guardrail.PromptInjectionGuardrail;
import com.aibookstore.domain.guardrail.SensitiveDataGuardrail;
import com.aibookstore.domain.guardrail.SystemPromptLeakGuardrail;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GuardrailConfig {

    @Bean
    GuardrailChain guardrailChain(GuardrailProperties properties) {
        return new GuardrailChain(
                List.of(
                        new MaxLengthGuardrail(properties.maxInputChars()),
                        new PromptInjectionGuardrail(),
                        new SensitiveDataGuardrail(),
                        new BlockedTermsGuardrail(properties.blockedTerms())),
                List.of(new SystemPromptLeakGuardrail(properties.canaryToken())));
    }
}
