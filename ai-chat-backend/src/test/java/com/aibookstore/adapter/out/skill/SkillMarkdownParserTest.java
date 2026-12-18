package com.aibookstore.adapter.out.skill;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;

class SkillMarkdownParserTest {

    @Test
    void shouldParseFrontmatterAndInstructions() {
        Skill skill = SkillMarkdownParser.parse("---\nname: x\ndescription: \"faz y\"\n---\n# Corpo\ntexto");
        assertThat(skill).isEqualTo(new Skill("x", "faz y", "# Corpo\ntexto"));
    }

    @Test
    void shouldRejectContentWithoutFrontmatter() {
        assertThatThrownBy(() -> SkillMarkdownParser.parse("# sem frontmatter"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectMissingRequiredField() {
        assertThatThrownBy(() -> SkillMarkdownParser.parse("---\nname: x\n---\ncorpo"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("description");
    }
}
