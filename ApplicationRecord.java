package com.codexa.model;

public final class ApplicationRecord {
    private final int id;
    private final int studentId;
    private final String studentName;
    private final String studentEmail;
    private final int internshipId;
    private final String title;
    private final String companyName;
    private final String status;
    private final double matchScore;
    private final String coverNote;

    public ApplicationRecord(int id, int studentId, String studentName, String studentEmail,
                             int internshipId, String title, String companyName, String status,
                             double matchScore, String coverNote) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.internshipId = internshipId;
        this.title = title;
        this.companyName = companyName;
        this.status = status;
        this.matchScore = matchScore;
        this.coverNote = coverNote == null ? "" : coverNote;
    }

    public int id() {
        return id;
    }

    public int studentId() {
        return studentId;
    }

    public String studentName() {
        return studentName;
    }

    public String studentEmail() {
        return studentEmail;
    }

    public int internshipId() {
        return internshipId;
    }

    public String title() {
        return title;
    }

    public String companyName() {
        return companyName;
    }

    public String status() {
        return status;
    }

    public double matchScore() {
        return matchScore;
    }

    public String coverNote() {
        return coverNote;
    }
}
