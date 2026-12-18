package com.aibookstore.adapter.out.ai.tools;

import java.util.stream.Collectors;

import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.domain.model.Skill;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class SkillTools {

    private final SkillUseCase skillUseCase;

    public SkillTools(SkillUseCase skillUseCase) {
        this.skillUseCase = skillUseCase;
    }

    @Tool(description = "Carrega as instruções completas de uma skill da livraria. "
            + "Chame antes de executar uma tarefa que corresponda à descrição de uma skill disponível.")
    public String loadSkill(@ToolParam(description = "Nome exato da skill") String name) {
        return skillUseCase.findSkill(name)
                .map(skill -> "# Skill: " + skill.name() + "\n\n" + skill.instructions())
                .orElseGet(() -> "Skill não encontrada. Skills disponíveis: " + availableSkillNames());
    }

    private String availableSkillNames() {
        return skillUseCase.listSkills().stream().map(Skill::name).collect(Collectors.joining(", "));
    }
}
