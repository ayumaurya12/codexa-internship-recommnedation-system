package com.codexa.model;

import java.util.List;

public final class Internship {
    private final int id;
    private final int recruiterId;
    private final String title;
    private final String companyName;
    private final String category;
    private final String experienceLevel;
    private final String workLocation;
    private final String city;
    private final int stipendAmount;
    private final String description;
    private final List<String> skills;

    public Internship(int id, int recruiterId, String title, String companyName, String category,
                      String experienceLevel, String workLocation, String city, int stipendAmount,
                      String description, List<String> skills) {
        this.id = id;
        this.recruiterId = recruiterId;
        this.title = title;
        this.companyName = companyName;
        this.category = category;
        this.experienceLevel = experienceLevel;
        this.workLocation = workLocation;
        this.city = city;
        this.stipendAmount = stipendAmount;
        this.description = description == null ? "" : description;
        this.skills = List.copyOf(skills == null ? List.of() : skills);
    }

    public int id() {
        return id;
    }

    public int recruiterId() {
        return recruiterId;
    }

    public String title() {
        return title;
    }

    public String companyName() {
        return companyName;
    }

    public String category() {
        return category;
    }

    public String experienceLevel() {
        return experienceLevel;
    }

    public String workLocation() {
        return workLocation;
    }

    public String city() {
        return city;
    }

    public int stipendAmount() {
        return stipendAmount;
    }

    public String description() {
        return description;
    }

    public List<String> skills() {
        return skills;
    }
}
