package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.StudentProfile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class SkillScorer implements Scorer {
    private final List<String> matched = new ArrayList<>();
    private final List<String> missing = new ArrayList<>();

    @Override
    public String name() {
        return "skills";
    }

    @Override
    public double score(StudentProfile student, Internship internship) {
        matched.clear();
        missing.clear();
        Set<String> owned = new HashSet<>();
        for (String skill : student.skills()) {
            owned.add(norm(skill));
        }
        List<String> required = internship.skills();
        if (required.isEmpty()) {
            return 100.0;
        }
        int hits = 0;
        for (String requiredSkill : required) {
            if (owned.contains(norm(requiredSkill))) {
                hits++;
                matched.add(requiredSkill);
            } else {
                missing.add(requiredSkill);
            }
        }
        return (hits * 100.0) / required.size();
    }

    public List<String> matched() {
        return List.copyOf(matched);
    }

    public List<String> missing() {
        return List.copyOf(missing);
    }

    static String norm(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
