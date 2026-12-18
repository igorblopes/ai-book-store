package com.aibookstore.application.port.out;

import java.util.List;

import com.aibookstore.domain.model.Skill;

public interface SkillRepository {

    List<Skill> findAll();
}
