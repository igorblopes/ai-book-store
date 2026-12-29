package com.aibookstore.adapter.out.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

class SystemPromptFactoryTest {

    private final List<Skill> skills = List.of(new Skill("a", "faz a", "..."), new Skill("b", "faz b", "..."));

    @Test
    void shouldReplacePlaceholders() {
        var template = new ByteArrayResource("Skills:\nSKILLS_CATALOG".getBytes(StandardCharsets.UTF_8));
        assertThat(SystemPromptFactory.create(template, skills))
                .isEqualTo("Skills:\n- a: faz a\n- b: faz b");
    }

    @Test
    void shouldBuildSystemPromptFromPromptsFolder() {
        String prompt = SystemPromptFactory.create(new ClassPathResource("prompts/system/bookstore-assistant.md"), skills);
        assertThat(prompt).contains("Livreiro", "- a: faz a").doesNotContain("SKILLS_CATALOG");
    }

    @Test
    void shouldOnlyAllowBooksReturnedByToolsAndRefuseWhenNoToolApplies() {
        String prompt = SystemPromptFactory.create(new ClassPathResource("prompts/system/bookstore-assistant.md"), skills);
        assertThat(prompt).contains("retornado por uma tool", "no momento você não pode", "ajudar com o que foi solicitado");
    }

    @Test
    void shouldFailWhenTemplateIsMissing() {
        assertThatThrownBy(() -> SystemPromptFactory.create(new ClassPathResource("missing.md"), skills))
                .isInstanceOf(UncheckedIOException.class);
    }
}
