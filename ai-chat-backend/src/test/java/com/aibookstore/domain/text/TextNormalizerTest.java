package com.aibookstore.domain.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextNormalizerTest {

    @Test
    void shouldRemoveAccentsLowercaseAndCollapseSpaces() {
        assertThat(TextNormalizer.normalize("  Ficção   CIENTÍFICA ")).isEqualTo("ficcao cientifica");
    }

    @Test
    void shouldReturnEmptyForNull() {
        assertThat(TextNormalizer.normalize(null)).isEmpty();
    }
}
