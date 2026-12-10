package com.codexa.model;

/**
 * Shared account type. Students and recruiters specialise this class.
 */
public abstract class User {
    private final int id;
    private final String name;
    private final String email;
    private final Role role;

    protected User(int id, String name, String email, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public abstract String dashboardTitle();

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public Role role() {
        return role;
    }

    public static User of(int id, String name, String email, Role role) {
        if (role == Role.RECRUITER) {
            return new RecruiterUser(id, name, email);
        }
        return new StudentUser(id, name, email);
    }
}
