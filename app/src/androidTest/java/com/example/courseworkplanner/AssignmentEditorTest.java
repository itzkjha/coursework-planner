package com.example.courseworkplanner;

import android.app.Application;
import android.content.Intent;
import android.database.Cursor;
import android.view.View;
import androidx.lifecycle.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.data.*;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.ui.*;
import com.example.courseworkplanner.viewmodel.AssignmentEditViewModel;
import com.google.android.material.textfield.TextInputLayout;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import org.junit.*;
import org.junit.runner.RunWith;
import org.hamcrest.*;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class AssignmentEditorTest {
    private PlannerDatabase db;
    private long courseId,assignmentId;
    private String token;
    private ActivityScenario<AssignmentEditActivity> scenario;
    private android.content.Context context;
    @Before public void setup() {
        context=InstrumentationRegistry.getInstrumentation().getTargetContext();db=PlannerDatabase.getInstance(context);
        token="S8"+UUID.randomUUID().toString().substring(0,8);
        Course c=new Course();c.code=token;c.name="Isolated editor test";courseId=db.courseDao().insert(c);
    }
    @After public void cleanup() {
        if(scenario!=null)scenario.close();
        // Delete only this test's exact assignment titles and course ID, never saved user records.
        db.query("SELECT 1",null).close();
        try(Cursor c=db.query("SELECT id FROM assignments WHERE courseId = ?",new Object[]{courseId})) {
            while(c.moveToNext())db.assignmentDao().delete(c.getLong(0));
        }
        db.courseDao().deleteUnused(courseId);
    }
    private void launch(long id) {
        Intent intent=new Intent(context,AssignmentEditActivity.class);
        if(id!=0)intent.putExtra(AssignmentEditActivity.EXTRA_ID,id);
        scenario=ActivityScenario.launch(intent);
        waitFor(() -> {AtomicBoolean ready=new AtomicBoolean();scenario.onActivity(a -> ready.set(!a.model().loading()));return ready.get();});
    }
    private static void waitFor(BooleanSupplier condition) {
        long end=System.currentTimeMillis()+10000;
        while(System.currentTimeMillis()<end) {if(condition.getAsBoolean())return;android.os.SystemClock.sleep(30);}
        assertTrue("Timed out waiting for editor/database",condition.getAsBoolean());
    }
    private long find() {
        try(Cursor c=db.query("SELECT id FROM assignments WHERE courseId = ? ORDER BY id DESC",new Object[]{courseId})) {return c.moveToFirst()?c.getLong(0):0;}
    }
    private void fill() {
        onView(withId(R.id.assignment_title_input)).perform(replaceText("  "+token+" task  "));closeSoftKeyboard();
        onView(withId(R.id.assignment_course_button)).perform(scrollTo(),click());
        onView(withText(token+" — Isolated editor test")).perform(click());
        onView(withId(R.id.assignment_date_button)).perform(scrollTo(),click());
        onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.assignment_priority_button)).perform(scrollTo(),click());onView(withText("High")).perform(click());
        onView(withId(R.id.assignment_notes_input)).perform(scrollTo(),replaceText("Draft notes"));closeSoftKeyboard();
    }
    private void save() {onView(withId(R.id.assignment_save)).perform(scrollTo(),click());}
    private long seed(boolean completed) {
        Assignment a=new Assignment();a.courseId=courseId;a.title=token+" existing";a.dueEpochDay=LocalDate.now().minusDays(1).toEpochDay();a.completed=completed;a.createdAt=100;a.updatedAt=200;
        assignmentId=db.assignmentDao().insert(a);return assignmentId;
    }
    @Test public void createSelectionsAndPersistence() {
        launch(0);fill();save();waitFor(() -> find()>0);assignmentId=find();
        Assignment a=db.assignmentDao().getById(assignmentId);
        assertEquals(token+" task",a.title);assertEquals(courseId,a.courseId);assertEquals(2,a.priority);
        assertEquals(LocalDate.now().toEpochDay(),a.dueEpochDay);assertEquals("Draft notes",a.notes);
        assertFalse(a.completed);assertTrue(a.createdAt>0);assertEquals(a.createdAt,a.updatedAt);
        scenario.close();launch(assignmentId);
        onView(withId(R.id.assignment_title_input)).check(matches(withText(token+" task")));
    }
    @Test public void editPreservesIdentityCreatedAndCompletion() {
        seed(true);launch(assignmentId);
        onView(withId(R.id.assignment_title_input)).perform(replaceText(token+" edited"));closeSoftKeyboard();save();
        waitFor(() -> db.assignmentDao().getById(assignmentId).title.equals(token+" edited"));
        Assignment a=db.assignmentDao().getById(assignmentId);
        assertEquals(assignmentId,a.id);assertEquals(100,a.createdAt);assertTrue(a.updatedAt>200);assertTrue(a.completed);
    }
    @Test public void unsavedDraftAndCanceledDiscardSurviveRecreation() {
        launch(0);fill();scenario.recreate();
        onView(withId(R.id.assignment_title_input)).check(matches(withText("  "+token+" task  ")));
        scenario.onActivity(a -> {assertEquals(courseId,a.model().courseId());assertEquals(2,a.model().priority());assertNotNull(a.model().day());});
        pressBack();onView(withText(R.string.assignment_discard_title)).check(matches(isDisplayed()));
        scenario.recreate();onView(withId(android.R.id.button2)).perform(click());
        onView(withId(R.id.assignment_notes_input)).perform(scrollTo()).check(matches(withText("Draft notes")));
        save();waitFor(() -> find()>0);assignmentId=find();
    }
    private static Matcher<View> error(int message) {
        return new TypeSafeMatcher<View>() {
            @Override public boolean matchesSafely(View v) {return v instanceof TextInputLayout && v.getContext().getString(message).contentEquals(((TextInputLayout)v).getError()==null?"":((TextInputLayout)v).getError());}
            @Override public void describeTo(Description d) {d.appendText("field validation error");}
        };
    }
    @Test public void blankTitleMissingSelectionsAndLengthValidation() {
        launch(0);save();
        onView(withId(R.id.assignment_title_field)).check(matches(error(R.string.assignment_title_required)));
        onView(withId(R.id.assignment_course_error)).check(matches(withText(R.string.assignment_course_required)));
        onView(withId(R.id.assignment_date_error)).check(matches(withText(R.string.assignment_date_required)));
        onView(withId(R.id.assignment_title_input)).perform(scrollTo(),replaceText("x".repeat(151)));closeSoftKeyboard();
        onView(withId(R.id.assignment_notes_input)).perform(scrollTo(),replaceText("n".repeat(2001)));closeSoftKeyboard();save();
        onView(withId(R.id.assignment_title_field)).check(matches(error(R.string.assignment_title_long)));
        onView(withId(R.id.assignment_notes_field)).check(matches(error(R.string.assignment_notes_long)));
        assertEquals(0,find());
    }
    @Test public void confirmedAndCanceledDelete() {
        seed(false);launch(assignmentId);openActionBarOverflowOrOptionsMenu(context);onView(withText(R.string.delete)).perform(click());
        onView(withId(android.R.id.button2)).perform(click());assertNotNull(db.assignmentDao().getById(assignmentId));
        openActionBarOverflowOrOptionsMenu(context);onView(withText(R.string.delete)).perform(click());scenario.recreate();
        onView(withId(android.R.id.button1)).perform(click());waitFor(() -> db.assignmentDao().getById(assignmentId)==null);
    }
    @Test public void deletedCourseAndMissingAssignmentAreHandled() {
        launch(0);fill();assertEquals(1,db.courseDao().deleteUnused(courseId));
        waitFor(() -> {AtomicBoolean invalid=new AtomicBoolean();scenario.onActivity(a -> invalid.set(!a.model().validCourse()));return invalid.get();});
        save();assertEquals(0,find());scenario.close();launch(Long.MAX_VALUE);
        onView(withId(R.id.assignment_editor_error)).check(matches(withText(R.string.assignment_missing)));
        onView(withId(R.id.assignment_save)).check(matches(org.hamcrest.Matchers.not(isEnabled())));
    }
    @Test public void duplicateSaveAndDraftReemission() {
        seed(false);launch(assignmentId);
        onView(withId(R.id.assignment_title_input)).perform(replaceText(token+" unsaved"));closeSoftKeyboard();
        Assignment a=db.assignmentDao().getById(assignmentId);a.notes="External update";db.assignmentDao().update(a);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        onView(withId(R.id.assignment_title_input)).check(matches(withText(token+" unsaved")));
        scenario.close();launch(0);fill();
        scenario.onActivity(activity -> {activity.model().save();activity.model().save();});
        waitFor(() -> find()!=assignmentId);long inserted=find();
        try(Cursor c=db.query("SELECT COUNT(*) FROM assignments WHERE courseId = ?",new Object[]{courseId})) {assertTrue(c.moveToFirst());assertEquals(2,c.getInt(0));}
        assertTrue(inserted>assignmentId);
    }
}
