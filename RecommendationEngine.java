package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.Recommendation;
import com.codexa.model.StudentProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Content-based matcher. Listings are scored on a small thread pool and
 * cached per student until a profile or listing changes.
 */
public final class RecommendationEngine {
    private final Map<Integer, List<Recommendation>> cache = new HashMap<>();

    public List<Recommendation> recommend(StudentProfile student, List<Internship> internships) {
        return recommend(student, internships, CriteriaWeights.standard());
    }

    public List<Recommendation> recommend(StudentProfile student, List<Internship> internships,
                                          CriteriaWeights weights) {
        synchronized (cache) {
            List<Recommendation> hit = cache.get(student.studentId());
            if (hit != null && student.studentId() > 0) {
                return hit;
            }
        }
        List<Recommendation> fresh = scoreAll(student, internships, weights);
        if (student.studentId() > 0) {
            synchronized (cache) {
                cache.put(student.studentId(), fresh);
            }
        }
        return fresh;
    }

    public void invalidate(int studentId) {
        synchronized (cache) {
            cache.remove(studentId);
        }
    }

    public void invalidateAll() {
        synchronized (cache) {
            cache.clear();
        }
    }

    public List<Recommendation> scoreAll(StudentProfile student, List<Internship> internships,
                                         CriteriaWeights weights) {
        if (internships.isEmpty()) {
            return List.of();
        }
        List<Recommendation> results = Collections.synchronizedList(new ArrayList<>());
        int threads = Math.min(4, internships.size());
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (Internship internship : internships) {
                tasks.add(() -> {
                    results.add(score(student, internship, weights));
                    return null;
                });
            }
            pool.invokeAll(tasks);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Recommendation scoring was interrupted", ex);
        } finally {
            pool.shutdown();
        }
        List<Recommendation> ordered = new ArrayList<>(results);
        Collections.sort(ordered);
        return List.copyOf(ordered);
    }

    public Recommendation score(StudentProfile student, Internship internship, CriteriaWeights weights) {
        SkillScorer skills = new SkillScorer();
        double skillScore = skills.score(student, internship);
        double domainScore = new DomainScorer().score(student, internship);
        double experienceScore = new ExperienceScorer().score(student, internship);
        double locationScore = new LocationScorer().score(student, internship);
        double weighted = weights.skills() * skillScore
                + weights.domain() * domainScore
                + weights.experience() * experienceScore
                + weights.location() * locationScore;
        double rounded = Math.round(weighted * 10.0) / 10.0;
        return new Recommendation(internship, rounded, round(skillScore), round(domainScore),
                round(experienceScore), round(locationScore), skills.matched(), skills.missing());
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
