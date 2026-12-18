package com.aibookstore.domain.guardrail;

public sealed interface GuardrailResult {

    record Allowed(String text) implements GuardrailResult {
    }

    record Blocked(String guardrail, String reason, String userMessage) implements GuardrailResult {
    }

    static GuardrailResult allow(String text) {
        return new Allowed(text);
    }

    static GuardrailResult block(String guardrail, String reason, String userMessage) {
        return new Blocked(guardrail, reason, userMessage);
    }
}
