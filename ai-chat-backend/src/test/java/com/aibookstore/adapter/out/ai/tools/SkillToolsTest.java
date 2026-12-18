package com.aibookstore.adapter.out.ai.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;

class SkillToolsTest {

    private final SkillUseCase skillUseCase = mock(SkillUseCase.class);
    private final SkillTools tools = new SkillTools(skillUseCase);
    private final Skill skill = new Skill("order-support", "dúvidas", "Frete grátis acima de R$ 150.");

    @Test
    void shouldLoadSkillInstructions() {
        when(skillUseCase.findSkill("order-support")).thenReturn(Optional.of(skill));
        assertThat(tools.loadSkill("order-support")).contains("# Skill: order-support", "Frete grátis");
    }

    @Test
    void shouldListAvailableSkillsWhenSkillDoesNotExist() {
        when(skillUseCase.findSkill("x")).thenReturn(Optional.empty());
        when(skillUseCase.listSkills()).thenReturn(List.of(skill));
        assertThat(tools.loadSkill("x")).contains("não encontrada", "order-support");
    }
}
