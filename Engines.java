package com.codexa.engine;

public final class Engines {
    private static final RecommendationEngine ENGINE = new RecommendationEngine();

    private Engines() {
    }

    public static RecommendationEngine shared() {
        return ENGINE;
    }
}
