package com.codexa.util;

import com.codexa.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class InputRules {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,119}$");
    private static final Set<String> EXPERIENCE = Set.of("Beginner", "Intermediate", "Advanced");
    private static final Set<String> WORK = Set.of("Remote", "Hybrid", "Onsite");
    private static final Set<String> STATUS = Set.of("PENDING", "SHORTLISTED", "REJECTED");

    private InputRules() {
    }

    public static String name(String value) {
        String cleaned = required(value, "Name", 120);
        if (!NAME.matcher(cleaned).matches()) {
            throw new ValidationException("Name can use letters, spaces, apostrophes and hyphens");
        }
        return cleaned;
    }

    public static String email(String value) {
        String cleaned = required(value, "Email", 180).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(cleaned).matches()) {
            throw new ValidationException("Enter a valid email address");
        }
        return cleaned;
    }

    public static String password(String value) {
        if (value == null || value.length() < 8 || value.length() > 72) {
            throw new ValidationException("Password must be 8 to 72 characters");
        }
        boolean letter = false;
        boolean digit = false;
        for (char c : value.toCharArray()) {
            if (Character.isLetter(c)) {
                letter = true;
            }
            if (Character.isDigit(c)) {
                digit = true;
            }
        }
        if (!letter || !digit) {
            throw new ValidationException("Password needs at least one letter and one digit");
        }
        return value;
    }

    public static String experience(String value) {
        return oneOf(value, "Experience", EXPERIENCE);
    }

    public static String work(String value) {
        return oneOf(value, "Work preference", WORK);
    }

    public static String status(String value) {
        if (value == null) {
            throw new ValidationException("Status is required");
        }
        String upper = value.trim().toUpperCase(Locale.ROOT);
        if (!STATUS.contains(upper)) {
            throw new ValidationException("Status must be PENDING, SHORTLISTED or REJECTED");
        }
        return upper;
    }

    public static String label(String value, String field, int max) {
        return required(value, field, max);
    }

    public static String optional(String value, String field, int max) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String cleaned = value.trim();
        if (cleaned.length() > max) {
            throw new ValidationException(field + " must be " + max + " characters or fewer");
        }
        return cleaned;
    }

    public static int stipend(int value) {
        if (value < 0 || value > 200000) {
            throw new ValidationException("Stipend must be between 0 and 200000");
        }
        return value;
    }

    public static List<String> skills(List<String> raw, int minimum) {
        List<String> cleaned = new ArrayList<>();
        for (String skill : raw) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            String item = skill.trim();
            if (item.length() > 40) {
                throw new ValidationException("Each skill must be 40 characters or fewer");
            }
            if (!cleaned.contains(item)) {
                cleaned.add(item);
            }
        }
        if (cleaned.size() < minimum) {
            throw new ValidationException("Add at least " + minimum + " skill");
        }
        if (cleaned.size() > 12) {
            throw new ValidationException("You can list up to 12 skills");
        }
        return List.copyOf(cleaned);
    }

    private static String oneOf(String value, String field, Set<String> allowed) {
        String cleaned = required(value, field, 30);
        for (String option : allowed) {
            if (option.equalsIgnoreCase(cleaned)) {
                return option;
            }
        }
        throw new ValidationException(field + " is not a supported value");
    }

    private static String required(String value, String field, int max) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required");
        }
        String cleaned = value.trim();
        if (cleaned.length() > max) {
            throw new ValidationException(field + " must be " + max + " characters or fewer");
        }
        return cleaned;
    }
}
