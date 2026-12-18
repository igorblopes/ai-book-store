package com.aibookstore.domain.guardrail;

public class MaxLengthGuardrail implements InputGuardrail {

    private final int maxChars;

    public MaxLengthGuardrail(int maxChars) {
        this.maxChars = maxChars;
    }

    @Override
    public GuardrailResult check(String input) {
        if (input.isBlank()) {
            return GuardrailResult.block(name(), "empty input", "Escreva sua mensagem para que eu possa ajudar.");
        }
        if (input.length() > maxChars) {
            return GuardrailResult.block(name(), "input too long: " + input.length(),
                    "Sua mensagem é muito longa (máximo de %d caracteres). Pode resumir?".formatted(maxChars));
        }
        return GuardrailResult.allow(input);
    }

    @Override
    public int order() {
        return 0;
    }
}
