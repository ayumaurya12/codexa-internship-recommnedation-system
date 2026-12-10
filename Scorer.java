package com.codexa.engine;

import com.codexa.model.Internship;
import com.codexa.model.StudentProfile;

public interface Scorer {
    String name();

    double score(StudentProfile student, Internship internship);
}
