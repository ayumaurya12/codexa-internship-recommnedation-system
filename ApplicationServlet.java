package com.codexa.servlet;

import com.codexa.dao.ApplicationDao;
import com.codexa.dao.InternshipDao;
import com.codexa.dao.UserDao;
import com.codexa.engine.CriteriaWeights;
import com.codexa.engine.Engines;
import com.codexa.exception.AuthException;
import com.codexa.exception.ValidationException;
import com.codexa.model.ApplicationRecord;
import com.codexa.model.Internship;
import com.codexa.model.Recommendation;
import com.codexa.model.Role;
import com.codexa.model.StudentProfile;
import com.codexa.model.User;
import com.codexa.util.InputRules;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class ApplicationServlet extends ApiServlet {
    private final ApplicationDao applications = new ApplicationDao();
    private final InternshipDao internships = new InternshipDao();
    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getPathInfo() != null && !"/".equals(req.getPathInfo())) {
            throw new ValidationException("Unknown route");
        }
        User user = Web.require(req);
        List<ApplicationRecord> rows = user.role() == Role.RECRUITER
                ? applications.forRecruiter(user.id())
                : applications.forStudent(user.id());
        Web.json(resp, 200, "{\"applications\":" + array(rows) + "}");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = Web.require(req);
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        Map<String, Object> json = Json.parseObject(Web.body(req));
        if ("/status".equals(path)) {
            updateStatus(user, json, resp);
            return;
        }
        if (!path.isEmpty() && !"/".equals(path)) {
            throw new ValidationException("Unknown route");
        }
        if (user.role() != Role.STUDENT) {
            throw new AuthException(403, "Only students can apply");
        }
        int internshipId = Json.integer(json, "internshipId");
        Internship job = internships.find(internshipId);
        if (job == null) {
            throw new ValidationException("That internship is no longer open");
        }
        StudentProfile profile = users.findProfile(user.id());
        if (profile == null) {
            throw new ValidationException("Complete your profile before applying");
        }
        Recommendation match = Engines.shared().score(profile, job, CriteriaWeights.standard());
        String note = InputRules.optional(Json.text(json, "note"), "Note", 500);
        applications.apply(user.id(), internshipId, match.matchPercent(), note);
        Web.json(resp, 201, new Json.Obj().put("ok", true).put("matchPercent", match.matchPercent()).build());
    }

    private void updateStatus(User user, Map<String, Object> json, HttpServletResponse resp) throws IOException {
        if (user.role() != Role.RECRUITER) {
            throw new AuthException(403, "Only recruiters can update application status");
        }
        int applicationId = Json.integer(json, "applicationId");
        String status = InputRules.status(Json.text(json, "status"));
        if (!applications.updateStatus(user.id(), applicationId, status)) {
            throw new AuthException(403, "That application is not on one of your roles");
        }
        Web.json(resp, 200, "{\"ok\":true}");
    }

    private static String array(List<ApplicationRecord> rows) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            ApplicationRecord row = rows.get(i);
            sb.append(new Json.Obj()
                    .put("id", row.id())
                    .put("studentId", row.studentId())
                    .put("studentName", row.studentName())
                    .put("studentEmail", row.studentEmail())
                    .put("internshipId", row.internshipId())
                    .put("title", row.title())
                    .put("company", row.companyName())
                    .put("status", row.status())
                    .put("matchScore", row.matchScore())
                    .put("note", row.coverNote())
                    .build());
        }
        return sb.append(']').toString();
    }
}
