package com.codexa.servlet;

import com.codexa.dao.ApplicationDao;
import com.codexa.dao.InternshipDao;
import com.codexa.dao.UserDao;
import com.codexa.engine.CriteriaWeights;
import com.codexa.engine.Engines;
import com.codexa.exception.AuthException;
import com.codexa.exception.ValidationException;
import com.codexa.model.Recommendation;
import com.codexa.model.Role;
import com.codexa.model.StudentProfile;
import com.codexa.model.User;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class RecommendationServlet extends ApiServlet {
    private final UserDao users = new UserDao();
    private final InternshipDao internships = new InternshipDao();
    private final ApplicationDao applications = new ApplicationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = Web.require(req);
        if (user.role() != Role.STUDENT) {
            throw new AuthException(403, "Recommendations are available to students");
        }
        String requested = req.getParameter("studentId");
        if (requested != null && !requested.equals(Integer.toString(user.id()))) {
            throw new AuthException(403, "You can only request your own recommendations");
        }
        StudentProfile profile = users.findProfile(user.id());
        if (profile == null) {
            throw new ValidationException("Complete your profile first");
        }
        List<Recommendation> ranked = Engines.shared().recommend(profile, internships.listActive());
        Set<Integer> applied = applications.appliedInternshipIds(user.id());
        CriteriaWeights weights = CriteriaWeights.standard();
        StringBuilder results = new StringBuilder("[");
        for (int i = 0; i < ranked.size(); i++) {
            if (i > 0) {
                results.append(',');
            }
            Recommendation row = ranked.get(i);
            results.append(new Json.Obj()
                    .putRaw("internship", InternshipServlet.internshipJson(row.internship()))
                    .put("matchPercent", row.matchPercent())
                    .put("skillScore", row.skillScore())
                    .put("domainScore", row.domainScore())
                    .put("experienceScore", row.experienceScore())
                    .put("locationScore", row.locationScore())
                    .putRaw("matchedSkills", Json.strings(row.matchedSkills()))
                    .putRaw("missingSkills", Json.strings(row.missingSkills()))
                    .put("applied", applied.contains(row.internship().id()))
                    .build());
        }
        results.append(']');
        String body = new Json.Obj()
                .put("skills", weights.skills())
                .put("domain", weights.domain())
                .put("experience", weights.experience())
                .put("location", weights.location())
                .putRaw("results", results.toString())
                .build();
        Web.json(resp, 200, body);
    }
}
