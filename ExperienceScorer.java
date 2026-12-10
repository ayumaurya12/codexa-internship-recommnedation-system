package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.StudentProfile;

import java.util.Locale;

public final class ExperienceScorer implements Scorer {
    @Override
    public String name() {
        return "experience";
    }

    @Override
    public double score(StudentProfile student, Internship internship) {
        int studentRank = rank(student.experienceLevel());
        int jobRank = rank(internship.experienceLevel());
        int gap = jobRank - studentRank;
        if (gap <= 0) {
            return 100.0;
        }
        if (gap == 1) {
            return 65.0;
        }
        return 35.0;
    }

    static int rank(String level) {
        if (level == null) {
            return 1;
        }
        return switch (level.trim().toLowerCase(Locale.ROOT)) {
            case "intermediate" -> 2;
            case "advanced" -> 3;
            default -> 1;
        };
    }
}
