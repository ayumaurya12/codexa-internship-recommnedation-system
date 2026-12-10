package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.StudentProfile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class DomainScorer implements Scorer {
    private static final Map<String, Set<String>> RELATED = Map.of(
            "ai/ml", Set.of("data analysis", "data science"),
            "data analysis", Set.of("ai/ml", "data science"),
            "data science", Set.of("ai/ml", "data analysis"),
            "web development", Set.of("design", "backend"),
            "design", Set.of("web development"),
            "backend", Set.of("web development", "testing"),
            "testing", Set.of("backend")
    );

    @Override
    public String name() {
        return "domain";
    }

    @Override
    public double score(StudentProfile student, Internship internship) {
        String preferred = norm(student.preferredDomain());
        String category = norm(internship.category());
        if (preferred.isEmpty()) {
            return 18.0;
        }
        if (preferred.equals(category)) {
            return 100.0;
        }
        Set<String> related = RELATED.getOrDefault(preferred, Set.of());
        if (related.contains(category)) {
            return 55.0;
        }
        if (internship.title() != null && norm(internship.title()).contains(preferred)) {
            return 75.0;
        }
        return 18.0;
    }

    private static String norm(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
