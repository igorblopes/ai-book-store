package com.aibookstore.domain.guardrail;

import java.util.Comparator;
import java.util.List;

public class GuardrailChain {

    private final List<InputGuardrail> inputGuardrails;

    public GuardrailChain(List<InputGuardrail> inputGuardrails) {
        this.inputGuardrails = inputGuardrails.stream()
                .sorted(Comparator.comparingInt(InputGuardrail::order))
                .toList();
    }

    public GuardrailResult evaluateInput(String input) {
        String currentText = input == null ? "" : input;
        for (InputGuardrail guardrail : inputGuardrails) {
            GuardrailResult result = guardrail.check(currentText);
            switch (result) {
                case GuardrailResult.Blocked blocked -> {
                    return blocked;
                }
                case GuardrailResult.Allowed allowed -> currentText = allowed.text();
            }
        }
        return GuardrailResult.allow(currentText);
    }
}
