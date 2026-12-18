package com.aibookstore.adapter.in.web;

import java.util.List;

import com.aibookstore.adapter.in.web.dto.SkillResponse;
import com.aibookstore.application.port.in.SkillUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/skills")
@Tag(name = "Skills", description = "Skills disponíveis para o agente")
public class SkillController {

    private final SkillUseCase skillUseCase;

    public SkillController(SkillUseCase skillUseCase) {
        this.skillUseCase = skillUseCase;
    }

    @Operation(summary = "Lista as skills do agente (nome e descrição)")
    @GetMapping
    public List<SkillResponse> listSkills() {
        return skillUseCase.listSkills().stream().map(SkillResponse::from).toList();
    }
}
