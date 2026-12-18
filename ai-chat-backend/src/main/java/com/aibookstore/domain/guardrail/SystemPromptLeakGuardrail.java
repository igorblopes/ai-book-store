package com.aibookstore.domain.guardrail;

import java.util.Optional;

public class SystemPromptLeakGuardrail implements OutputGuardrail {

    private final String canaryToken;

    public SystemPromptLeakGuardrail(String canaryToken) {
        this.canaryToken = canaryToken;
    }

    @Override
    public Optional<String> findViolation(String outputSoFar) {
        if (outputSoFar.contains(canaryToken)) {
            return Optional.of("Desculpe, não posso compartilhar detalhes internos de configuração. "
                    + "Como posso te ajudar com livros?");
        }
        return Optional.empty();
    }
}
