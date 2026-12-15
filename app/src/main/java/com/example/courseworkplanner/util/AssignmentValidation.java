package com.example.courseworkplanner.util;
import java.time.LocalDate;
import java.time.DateTimeException;
public final class AssignmentValidation {
    private AssignmentValidation() { }
    public static boolean title(String text) { return text != null && !text.trim().isEmpty() && text.trim().length() <= 150; }
    public static boolean notes(String text) { return text == null || text.length() <= 2000; }
    public static boolean date(Long day) {
        if (day == null) return false;
        try { int year=LocalDate.ofEpochDay(day).getYear(); return year>=1 && year<=9999; }
        catch (DateTimeException ex) { return false; }
    }
    public static boolean priority(int value) { return value >= 0 && value <= 2; }
}
