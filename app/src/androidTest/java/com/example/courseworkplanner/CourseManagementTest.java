package com.example.courseworkplanner;

import android.database.Cursor;
import android.view.View;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ListAdapter;
import com.example.courseworkplanner.data.PlannerDatabase;
import com.example.courseworkplanner.model.Course;
import com.google.android.material.textfield.TextInputLayout;
import org.junit.*;
import org.junit.runner.RunWith;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static org.junit.Assert.*;

/** UI records use unique test-owned codes; cleanup only removes those unused courses. */
@RunWith(AndroidJUnit4.class)
public class CourseManagementTest {
    private String code;
    private ActivityScenario<MainActivity> scenario;
    private PlannerDatabase db;
    private long fixtureAssignment;
    @Before public void setup() {
        code="T7" + UUID.randomUUID().toString().substring(0,8);
        db=PlannerDatabase.getInstance(InstrumentationRegistry.getInstrumentation().getTargetContext());
        scenario=ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.nav_courses)).perform(click());
        waitFor(() -> {
            AtomicBoolean ready=new AtomicBoolean();
            scenario.onActivity(a -> ready.set(a.findViewById(R.id.course_loading).getVisibility()==View.GONE));
            return ready.get();
        });
    }
    @After public void cleanup() {
        if (scenario!=null) scenario.close();
        if (fixtureAssignment > 0) db.assignmentDao().delete(fixtureAssignment);
        // The two exact random codes belong only to this test; never clear the app DB.
        for (String key:new String[]{code,code+"E"}) {
            long id=id(key); if(id>0) db.courseDao().deleteUnused(id);
        }
    }
    private long id(String key) {
        try (Cursor c=db.query("SELECT id FROM courses WHERE code = ?",new Object[]{key})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        }
    }
    private void waitFor(BooleanSupplier condition) {
        long end=System.currentTimeMillis()+15000;
        while(System.currentTimeMillis()<end) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            if(condition.getAsBoolean()) return;
            try { Thread.sleep(30); } catch(InterruptedException ex) { throw new AssertionError(ex); }
        }
        fail("Timed out waiting for committed course/UI update");
    }
    private void waitRow(String key,boolean present) {
        waitFor(() -> {
            AtomicBoolean match=new AtomicBoolean();
            scenario.onActivity(a -> {
                RecyclerView list=a.findViewById(R.id.course_list);
                ListAdapter<?,?> adapter=(ListAdapter<?,?>)list.getAdapter();
                boolean found=false;
                for(Object row:adapter.getCurrentList()) if(((Course)row).code.equals(key)) found=true;
                match.set(found==present);
            });
            return match.get();
        });
    }
    private void add() {
        onView(withId(R.id.add_course)).perform(click());
        onView(withId(R.id.course_code_input)).perform(replaceText(code));
        onView(withId(R.id.course_name_input)).perform(replaceText("Course test"));
        closeSoftKeyboard();onView(withId(android.R.id.button1)).perform(click());
        waitFor(() -> id(code)>0);waitRow(code,true);
    }
    private void rowAction(String action,String key) {
        // Locate the row by accessibility description; list can contain unrelated user courses.
        scenario.onActivity(a -> {
            RecyclerView list=a.findViewById(R.id.course_list);
            ListAdapter<?,?> adapter=(ListAdapter<?,?>)list.getAdapter();
            for(int i=0;i<adapter.getItemCount();i++) if(((Course)adapter.getCurrentList().get(i)).code.equals(key)) list.scrollToPosition(i);
        });
        onView(withContentDescription(action+" course "+key)).perform(click());
    }
    @Test public void addEditCancelDeleteAndPersistWithStableId() {
        add();long original=id(code);
        rowAction("Edit",code);
        onView(withId(R.id.course_code_input)).check(matches(withText(code)));
        onView(withId(R.id.course_name_input)).perform(replaceText("Edited course"));
        onView(withId(R.id.course_code_input)).perform(replaceText(code+"E"));
        closeSoftKeyboard();onView(withId(android.R.id.button1)).perform(click());
        waitFor(() -> id(code+"E")==original);waitRow(code+"E",true);
        assertEquals(0,id(code));assertEquals("Edited course",db.courseDao().getById(original).name);
        scenario.close();scenario=ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.nav_courses)).perform(click());waitRow(code+"E",true);
        rowAction("Delete",code+"E");
        onView(withId(android.R.id.button2)).perform(click());assertNotNull(db.courseDao().getById(original));
        rowAction("Delete",code+"E");onView(withId(android.R.id.button1)).perform(click());
        waitFor(() -> db.courseDao().getById(original)==null);waitRow(code+"E",false);
    }
    private static org.hamcrest.Matcher<View> error(String text) {
        return new TypeSafeMatcher<View>() {
            @Override public boolean matchesSafely(View v) {
                return v instanceof TextInputLayout && text.contentEquals(((TextInputLayout)v).getError()==null ? "" : ((TextInputLayout)v).getError());
            }
            @Override public void describeTo(Description d) { d.appendText("TextInputLayout error "+text); }
        };
    }
    @Test public void requiredAndLengthErrorsKeepDialogOpen() {
        onView(withId(R.id.add_course)).perform(click());
        onView(withId(R.id.course_code_input)).perform(replaceText("   "));
        onView(withId(R.id.course_name_input)).perform(replaceText("  "));
        closeSoftKeyboard();onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.course_code_field)).check(matches(error("Enter a course code.")));
        onView(withId(R.id.course_name_field)).check(matches(error("Enter a course name.")));
        onView(withId(R.id.course_code_input)).perform(replaceText("C".repeat(21)));
        onView(withId(R.id.course_name_input)).perform(replaceText("N".repeat(101)));
        closeSoftKeyboard();onView(withId(android.R.id.button1)).perform(click());
        onView(withId(R.id.course_code_field)).check(matches(error("Use 20 characters or fewer.")));
        onView(withId(R.id.course_name_field)).check(matches(error("Use 100 characters or fewer.")));
        onView(withId(android.R.id.button2)).perform(click());assertEquals(0,id(code));
    }
    @Test public void dialogDraftSurvivesRecreationAndSavesOnce() {
        onView(withId(R.id.add_course)).perform(click());
        onView(withId(R.id.course_code_input)).perform(replaceText(code));
        onView(withId(R.id.course_name_input)).perform(replaceText("Draft survives rotation"));
        closeSoftKeyboard();scenario.recreate();
        onView(withId(R.id.course_code_input)).check(matches(withText(code)));
        onView(withId(R.id.course_name_input)).check(matches(withText("Draft survives rotation")));
        onView(withId(android.R.id.button1)).perform(click());waitFor(() -> id(code)>0);waitRow(code,true);
        long original=id(code);scenario.recreate();waitRow(code,true);
        try(Cursor c=db.query("SELECT COUNT(*) FROM courses WHERE code = ?",new Object[]{code})) {
            assertTrue(c.moveToFirst());assertEquals(1,c.getInt(0));
        }
        assertEquals(original,id(code));
    }
    @Test public void referencedCourseCannotBeDeletedAndExplainsWhy() {
        add();long courseId=id(code);
        com.example.courseworkplanner.model.Assignment fixture=new com.example.courseworkplanner.model.Assignment();
        fixture.courseId=courseId;fixture.title="Isolated Step 7 reference test";fixture.dueEpochDay=0;
        fixtureAssignment=db.assignmentDao().insert(fixture);
        rowAction("Delete",code);onView(withId(android.R.id.button1)).perform(click());
        waitFor(() -> {
            AtomicBoolean shown=new AtomicBoolean();
            scenario.onActivity(a -> {
                androidx.fragment.app.DialogFragment dialog=(androidx.fragment.app.DialogFragment)a.getSupportFragmentManager().findFragmentByTag("delete_course");
                if(dialog!=null && dialog.getDialog()!=null) {
                    android.widget.TextView message=dialog.getDialog().findViewById(android.R.id.message);
                    shown.set(message!=null && a.getString(R.string.course_in_use).contentEquals(message.getText()));
                }
            });return shown.get();
        });
        onView(withText(R.string.course_in_use)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button1)).check(matches(org.hamcrest.Matchers.not(isEnabled())));
        assertNotNull(db.courseDao().getById(courseId));assertNotNull(db.assignmentDao().getById(fixtureAssignment));
        onView(withId(android.R.id.button2)).perform(click());
    }
    @Test public void editingAlreadyDeletedCourseShowsError() {
        add();long courseId=id(code);rowAction("Edit",code);
        assertEquals(1,db.courseDao().deleteUnused(courseId));
        onView(withId(R.id.course_name_input)).perform(replaceText("Cannot update deleted course"));
        closeSoftKeyboard();onView(withId(android.R.id.button1)).perform(click());
        waitFor(() -> {
            AtomicBoolean shown=new AtomicBoolean();
            scenario.onActivity(a -> {
                androidx.fragment.app.DialogFragment dialog=(androidx.fragment.app.DialogFragment)a.getSupportFragmentManager().findFragmentByTag("course_editor");
                if(dialog!=null && dialog.getDialog()!=null) {
                    android.widget.TextView error=dialog.getDialog().findViewById(R.id.course_dialog_error);
                    shown.set(error!=null && error.getVisibility()==View.VISIBLE);
                }
            });return shown.get();
        });
        onView(withId(R.id.course_dialog_error)).check(matches(withText(R.string.course_missing)));
        onView(withId(android.R.id.button1)).check(matches(org.hamcrest.Matchers.not(isEnabled())));
        onView(withId(android.R.id.button2)).perform(click());assertEquals(0,id(code));
    }
    @Test public void viewModelRejectsDuplicatePendingSave() {
        java.util.concurrent.atomic.AtomicReference<com.example.courseworkplanner.viewmodel.CourseViewModel> model=new java.util.concurrent.atomic.AtomicReference<>();
        androidx.lifecycle.Observer<com.example.courseworkplanner.util.OperationResult<?>> observer=result -> { };
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            model.set(new com.example.courseworkplanner.viewmodel.CourseViewModel(
                    (android.app.Application)InstrumentationRegistry.getInstrumentation().getTargetContext().getApplicationContext()));
            model.get().operation().observeForever(observer);
            model.get().save(0,code,"One pending save");
            model.get().save(0,code,"Second call must be ignored");
        });
        try {
            waitFor(() -> {
                AtomicBoolean done=new AtomicBoolean();
                InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> done.set(
                        model.get().operation().getValue()!=null && model.get().operation().getValue().status==com.example.courseworkplanner.util.OperationResult.Status.SUCCESS));
                return done.get();
            });
            try(Cursor c=db.query("SELECT COUNT(*) FROM courses WHERE code = ?",new Object[]{code})) {
                assertTrue(c.moveToFirst());assertEquals(1,c.getInt(0));
            }
            assertEquals("One pending save",db.courseDao().getById(id(code)).name);
        } finally { InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> model.get().operation().removeObserver(observer)); }
    }

}
