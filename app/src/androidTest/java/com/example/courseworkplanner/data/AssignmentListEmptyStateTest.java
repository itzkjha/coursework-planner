package com.example.courseworkplanner.data;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.MainActivity;
import com.example.courseworkplanner.R;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class AssignmentListEmptyStateTest {
    @Test public void contextualEmptyMessagesInAnIsolatedRepository() throws Exception {
        android.content.Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        PlannerRepository original=PlannerRepository.getInstance(c);
        PlannerDatabase memory=Room.inMemoryDatabaseBuilder(c,PlannerDatabase.class).build();ExecutorService writer=Executors.newSingleThreadExecutor();
        Field instance=PlannerRepository.class.getDeclaredField("instance");instance.setAccessible(true);
        instance.set(null,new PlannerRepository(memory,writer,System::currentTimeMillis));
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.nav_assignments)).perform(click());
            int[] chips={R.id.filter_all,R.id.filter_upcoming,R.id.filter_overdue,R.id.filter_completed};
            int[] messages={R.string.assignment_empty_all,R.string.assignment_empty_upcoming,R.string.assignment_empty_overdue,R.string.assignment_empty_completed};
            for(int i=0;i<chips.length;i++) {
                onView(withId(chips[i])).perform(click());
                long end=System.currentTimeMillis()+5000;final java.util.concurrent.atomic.AtomicBoolean loaded=new java.util.concurrent.atomic.AtomicBoolean();
                while(!loaded.get()&&System.currentTimeMillis()<end) {
                    scenario.onActivity(a->loaded.set(a.findViewById(R.id.assignment_list_empty).getVisibility()==android.view.View.VISIBLE));android.os.SystemClock.sleep(25);
                }
                assertTrue(loaded.get());onView(withId(R.id.assignment_list_empty)).check(matches(withText(messages[i]))).check(matches(isDisplayed()));
                onView(withId(R.id.add_assignment)).check(matches(isEnabled()));
            }
        } finally {instance.set(null,original);writer.shutdown();assertTrue(writer.awaitTermination(5,TimeUnit.SECONDS));memory.close();}
    }
}
