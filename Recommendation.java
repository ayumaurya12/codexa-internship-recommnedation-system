package com.codexa.model;

import java.util.List;

public final class Recommendation implements Comparable<Recommendation> {
    private final Internship internship;
    private final double matchPercent;
    private final double skillScore;
    private final double domainScore;
    private final double experienceScore;
    private final double locationScore;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;

    public Recommendation(Internship internship, double matchPercent, double skillScore,
                          double domainScore, double experienceScore, double locationScore,
                          List<String> matchedSkills, List<String> missingSkills) {
        this.internship = internship;
        this.matchPercent = matchPercent;
        this.skillScore = skillScore;
        this.domainScore = domainScore;
        this.experienceScore = experienceScore;
        this.locationScore = locationScore;
        this.matchedSkills = List.copyOf(matchedSkills);
        this.missingSkills = List.copyOf(missingSkills);
    }

    public Internship internship() {
        return internship;
    }

    public double matchPercent() {
        return matchPercent;
    }

    public double skillScore() {
        return skillScore;
    }

    public double domainScore() {
        return domainScore;
    }

    public double experienceScore() {
        return experienceScore;
    }

    public double locationScore() {
        return locationScore;
    }

    public List<String> matchedSkills() {
        return matchedSkills;
    }

    public List<String> missingSkills() {
        return missingSkills;
    }

    @Override
    public int compareTo(Recommendation other) {
        int byScore = Double.compare(other.matchPercent, this.matchPercent);
        if (byScore != 0) {
            return byScore;
        }
        return this.internship.title().compareToIgnoreCase(other.internship.title());
    }
}
