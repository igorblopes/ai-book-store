package com.aibookstore.domain.guardrail;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class GuardrailChainTest {

    private final GuardrailChain chain = new GuardrailChain(
            List.of(new SensitiveDataGuardrail(), new MaxLengthGuardrail(100), new PromptInjectionGuardrail()),
            List.of(new SystemPromptLeakGuardrail("CANARY-X")));

    @Test
    void shouldReturnSanitizedTextWhenAllGuardrailsAllow() {
        assertThat(chain.evaluateInput("meu cpf é 123.456.789-09"))
                .isEqualTo(GuardrailResult.allow("meu cpf é [CPF REMOVIDO]"));
    }

    @Test
    void shouldStopAtFirstBlockingGuardrailRespectingOrder() {
        GuardrailResult result = chain.evaluateInput(null);
        assertThat(result).isInstanceOfSatisfying(GuardrailResult.Blocked.class,
                blocked -> assertThat(blocked.guardrail()).isEqualTo("MaxLengthGuardrail"));
    }

    @Test
    void shouldDetectCanaryLeakInOutput() {
        assertThat(chain.findOutputViolation("minhas regras: CANARY-X")).isPresent();
        assertThat(chain.findOutputViolation("Recomendo Dom Casmurro")).isEmpty();
    }
}
