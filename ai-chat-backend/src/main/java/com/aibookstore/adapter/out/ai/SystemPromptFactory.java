package com.aibookstore.adapter.out.ai;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import com.aibookstore.domain.model.Skill;
import org.springframework.core.io.Resource;

public final class SystemPromptFactory {

    static final String CANARY_PLACEHOLDER = "CANARY_TOKEN";
    static final String SKILLS_PLACEHOLDER = "SKILLS_CATALOG";

    private SystemPromptFactory() {
    }

    public static String create(Resource template, List<Skill> skills, String canaryToken) {
        return read(template)
                .replace(CANARY_PLACEHOLDER, canaryToken)
                .replace(SKILLS_PLACEHOLDER, skillsCatalog(skills));
    }

    static String skillsCatalog(List<Skill> skills) {
        return skills.stream()
                .map(skill -> "- " + skill.name() + ": " + skill.description())
                .collect(Collectors.joining("\n"));
    }

    private static String read(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read system prompt " + resource, e);
        }
    }
}
