package com.aibookstore.adapter.out.skill;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import com.aibookstore.application.port.out.SkillRepository;
import com.aibookstore.domain.model.Skill;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

public class ClasspathSkillRepositoryAdapter implements SkillRepository {

    private final List<Skill> skills;

    public ClasspathSkillRepositoryAdapter(String locationPattern) {
        this(new PathMatchingResourcePatternResolver(), locationPattern);
    }

    ClasspathSkillRepositoryAdapter(ResourcePatternResolver resolver, String locationPattern) {
        try {
            this.skills = Arrays.stream(resolver.getResources(locationPattern))
                    .map(ClasspathSkillRepositoryAdapter::read)
                    .map(SkillMarkdownParser::parse)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load skills from " + locationPattern, e);
        }
    }

    @Override
    public List<Skill> findAll() {
        return skills;
    }

    private static String read(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read skill " + resource, e);
        }
    }
}
