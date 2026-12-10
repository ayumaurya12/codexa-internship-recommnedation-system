package com.codexa.servlet;

import com.codexa.dao.InternshipDao;
import com.codexa.engine.Engines;
import com.codexa.exception.AuthException;
import com.codexa.model.Internship;
import com.codexa.model.Role;
import com.codexa.model.User;
import com.codexa.util.InputRules;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public final class InternshipServlet extends ApiServlet {
    private final InternshipDao internships = new InternshipDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Web.require(req);
        List<Internship> rows = internships.listActive();
        Web.json(resp, 200, "{\"internships\":" + array(rows) + "}");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = Web.require(req);
        if (user.role() != Role.RECRUITER) {
            throw new AuthException(403, "Only recruiters can post internships");
        }
        Map<String, Object> json = Json.parseObject(Web.body(req));
        Internship created = internships.create(
                user.id(),
                InputRules.label(Json.text(json, "title"), "Title", 160),
                InputRules.label(Json.text(json, "company"), "Company", 160),
                InputRules.label(Json.text(json, "category"), "Category", 80),
                InputRules.experience(Json.text(json, "experience")),
                InputRules.work(Json.text(json, "workLocation")),
                InputRules.label(Json.text(json, "city"), "City", 80),
                InputRules.stipend(Json.integer(json, "stipend")),
                InputRules.label(Json.text(json, "description"), "Description", 1000),
                InputRules.skills(Json.stringList(json, "skills"), 1));
        Engines.shared().invalidateAll();
        Web.json(resp, 201, internshipJson(created));
    }

    static String array(List<Internship> rows) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(internshipJson(rows.get(i)));
        }
        return sb.append(']').toString();
    }

    static String internshipJson(Internship job) {
        return new Json.Obj()
                .put("id", job.id())
                .put("recruiterId", job.recruiterId())
                .put("title", job.title())
                .put("company", job.companyName())
                .put("category", job.category())
                .put("experience", job.experienceLevel())
                .put("workLocation", job.workLocation())
                .put("city", job.city())
                .put("stipend", job.stipendAmount())
                .put("description", job.description())
                .putRaw("skills", Json.strings(job.skills()))
                .build();
    }
}
