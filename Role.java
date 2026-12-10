package com.codexa.model;

public enum Role {
    STUDENT,
    RECRUITER;

    public static Role parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Role is required");
        }
        return Role.valueOf(raw.trim().toUpperCase());
    }
}
