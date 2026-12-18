package com.aibookstore.domain.guardrail;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class GuardrailChain {

    private final List<InputGuardrail> inputGuardrails;
    private final List<OutputGuardrail> outputGuardrails;

    public GuardrailChain(List<InputGuardrail> inputGuardrails, List<OutputGuardrail> outputGuardrails) {
        this.inputGuardrails = inputGuardrails.stream()
                .sorted(Comparator.comparingInt(InputGuardrail::order))
                .toList();
        this.outputGuardrails = List.copyOf(outputGuardrails);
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

    public Optional<String> findOutputViolation(String outputSoFar) {
        return outputGuardrails.stream()
                .map(guardrail -> guardrail.findViolation(outputSoFar))
                .flatMap(Optional::stream)
                .findFirst();
    }
}
