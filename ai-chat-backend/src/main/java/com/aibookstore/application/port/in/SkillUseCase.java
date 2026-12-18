package com.aibookstore.application.port.in;

import java.util.List;
import java.util.Optional;

import com.aibookstore.domain.model.Skill;

public interface SkillUseCase {

    List<Skill> listSkills();

    Optional<Skill> findSkill(String name);
}
