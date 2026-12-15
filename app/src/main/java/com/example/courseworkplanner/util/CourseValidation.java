package com.example.courseworkplanner.util;

/** Shared UI/repository rules, evaluated after trimming whitespace. */
public final class CourseValidation {
    public static final int CODE_MAX = 20, NAME_MAX = 100;
    public enum Problem { NONE, REQUIRED, TOO_LONG }
    private CourseValidation() { }
    public static Problem code(String value) { return check(value, CODE_MAX); }
    public static Problem name(String value) { return check(value, NAME_MAX); }
    private static Problem check(String value, int max) {
        if (value == null || value.trim().isEmpty()) return Problem.REQUIRED;
        return value.trim().length() > max ? Problem.TOO_LONG : Problem.NONE;
    }
}
