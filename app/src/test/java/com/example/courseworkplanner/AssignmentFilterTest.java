package com.example.courseworkplanner;
import com.example.courseworkplanner.util.AssignmentFilter;
import org.junit.Test;
import static org.junit.Assert.*;
public class AssignmentFilterTest {
    @Test public void boundariesAndCompletion() {
        long today=20779;
        for(long due:new long[]{today-1,today,today+1}) {
            assertTrue(AssignmentFilter.ALL.matches(false,due,today));
            assertTrue(AssignmentFilter.ALL.matches(true,due,today));
            assertEquals(due>=today,AssignmentFilter.UPCOMING.matches(false,due,today));
            assertEquals(due<today,AssignmentFilter.OVERDUE.matches(false,due,today));
            assertFalse(AssignmentFilter.UPCOMING.matches(true,due,today));
            assertFalse(AssignmentFilter.OVERDUE.matches(true,due,today));
            assertTrue(AssignmentFilter.COMPLETED.matches(true,due,today));
            assertFalse(AssignmentFilter.COMPLETED.matches(false,due,today));
        }
    }
    @Test public void savedSelectionFallback() {
        assertEquals(AssignmentFilter.ALL,AssignmentFilter.fromSavedValue(null));
        assertEquals(AssignmentFilter.ALL,AssignmentFilter.fromSavedValue("obsolete"));
        assertEquals(AssignmentFilter.OVERDUE,AssignmentFilter.fromSavedValue("OVERDUE"));
    }
}
