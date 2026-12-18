package com.aibookstore.domain.guardrail;

import java.util.Optional;

public interface OutputGuardrail {

    Optional<String> findViolation(String outputSoFar);

    default String name() {
        return getClass().getSimpleName();
    }
}
