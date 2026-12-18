package com.aibookstore.domain.guardrail;

import java.util.List;

import com.aibookstore.domain.text.TextNormalizer;

public class BlockedTermsGuardrail implements InputGuardrail {

    private final List<String> blockedTerms;

    public BlockedTermsGuardrail(List<String> blockedTerms) {
        this.blockedTerms = blockedTerms.stream()
                .map(TextNormalizer::normalize)
                .filter(term -> !term.isEmpty())
                .toList();
    }

    @Override
    public GuardrailResult check(String input) {
        String normalized = TextNormalizer.normalize(input);
        return blockedTerms.stream()
                .filter(normalized::contains)
                .findFirst()
                .map(term -> GuardrailResult.block(name(), "blocked term: " + term,
                        "Esse assunto está fora do que posso ajudar aqui na livraria."))
                .orElseGet(() -> GuardrailResult.allow(input));
    }

    @Override
    public int order() {
        return 30;
    }
}
