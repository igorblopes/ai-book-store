package com.aibookstore.adapter.out.skill;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.aibookstore.domain.model.Skill;

final class SkillMarkdownParser {

    private static final Pattern FRONTMATTER = Pattern.compile("\\A---\\R(.*?)\\R---\\R?(.*)\\z", Pattern.DOTALL);
    private static final Pattern NAME = Pattern.compile("^name:\\s*(.+)$", Pattern.MULTILINE);
    private static final Pattern DESCRIPTION = Pattern.compile("^description:\\s*(.+)$", Pattern.MULTILINE);

    private SkillMarkdownParser() {
    }

    static Skill parse(String content) {
        Matcher matcher = FRONTMATTER.matcher(content.strip());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("SKILL.md must start with a YAML frontmatter");
        }
        String frontmatter = matcher.group(1);
        return new Skill(
                requiredField(NAME, "name", frontmatter),
                requiredField(DESCRIPTION, "description", frontmatter),
                matcher.group(2).strip());
    }

    private static String requiredField(Pattern pattern, String fieldName, String frontmatter) {
        Matcher matcher = pattern.matcher(frontmatter);
        if (!matcher.find()) {
            throw new IllegalArgumentException("SKILL.md is missing the field: " + fieldName);
        }
        return matcher.group(1).strip().replaceAll("^[\"']|[\"']$", "");
    }
}
