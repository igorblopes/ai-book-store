package com.aibookstore.adapter.in.web;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.domain.model.Skill;
import org.junit.jupiter.api.Test;

class SkillControllerTest {

    @Test
    void shouldListSkillsWithoutInstructions() {
        SkillUseCase skillUseCase = mock(SkillUseCase.class);
        when(skillUseCase.listSkills()).thenReturn(List.of(new Skill("reading-guide", "sem spoilers", "...")));

        WebTestClients.forController(new SkillController(skillUseCase))
                .get().uri("/api/skills").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("reading-guide")
                .jsonPath("$[0].instructions").doesNotExist();
    }
}
