package com.aibookstore.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import com.aibookstore.application.port.out.SkillRepository;
import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;

class SkillServiceTest {

    private final SkillRepository skillRepository = mock(SkillRepository.class);
    private final SkillService skillService = new SkillService(skillRepository);

    @Test
    void shouldListSkillsSortedByNameAndFindByName() {
        when(skillRepository.findAll()).thenReturn(List.of(
                new Skill("zeta", "z", "corpo z"), new Skill("alpha", "a", "corpo a")));

        assertThat(skillService.listSkills()).extracting(Skill::name).containsExactly("alpha", "zeta");
        assertThat(skillService.findSkill("zeta")).map(Skill::instructions).contains("corpo z");
        assertThat(skillService.findSkill("missing")).isEmpty();
    }
}
