package com.example.courseworkplanner.data;

import android.content.*;
import android.content.res.Configuration;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import androidx.core.graphics.ColorUtils;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.MainActivity;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.ui.AssignmentEditActivity;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

/** UI edge cases run only against an in-memory repository, never the saved coursework. */
@RunWith(AndroidJUnit4.class)
public class UiQualityTest {
    private Context context;
    private PlannerDatabase memory;
    private PlannerRepository original;
    private ExecutorService writer;
    private Field instance;
    private ActivityScenario<MainActivity> main;
    private ActivityScenario<AssignmentEditActivity> editor;
    @Before public void setup() throws Exception {
        context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        original=PlannerRepository.getInstance(context);
        memory=Room.inMemoryDatabaseBuilder(context,PlannerDatabase.class).build();
        writer=Executors.newSingleThreadExecutor();
        instance=PlannerRepository.class.getDeclaredField("instance");instance.setAccessible(true);
        instance.set(null,new PlannerRepository(memory,writer,System::currentTimeMillis));
    }
    @After public void cleanup() throws Exception {
        if(editor!=null)editor.close();if(main!=null)main.close();instance.set(null,original);
        writer.shutdown();assertTrue(writer.awaitTermination(5,TimeUnit.SECONDS));memory.close();
    }
    private static void waitFor(BooleanSupplier condition) {
        long end=System.currentTimeMillis()+8000;
        while(System.currentTimeMillis()<end) {if(condition.getAsBoolean())return;android.os.SystemClock.sleep(25);}
        assertTrue("UI did not reach expected state",condition.getAsBoolean());
    }
    private void launchEditor() {
        editor=ActivityScenario.launch(new Intent(context,AssignmentEditActivity.class));
        waitFor(()->{AtomicBoolean ready=new AtomicBoolean();editor.onActivity(a->ready.set(!a.model().loading()));return ready.get();});
    }
    @Test public void emptyCoursesAndNoCourseEditorOfferRecoverableNavigation() {
        main=ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.nav_courses)).perform(click());
        waitFor(()->{AtomicBoolean ready=new AtomicBoolean();main.onActivity(a->ready.set(a.findViewById(R.id.course_empty).getVisibility()==View.VISIBLE));return ready.get();});
        onView(withText(R.string.no_courses)).check(matches(isDisplayed()));
        launchEditor();closeSoftKeyboard();
        onView(withId(R.id.assignment_no_courses)).check(matches(isDisplayed()));
        onView(withId(R.id.assignment_save)).perform(scrollTo()).check(matches(org.hamcrest.Matchers.not(isEnabled())));
        onView(withId(R.id.assignment_go_courses)).perform(scrollTo(),click());
        onView(withId(R.id.add_course)).check(matches(isDisplayed()));
        assertEquals(0,memory.courseDao().countAssignments(1));
    }
    @Test public void priorityHasAccessibleTextAndDraftSurvivesRecreation() {
        Course course=new Course();course.code="S11";course.name="UI quality";memory.courseDao().insert(course);
        launchEditor();onView(withId(R.id.assignment_title_input)).perform(replaceText("Unsaved quality draft"));closeSoftKeyboard();
        onView(withId(R.id.assignment_priority_button)).perform(scrollTo());
        editor.onActivity(a->{
            View v=a.findViewById(R.id.assignment_priority_button);AccessibilityNodeInfo node=v.createAccessibilityNodeInfo();
            assertEquals("Priority: Medium",node.getText().toString());assertTrue(node.isClickable());assertTrue(node.isEnabled());
            assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE,v.getAccessibilityLiveRegion());
            assertTrue(v.getHeight()/a.getResources().getDisplayMetrics().density>=48);
        });
        onView(withId(R.id.assignment_priority_button)).perform(click());onView(withText("High")).perform(click());
        editor.recreate();closeSoftKeyboard();
        onView(withId(R.id.assignment_priority_button)).perform(scrollTo()).check(matches(withText("Priority: High")));
        onView(withId(R.id.assignment_title_input)).perform(scrollTo()).check(matches(withText("Unsaved quality draft")));
        pressBack();onView(withText(R.string.assignment_discard_title)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button2)).perform(click());
        onView(withId(R.id.assignment_title_input)).check(matches(withText("Unsaved quality draft")));
    }
    @Test public void courseDialogKeyboardAndRecreationKeepActionsAndDraft() {
        main=ActivityScenario.launch(MainActivity.class);onView(withId(R.id.nav_courses)).perform(click());
        onView(withId(R.id.add_course)).perform(click());
        onView(withId(R.id.course_code_input)).perform(replaceText("S11"));
        onView(withId(R.id.course_name_input)).perform(replaceText("Unsaved course quality draft"),click());
        onView(withId(android.R.id.button1)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button2)).check(matches(isDisplayed()));
        main.recreate();closeSoftKeyboard();
        onView(withId(R.id.course_code_input)).check(matches(withText("S11")));
        onView(withId(R.id.course_name_input)).check(matches(withText("Unsaved course quality draft")));
        onView(withId(android.R.id.button2)).perform(click());
        onView(withId(R.id.add_course)).check(matches(isDisplayed()));
        try(android.database.Cursor c=memory.query("SELECT COUNT(*) FROM courses",null)) {assertTrue(c.moveToFirst());assertEquals(0,c.getInt(0));}
    }
    @Test public void textPaletteMeetsContrastInBothThemes() {
        for(int mode:new int[]{Configuration.UI_MODE_NIGHT_NO,Configuration.UI_MODE_NIGHT_YES}) {
            Configuration configuration=new Configuration(context.getResources().getConfiguration());
            configuration.uiMode=(configuration.uiMode&~Configuration.UI_MODE_NIGHT_MASK)|mode;
            Context themed=context.createConfigurationContext(configuration);
            for(int text:new int[]{R.color.planner_title,R.color.planner_body,R.color.planner_status})
                for(int surface:new int[]{R.color.planner_background,R.color.planner_surface})
                    assertTrue("Text palette contrast below 4.5:1",ColorUtils.calculateContrast(themed.getColor(text),themed.getColor(surface))>=4.5);
        }
    }
}
