package com.codexa.servlet;

import com.codexa.dao.UserDao;
import com.codexa.engine.Engines;
import com.codexa.exception.AuthException;
import com.codexa.exception.ValidationException;
import com.codexa.model.Role;
import com.codexa.model.StudentProfile;
import com.codexa.model.User;
import com.codexa.util.InputRules;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public final class ProfileServlet extends ApiServlet {
    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = Web.require(req);
        if (user.role() != Role.STUDENT) {
            throw new AuthException(403, "Profiles are for student accounts");
        }
        StudentProfile profile = users.findProfile(user.id());
        if (profile == null) {
            throw new ValidationException("Complete your profile first");
        }
        Web.json(resp, 200, profileJson(profile));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = Web.require(req);
        if (user.role() != Role.STUDENT) {
            throw new AuthException(403, "Profiles are for student accounts");
        }
        Map<String, Object> json = Json.parseObject(Web.body(req));
        users.saveProfile(
                user.id(),
                InputRules.label(Json.text(json, "domain"), "Domain", 80),
                InputRules.experience(Json.text(json, "experience")),
                InputRules.work(Json.text(json, "workPreference")),
                InputRules.label(Json.text(json, "location"), "Location", 80),
                InputRules.optional(Json.text(json, "college"), "College", 160),
                InputRules.optional(Json.text(json, "bio"), "Bio", 500),
                InputRules.skills(Json.stringList(json, "skills"), 1));
        Engines.shared().invalidate(user.id());
        StudentProfile profile = users.findProfile(user.id());
        Web.json(resp, 200, profileJson(profile));
    }

    static String profileJson(StudentProfile profile) {
        return new Json.Obj()
                .put("studentId", profile.studentId())
                .put("name", profile.name())
                .put("email", profile.email())
                .put("domain", profile.preferredDomain())
                .put("experience", profile.experienceLevel())
                .put("workPreference", profile.workPreference())
                .put("location", profile.targetLocation())
                .put("college", profile.college())
                .put("bio", profile.bio())
                .putRaw("skills", Json.strings(profile.skills()))
                .build();
    }
}
