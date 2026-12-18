package com.aibookstore.domain.guardrail;

import java.util.regex.Pattern;

public class SensitiveDataGuardrail implements InputGuardrail {

    private static final Pattern CARD_NUMBER = Pattern.compile("\\b(?:\\d[ -]?){13,19}\\b");
    private static final Pattern CPF = Pattern.compile("\\b\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}\\b");
    private static final Pattern EMAIL = Pattern.compile("\\b[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}\\b");

    @Override
    public GuardrailResult check(String input) {
        if (containsCardNumber(input)) {
            return GuardrailResult.block(name(), "credit card number detected",
                    "Por segurança, não compartilhe dados de cartão no chat. "
                            + "O pagamento é feito apenas na página de checkout.");
        }
        String masked = CPF.matcher(input).replaceAll("[CPF REMOVIDO]");
        return GuardrailResult.allow(EMAIL.matcher(masked).replaceAll("[EMAIL REMOVIDO]"));
    }

    private static boolean containsCardNumber(String input) {
        return CARD_NUMBER.matcher(input).results()
                .map(match -> match.group().replaceAll("\\D", ""))
                .anyMatch(SensitiveDataGuardrail::passesLuhn);
    }

    static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            if (doubleDigit) {
                digit = digit * 2 > 9 ? digit * 2 - 9 : digit * 2;
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    @Override
    public int order() {
        return 20;
    }
}
