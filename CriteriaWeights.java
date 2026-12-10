package com.codexa.engine;

import com.codexa.exception.ValidationException;

/**
 * Match % = skills*50 + domain*25 + experience*15 + location*10, by default.
 */
public final class CriteriaWeights {
    private final double skills;
    private final double domain;
    private final double experience;
    private final double location;

    public CriteriaWeights(double skills, double domain, double experience, double location) {
        this.skills = skills;
        this.domain = domain;
        this.experience = experience;
        this.location = location;
        double sum = skills + domain + experience + location;
        if (skills < 0 || domain < 0 || experience < 0 || location < 0 || Math.abs(sum - 1.0) > 0.001) {
            throw new ValidationException("Score weights must be non-negative and sum to 1");
        }
    }

    public static CriteriaWeights standard() {
        return new CriteriaWeights(0.50, 0.25, 0.15, 0.10);
    }

    public double skills() {
        return skills;
    }

    public double domain() {
        return domain;
    }

    public double experience() {
        return experience;
    }

    public double location() {
        return location;
    }
}
