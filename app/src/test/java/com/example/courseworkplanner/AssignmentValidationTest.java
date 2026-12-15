package com.example.courseworkplanner;
import com.example.courseworkplanner.util.AssignmentValidation;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
public class AssignmentValidationTest {
    @Test public void titleAndNotesBoundaries() {
        assertFalse(AssignmentValidation.title(null));assertFalse(AssignmentValidation.title("  "));
        assertTrue(AssignmentValidation.title("  "+"a".repeat(150)+"  "));
        assertFalse(AssignmentValidation.title("a".repeat(151)));
        assertTrue(AssignmentValidation.notes(null));assertTrue(AssignmentValidation.notes("n".repeat(2000)));
        assertFalse(AssignmentValidation.notes("n".repeat(2001)));
    }
    @Test public void datesAndPriorities() {
        assertFalse(AssignmentValidation.date(null));assertFalse(AssignmentValidation.date(Long.MAX_VALUE));
        assertTrue(AssignmentValidation.date(LocalDate.of(2020,2,29).toEpochDay()));
        assertTrue(AssignmentValidation.date(LocalDate.of(2026,11,29).toEpochDay()));
        for(int p=0;p<3;p++)assertTrue(AssignmentValidation.priority(p));
        assertFalse(AssignmentValidation.priority(-1));assertFalse(AssignmentValidation.priority(3));
    }
}
