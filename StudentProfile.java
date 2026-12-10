package com.codexa.model;

import java.util.List;

public final class StudentProfile {
    private final int studentId;
    private final String name;
    private final String email;
    private final String preferredDomain;
    private final String experienceLevel;
    private final String workPreference;
    private final String targetLocation;
    private final String college;
    private final String bio;
    private final List<String> skills;

    public StudentProfile(int studentId, String name, String email, String preferredDomain,
                          String experienceLevel, String workPreference, String targetLocation,
                          String college, String bio, List<String> skills) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.preferredDomain = preferredDomain;
        this.experienceLevel = experienceLevel;
        this.workPreference = workPreference;
        this.targetLocation = targetLocation;
        this.college = college == null ? "" : college;
        this.bio = bio == null ? "" : bio;
        this.skills = List.copyOf(skills == null ? List.of() : skills);
    }

    public int studentId() {
        return studentId;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String preferredDomain() {
        return preferredDomain;
    }

    public String experienceLevel() {
        return experienceLevel;
    }

    public String workPreference() {
        return workPreference;
    }

    public String targetLocation() {
        return targetLocation;
    }

    public String college() {
        return college;
    }

    public String bio() {
        return bio;
    }

    public List<String> skills() {
        return skills;
    }
}
