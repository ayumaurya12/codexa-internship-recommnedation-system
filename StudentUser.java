package com.codexa.model;

public final class StudentUser extends User {
    public StudentUser(int id, String name, String email) {
        super(id, name, email, Role.STUDENT);
    }

    @Override
    public String dashboardTitle() {
        return "Internships picked for you";
    }
}
