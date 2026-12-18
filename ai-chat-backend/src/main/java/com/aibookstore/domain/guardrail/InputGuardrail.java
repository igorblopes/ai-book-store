package com.aibookstore.domain.guardrail;

public interface InputGuardrail {

    GuardrailResult check(String input);

    int order();

    default String name() {
        return getClass().getSimpleName();
    }
}
