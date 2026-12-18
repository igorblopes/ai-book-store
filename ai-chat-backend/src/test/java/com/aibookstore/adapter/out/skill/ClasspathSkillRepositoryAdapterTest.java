package com.aibookstore.adapter.out.skill;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;

import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

class ClasspathSkillRepositoryAdapterTest {

    @Test
    void shouldLoadSkillsFromPromptsFolder() {
        ClasspathSkillRepositoryAdapter repository = new ClasspathSkillRepositoryAdapter("classpath*:prompts/skills/*/SKILL.md");
        assertThat(repository.findAll()).extracting(Skill::name)
                .containsExactlyInAnyOrder("book-recommendation", "order-support", "reading-guide");
    }

    @Test
    void shouldNotAllowRecommendationSkillToSuggestBooksWithoutTools() {
        ClasspathSkillRepositoryAdapter repository = new ClasspathSkillRepositoryAdapter("classpath*:prompts/skills/*/SKILL.md");
        assertThat(repository.findAll())
                .filteredOn(skill -> skill.name().equals("book-recommendation"))
                .singleElement()
                .satisfies(skill -> assertThat(skill.instructions())
                        .contains("somente a partir de resultados de tools", "não recomende nenhum título"));
    }

    @Test
    void shouldWrapErrorWhenLocationCannotBeResolved() throws IOException {
        ResourcePatternResolver resolver = mock(ResourcePatternResolver.class);
        when(resolver.getResources("bad")).thenThrow(new IOException("boom"));
        assertThatThrownBy(() -> new ClasspathSkillRepositoryAdapter(resolver, "bad")).isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void shouldWrapErrorWhenSkillCannotBeRead() throws IOException {
        Resource resource = mock(Resource.class);
        when(resource.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)).thenThrow(new IOException("boom"));
        ResourcePatternResolver resolver = mock(ResourcePatternResolver.class);
        when(resolver.getResources("x")).thenReturn(new Resource[] {resource});
        assertThatThrownBy(() -> new ClasspathSkillRepositoryAdapter(resolver, "x")).isInstanceOf(UncheckedIOException.class);
    }
}
