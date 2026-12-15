package com.example.courseworkplanner;

import android.database.Cursor;
import android.view.View;
import android.content.pm.ActivityInfo;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseworkplanner.data.PlannerDatabase;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.ui.AssignmentAdapter;
import com.example.courseworkplanner.viewmodel.AssignmentListViewModel;
import com.google.android.material.card.MaterialCardView;
import org.junit.*;
import org.junit.runner.RunWith;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

@RunWith(AndroidJUnit4.class)
public class AssignmentListTest {
    private PlannerDatabase db;
    private ActivityScenario<MainActivity> scenario;
    private long course,today;
    private String token;
    private Assignment protectedAssignment;
    @Before public void setup() {
        db=PlannerDatabase.getInstance(InstrumentationRegistry.getInstrumentation().getTargetContext());
        protectedAssignment=db.assignmentDao().getById(15);
        today=LocalDate.now().toEpochDay();token="S9"+UUID.randomUUID().toString().substring(0,7);
        Course c=new Course();c.code=token;c.name="Isolated list tests";course=db.courseDao().insert(c);
    }
    @After public void cleanup() {
        if(scenario!=null)scenario.close();
        List<Long> own=new ArrayList<>();
        try(Cursor c=db.query("SELECT id FROM assignments WHERE courseId = ?",new Object[]{course})) {while(c.moveToNext())own.add(c.getLong(0));}
        for(long id:own)db.assignmentDao().delete(id);
        db.courseDao().deleteUnused(course);
        if(protectedAssignment!=null) {
            Assignment a=db.assignmentDao().getById(15);assertNotNull(a);
            assertEquals(protectedAssignment.title,a.title);assertEquals(protectedAssignment.completed,a.completed);
            assertEquals(protectedAssignment.dueEpochDay,a.dueEpochDay);assertEquals(protectedAssignment.priority,a.priority);
            assertEquals(protectedAssignment.createdAt,a.createdAt);assertEquals(protectedAssignment.updatedAt,a.updatedAt);
        }
    }
    private long seed(String name,long day,int priority,boolean done,long updated) {
        Assignment a=new Assignment();a.courseId=course;a.title=token+" "+name;a.notes="Keep notes "+name;
        a.dueEpochDay=day;a.priority=priority;a.completed=done;a.createdAt=100;a.updatedAt=updated;
        return db.assignmentDao().insert(a);
    }
    private void launch() {
        scenario=ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.nav_assignments)).perform(click());waitLoaded();
    }
    private static void waitFor(BooleanSupplier condition) {
        long end=System.currentTimeMillis()+10000;
        while(System.currentTimeMillis()<end) {if(condition.getAsBoolean())return;android.os.SystemClock.sleep(30);}
        assertTrue("Timed out waiting for Room/list",condition.getAsBoolean());
    }
    private void waitLoaded() {
        waitFor(()->{AtomicBoolean ready=new AtomicBoolean();scenario.onActivity(a->{
            AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);ready.set(m.rows().getValue()!=null);
        });return ready.get();});
    }
    private List<Long> ids() {
        AtomicReference<List<Long>> result=new AtomicReference<>(new ArrayList<>());
        scenario.onActivity(a -> {
            AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);
            List<AssignmentListItem> items=m.rows().getValue();
            if(items!=null)for(AssignmentListItem row:items)if(row.assignment.courseId==course)result.get().add(row.assignment.id);
        });return result.get();
    }
    private void filter(int chip) {onView(withId(chip)).perform(click());waitLoaded();}
    private void expected(Long... ids) {waitFor(()->ids().equals(Arrays.asList(ids)));}
    private void reveal(long id) {
        waitFor(()->{
            AtomicBoolean visible=new AtomicBoolean();scenario.onActivity(a -> {
                RecyclerView list=a.findViewById(R.id.assignment_list);AssignmentAdapter adapter=(AssignmentAdapter)list.getAdapter();
                for(int i=0;i<adapter.getItemCount();i++)if(adapter.getItemId(i)==id) {
                    list.scrollToPosition(i);visible.set(list.findViewHolderForItemId(id)!=null);break;
                }
            });return visible.get();
        });
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }
    private org.hamcrest.Matcher<View> within(String title,int id) {
        return allOf(withId(id),isDescendantOfA(allOf(isAssignableFrom(MaterialCardView.class),hasDescendant(allOf(withId(R.id.assignment_row_title),withText(title))))));
    }
    private void action(long id,int button) {
        String title=db.assignmentDao().getById(id).title;reveal(id);onView(within(title,button)).perform(click());
    }
    @Test public void allFourFiltersRespectBoundariesAndSorting() {
        long yesterday=seed("yesterday",today-1,0,false,10);
        long medium=seed("today medium",today,1,false,10);
        long high1=seed("today high one",today,2,false,10),high2=seed("today high two",today,2,false,10);
        long tomorrow=seed("tomorrow",today+1,0,false,10);
        long doneOld=seed("done old",today-2,2,true,30),doneNew=seed("done new",today+2,0,true,40);
        launch();expected(yesterday,high1,high2,medium,tomorrow,doneNew,doneOld);
        filter(R.id.filter_upcoming);expected(high1,high2,medium,tomorrow);
        filter(R.id.filter_overdue);expected(yesterday);reveal(yesterday);
        onView(within(token+" yesterday",R.id.assignment_row_status)).check(matches(withText(R.string.assignment_status_overdue)));
        filter(R.id.filter_completed);expected(doneNew,doneOld);
        filter(R.id.filter_all);expected(yesterday,high1,high2,medium,tomorrow,doneNew,doneOld);
    }
    @Test public void completeReopenPreserveIdentityAndPreventDuplicatePendingWrites() {
        long id=seed("completion",today,2,false,100);Assignment before=db.assignmentDao().getById(id);
        launch();filter(R.id.filter_upcoming);action(id,R.id.assignment_row_complete);
        waitFor(()->db.assignmentDao().getById(id).completed);expected();
        filter(R.id.filter_completed);expected(id);action(id,R.id.assignment_row_complete);
        waitFor(()->!db.assignmentDao().getById(id).completed);expected();filter(R.id.filter_upcoming);expected(id);
        Assignment after=db.assignmentDao().getById(id);
        assertEquals(before.id,after.id);assertEquals(before.title,after.title);assertEquals(before.courseId,after.courseId);
        assertEquals(before.notes,after.notes);assertEquals(before.createdAt,after.createdAt);assertEquals(before.dueEpochDay,after.dueEpochDay);assertEquals(before.priority,after.priority);assertTrue(after.updatedAt>before.updatedAt);
        scenario.onActivity(a -> {
            AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);long sequence=m.lastSequence();
            m.setCompleted(id,true);assertTrue(m.isPending(id));m.setCompleted(id,true);assertEquals(sequence+1,m.lastSequence());
        });
        waitFor(()->db.assignmentDao().getById(id).completed);expected();
    }
    @Test public void editRowCancelDeletePersistAndConfirmDisposableDelete() {
        long id=seed("edit me",today,1,false,100);launch();action(id,R.id.assignment_row_edit);
        onView(withId(R.id.assignment_title_input)).check(matches(withText(token+" edit me"))).perform(replaceText(token+" edited"));
        closeSoftKeyboard();onView(withId(R.id.assignment_save)).perform(scrollTo(),click());
        waitFor(()->db.assignmentDao().getById(id).title.equals(token+" edited"));waitLoaded();
        action(id,R.id.assignment_row_delete);onView(withId(android.R.id.button2)).perform(click());assertNotNull(db.assignmentDao().getById(id));
        scenario.close();launch();expected(id);reveal(id);
        onView(within(token+" edited",R.id.assignment_row_title)).check(matches(isDisplayed()));
        action(id,R.id.assignment_row_delete);scenario.recreate();onView(withId(android.R.id.button1)).perform(click());
        waitFor(()->db.assignmentDao().getById(id)==null);expected();
    }
    @Test public void missingDeletedRecordShowsMeaningfulError() {
        long id=seed("missing",today,0,false,100);launch();action(id,R.id.assignment_row_delete);
        db.assignmentDao().delete(id);onView(withId(android.R.id.button1)).perform(click());
        onView(withText(R.string.assignment_missing)).check(matches(isDisplayed()));
        onView(withId(android.R.id.button1)).check(matches(not(isEnabled())));onView(withId(android.R.id.button2)).perform(click());
    }
    @Test public void filterPersistsAcrossNavigationRecreationAndRotation() {
        seed("overdue",today-1,0,false,100);launch();filter(R.id.filter_overdue);
        scenario.recreate();onView(withId(R.id.filter_overdue)).check(matches(isChecked()));
        onView(withId(R.id.nav_courses)).perform(click());onView(withId(R.id.nav_assignments)).perform(click());
        onView(withId(R.id.filter_overdue)).check(matches(isChecked()));waitLoaded();
        scenario.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
        onView(withId(R.id.filter_overdue)).check(matches(isChecked()));
        scenario.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
        onView(withId(R.id.filter_overdue)).check(matches(isChecked()));
    }
    @Test public void recyclingRebindsAllFieldsAndActionsToCorrectId() {
        List<Long> fixture=new ArrayList<>();
        for(int i=0;i<18;i++)fixture.add(seed("row "+i,today+i,i%3,i%4==0,100+i));
        launch();
        for(int index:new int[]{17,1,16,0,14,2}) {
            long id=fixture.get(index);Assignment a=db.assignmentDao().getById(id);reveal(id);
            onView(within(a.title,R.id.assignment_row_title)).check(matches(withText(a.title)));
            onView(within(a.title,R.id.assignment_row_priority)).check(matches(withText("Priority: "+new String[]{"Low","Medium","High"}[a.priority])));
            onView(within(a.title,R.id.assignment_row_status)).check(matches(withText(a.completed ? R.string.completed:R.string.assignment_status_incomplete)));
            onView(within(a.title,R.id.assignment_row_complete)).check(matches(withText(a.completed ? R.string.assignment_reopen:R.string.assignment_complete)));
        }
        long target=fixture.get(2);action(target,R.id.assignment_row_complete);waitFor(()->db.assignmentDao().getById(target).completed);
        for(int i=0;i<fixture.size();i++)assertEquals(i%4==0||i==2,db.assignmentDao().getById(fixture.get(i)).completed);
    }
}
