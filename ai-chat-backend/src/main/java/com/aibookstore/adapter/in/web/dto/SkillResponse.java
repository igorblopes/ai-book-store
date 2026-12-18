package com.aibookstore.adapter.in.web.dto;

import com.aibookstore.domain.model.Skill;

public record SkillResponse(String name, String description) {

    public static SkillResponse from(Skill skill) {
        return new SkillResponse(skill.name(), skill.description());
    }
}
