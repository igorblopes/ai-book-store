package com.aibookstore.application.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.aibookstore.application.port.in.SkillUseCase;
import com.aibookstore.application.port.out.SkillRepository;
import com.aibookstore.domain.model.Skill;

public class SkillService implements SkillUseCase {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Skill> listSkills() {
        return skillRepository.findAll().stream().sorted(Comparator.comparing(Skill::name)).toList();
    }

    @Override
    public Optional<Skill> findSkill(String name) {
        return skillRepository.findAll().stream().filter(skill -> skill.name().equals(name)).findFirst();
    }
}
