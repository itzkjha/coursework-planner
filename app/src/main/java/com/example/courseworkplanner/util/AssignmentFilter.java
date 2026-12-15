package com.example.courseworkplanner.util;

/** Date filters operate on local epoch days, not timestamps or UTC midnight. */
public enum AssignmentFilter {
    ALL, UPCOMING, OVERDUE, COMPLETED;

    public static AssignmentFilter fromSavedValue(String value) {
        try { return valueOf(value == null ? "ALL" : value); }
        catch (IllegalArgumentException ex) { return ALL; }
    }

    public boolean matches(boolean completed, long dueDay, long today) {
        switch (this) {
            case UPCOMING: return !completed && dueDay >= today;
            case OVERDUE: return !completed && dueDay < today;
            case COMPLETED: return completed;
            default: return true;
        }
    }
}
