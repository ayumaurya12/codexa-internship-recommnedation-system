package com.codexa.model;

public final class RecruiterUser extends User {
    public RecruiterUser(int id, String name, String email) {
        super(id, name, email, Role.RECRUITER);
    }

    @Override
    public String dashboardTitle() {
        return "Roles you are hiring for";
    }
}
