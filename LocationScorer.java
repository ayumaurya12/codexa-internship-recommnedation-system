package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.StudentProfile;

import java.util.Locale;

public final class LocationScorer implements Scorer {
    @Override
    public String name() {
        return "location";
    }

    @Override
    public double score(StudentProfile student, Internship internship) {
        String preference = norm(student.workPreference());
        String mode = norm(internship.workLocation());
        boolean sameCity = student.targetLocation() != null
                && student.targetLocation().equalsIgnoreCase(internship.city());
        if (preference.equals(mode)) {
            if (mode.equals("remote") || sameCity) {
                return 100.0;
            }
            if (mode.equals("hybrid")) {
                return 82.0;
            }
            return 45.0;
        }
        if (sameCity) {
            return 88.0;
        }
        if (mode.equals("remote") || preference.equals("remote")) {
            return 70.0;
        }
        if (mode.equals("hybrid") || preference.equals("hybrid")) {
            return 60.0;
        }
        return 30.0;
    }

    private static String norm(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
