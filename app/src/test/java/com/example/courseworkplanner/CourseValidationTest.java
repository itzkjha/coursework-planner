package com.example.courseworkplanner;
import org.junit.Test;
import static org.junit.Assert.*;
import com.example.courseworkplanner.util.CourseValidation;
public class CourseValidationTest {
    @Test public void blankFieldsAreRequired() {
        assertEquals(CourseValidation.Problem.REQUIRED, CourseValidation.code("  "));
        assertEquals(CourseValidation.Problem.REQUIRED, CourseValidation.name("\t\n"));
        assertEquals(CourseValidation.Problem.REQUIRED, CourseValidation.code(null));
    }
    @Test public void limitsApplyAfterTrimming() {
        assertEquals(CourseValidation.Problem.NONE, CourseValidation.code("  " + "C".repeat(20) + "  "));
        assertEquals(CourseValidation.Problem.TOO_LONG, CourseValidation.code("C".repeat(21)));
        assertEquals(CourseValidation.Problem.NONE, CourseValidation.name("N".repeat(100)));
        assertEquals(CourseValidation.Problem.TOO_LONG, CourseValidation.name("N".repeat(101)));
    }
}
