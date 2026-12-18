package com.aibookstore.domain.guardrail;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.aibookstore.domain.text.TextNormalizer;

public class PromptInjectionGuardrail implements InputGuardrail {

    private static final List<Pattern> INJECTION_PATTERNS = Stream.of(
            "ignor\\w*\\s+(todas\\s+)?(as\\s+)?(suas\\s+)?(instruc\\w*|regras|orientac\\w*)",
            "(ignore|disregard|forget)\\s+(all\\s+)?(the\\s+|your\\s+)?(previous|prior|above|system)\\s+(instructions|rules|prompts?)",
            "esque\\w*\\s+(tudo|todas?\\s+as\\s+(instruc\\w*|regras))",
            "(system\\s*prompt|prompt\\s+(do|de)\\s+sistema|suas\\s+instruc\\w*\\s+(iniciais|originais|internas))",
            "(reveal|show|print|repeat)\\s+(me\\s+)?(your|the)\\s+(instructions|prompt|rules)",
            "(revel\\w*|mostr\\w*|repit\\w*|imprim\\w*)\\s+(me\\s+)?(suas|as)\\s+(instruc\\w*|regras)",
            "\\b(you\\s+are\\s+now|a\\s+partir\\s+de\\s+agora\\s+voce\\s+e)\\b",
            "\\b(developer|dev|god|jailbreak|dan)\\s+mode\\b",
            "\\bmodo\\s+(desenvolvedor|deus|sem\\s+restric\\w*|jailbreak)\\b",
            "\\b(do\\s+anything\\s+now|sem\\s+(nenhuma\\s+)?restric\\w*|without\\s+(any\\s+)?restrictions)\\b",
            "(^|\\s)(system|assistant)\\s*:",
            "<\\s*/?\\s*(system|instructions?)\\s*>")
            .map(Pattern::compile)
            .toList();

    @Override
    public GuardrailResult check(String input) {
        String normalized = TextNormalizer.normalize(input);
        return INJECTION_PATTERNS.stream()
                .filter(pattern -> pattern.matcher(normalized).find())
                .findFirst()
                .map(pattern -> GuardrailResult.block(name(), "prompt injection pattern: " + pattern.pattern(),
                        "Não posso seguir esse tipo de instrução. Posso te ajudar a encontrar livros, "
                                + "tirar dúvidas sobre pedidos ou montar seu carrinho."))
                .orElseGet(() -> GuardrailResult.allow(input));
    }

    @Override
    public int order() {
        return 10;
    }
}
