package com.example.courseworkplanner.util;

import android.app.Application;
import android.content.*;
import androidx.lifecycle.*;
import androidx.room.Room;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.MainActivity;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.data.*;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.viewmodel.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

/** All mutations use an in-memory repository; the user's saved Room file stays untouched. */
@RunWith(AndroidJUnit4.class)
public class DashboardDateTest {
    private static class Clock implements DateProvider {
        Instant instant=Instant.parse("2026-11-22T18:00:00Z");ZoneId zone=ZoneId.of("America/Chicago");
        public Instant now(){return instant;}public ZoneId zone(){return zone;}
    }
    private Clock clock;
    private PlannerDatabase memory;private PlannerRepository repo,original;
    private ExecutorService writer;private Field instance;private ActivityScenario<MainActivity> scenario;
    private long course,today;
    @Before public void setup() throws Exception {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
        original=PlannerRepository.getInstance(c);memory=Room.inMemoryDatabaseBuilder(c,PlannerDatabase.class).build();writer=Executors.newSingleThreadExecutor();
        Constructor<PlannerRepository> constructor=PlannerRepository.class.getDeclaredConstructor(PlannerDatabase.class,ExecutorService.class,LongSupplier.class);constructor.setAccessible(true);
        repo=constructor.newInstance(memory,writer,(LongSupplier)System::currentTimeMillis);
        instance=PlannerRepository.class.getDeclaredField("instance");instance.setAccessible(true);instance.set(null,repo);
        clock=new Clock();DateUtils.setProviderForTests(clock);today=DateUtils.todayEpochDay(clock);
        Course c1=new Course();c1.code="S10";c1.name="Isolated dashboard";course=memory.courseDao().insert(c1);
    }
    @After public void cleanup() throws Exception {
        if(scenario!=null)scenario.close();instance.set(null,original);DateUtils.setProviderForTests(DateProvider.SYSTEM);
        writer.shutdown();assertTrue(writer.awaitTermination(5,TimeUnit.SECONDS));memory.close();
    }
    private long seed(String title,long day,boolean completed) {
        Assignment a=new Assignment();a.courseId=course;a.title=title;a.dueEpochDay=day;a.completed=completed;a.createdAt=100;a.updatedAt=100;
        return memory.assignmentDao().insert(a);
    }
    private void launch(){scenario=ActivityScenario.launch(MainActivity.class);}
    private static void waitFor(BooleanSupplier condition) {
        long end=System.currentTimeMillis()+8000;while(System.currentTimeMillis()<end){if(condition.getAsBoolean())return;android.os.SystemClock.sleep(25);}assertTrue(condition.getAsBoolean());
    }
    private void counts(long total,long upcoming,long overdue,long completed) {
        waitFor(()->{
            AtomicBoolean ok=new AtomicBoolean();scenario.onActivity(a->{
                DashboardCounts c=new ViewModelProvider(a).get(DashboardViewModel.class).counts().getValue();
                ok.set(c!=null&&c.total==total&&c.upcoming==upcoming&&c.overdue==overdue&&c.completed==completed);
                if(c!=null)assertEquals(c.total,c.upcoming+c.overdue+c.completed);
            });return ok.get();
        });
        onView(withId(R.id.dashboard_total_count)).check(matches(withText(Long.toString(total))));
    }
    private <T> OperationResult<T> operation(Supplier<LiveData<OperationResult<T>>> call) throws Exception {
        CountDownLatch latch=new CountDownLatch(1);AtomicReference<OperationResult<T>> result=new AtomicReference<>();AtomicReference<LiveData<OperationResult<T>>> source=new AtomicReference<>();
        androidx.lifecycle.Observer<OperationResult<T>> observer=r->{if(r.status!=OperationResult.Status.PENDING){result.set(r);latch.countDown();}};
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{source.set(call.get());source.get().observeForever(observer);});
        try{assertTrue(latch.await(5,TimeUnit.SECONDS));assertEquals(OperationResult.Status.SUCCESS,result.get().status);return result.get();}
        finally{InstrumentationRegistry.getInstrumentation().runOnMainSync(()->source.get().removeObserver(observer));}
    }
    @Test public void emptyThenOneEachAndMixedCounts() throws Exception {
        launch();counts(0,0,0,0);onView(withId(R.id.dashboard_empty)).check(matches(isDisplayed()));
        Assignment a=new Assignment();a.courseId=course;a.title="Today";a.dueEpochDay=today;
        operation(()->repo.insertAssignment(a));counts(1,1,0,0);
        a.title="Yesterday";a.dueEpochDay=today-1;operation(()->repo.insertAssignment(a));counts(2,1,1,0);
        a.title="Completed future";a.dueEpochDay=today+1;a.completed=true;operation(()->repo.insertAssignment(a));counts(3,1,1,1);
        onView(withId(R.id.dashboard_empty)).check(matches(org.hamcrest.Matchers.not(isDisplayed())));
    }
    @Test public void writesCompletionReopenEditDueDeleteUpdateLiveCounts() throws Exception {
        long id=seed("Today",today,false);launch();counts(1,1,0,0);
        operation(()->repo.setCompleted(id,true));counts(1,0,0,1);
        operation(()->repo.setCompleted(id,false));counts(1,1,0,0);
        Assignment edited=memory.assignmentDao().getById(id);edited.dueEpochDay=today-1;
        operation(()->repo.updateAssignment(edited));counts(1,0,1,0);
        operation(()->repo.deleteAssignment(id));counts(0,0,0,0);
    }
    @Test public void dashboardCardsApplyFiltersAndPreserveBackRotationAndOrdinaryTabs() {
        seed("Yesterday",today-1,false);seed("Today",today,false);seed("Tomorrow",today+1,false);seed("Done",today-4,true);
        launch();counts(4,2,1,1);
        int[] cards={R.id.dashboard_total_card,R.id.dashboard_upcoming_card,R.id.dashboard_overdue_card,R.id.dashboard_completed_card};
        int[] chips={R.id.filter_all,R.id.filter_upcoming,R.id.filter_overdue,R.id.filter_completed};
        AssignmentFilter[] filters=AssignmentFilter.values();int[] sizes={4,2,1,1};
        for(int i=0;i<cards.length;i++) {
            onView(withId(cards[i])).perform(scrollTo(),click());final int index=i;
            waitFor(()->{AtomicBoolean ok=new AtomicBoolean();scenario.onActivity(a->{
                AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);
                ok.set(m.rows().getValue()!=null&&m.rows().getValue().size()==sizes[index]);
                assertEquals(filters[index],m.filter());assertEquals(R.id.nav_assignments,((BottomNavigationView)a.findViewById(R.id.bottom_navigation)).getSelectedItemId());
                assertEquals(1,a.getSupportFragmentManager().getFragments().size());
            });return ok.get();});
            scenario.recreate();onView(withId(chips[i])).check(matches(isChecked()));
            onView(withId(R.id.nav_courses)).perform(click());onView(withId(R.id.nav_assignments)).perform(click());onView(withId(chips[i])).check(matches(isChecked()));
            pressBack();onView(withId(R.id.dashboard_total_card)).check(matches(isDisplayed()));
        }
    }
    private static class FakeScheduler implements DateRefreshController.Scheduler {
        Runnable scheduled;long delay;int posts;
        public void post(Runnable r,long millis){assertNull("Only one scheduled callback",scheduled);scheduled=r;delay=millis;posts++;}
        public void cancel(Runnable r){if(scheduled==r)scheduled=null;}
        void fire(){Runnable r=scheduled;scheduled=null;r.run();}
    }
    @Test public void midnightAndTimezoneRefreshQueriesWhileOpenAndCancelWhenStopped() {
        seed("Yesterday",today-1,false);seed("Today",today,false);seed("Tomorrow",today+1,false);seed("Done",today-9,true);
        launch();counts(4,2,1,1);
        FakeScheduler scheduler=new FakeScheduler();AtomicReference<DateRefreshController> controller=new AtomicReference<>();
        scenario.onActivity(a->{
            controller.set(new DateRefreshController(a,clock,()->{
                new ViewModelProvider(a).get(DashboardViewModel.class).refreshDate();new ViewModelProvider(a).get(AssignmentListViewModel.class).refreshDate();
            },scheduler));controller.get().onStart(a);controller.get().onStart(a);assertEquals(1,scheduler.posts);
        });
        clock.instant=clock.instant.plus(Duration.ofDays(1));scenario.onActivity(a->scheduler.fire());counts(4,1,2,1);
        clock.instant=Instant.parse("2026-11-23T02:00:00Z");clock.zone=ZoneId.of("America/Chicago");scenario.onActivity(a->controller.get().refreshAndSchedule());counts(4,2,1,1);
        clock.zone=ZoneId.of("Asia/Kathmandu");scenario.onActivity(a->controller.get().refreshAndSchedule());counts(4,1,2,1);
        scenario.onActivity(a->{controller.get().onStop(a);assertNull(scheduler.scheduled);int posts=scheduler.posts;controller.get().refreshAndSchedule();assertEquals(posts,scheduler.posts);controller.get().onDestroy(a);});
    }
    @Test public void resumeAfterDayChangeRefreshesDashboardAndAssignmentFilter() throws Exception {
        seed("Today",today,false);launch();counts(1,1,0,0);
        scenario.moveToState(Lifecycle.State.CREATED);clock.instant=clock.instant.plus(Duration.ofDays(1));scenario.moveToState(Lifecycle.State.RESUMED);counts(1,0,1,0);
        onView(withId(R.id.dashboard_overdue_card)).perform(scrollTo());
        InstrumentationRegistry.getInstrumentation().getUiAutomation().waitForIdle(300,5000);
        onView(withId(R.id.dashboard_overdue_card)).perform(click());
        waitFor(()->{AtomicBoolean ok=new AtomicBoolean();scenario.onActivity(a->{AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);ok.set(m.rows().getValue()!=null&&m.rows().getValue().size()==1);});return ok.get();});
        scenario.moveToState(Lifecycle.State.CREATED);clock.instant=clock.instant.minus(Duration.ofDays(1));scenario.moveToState(Lifecycle.State.RESUMED);
        waitFor(()->{AtomicBoolean ok=new AtomicBoolean();scenario.onActivity(a->{AssignmentListViewModel m=new ViewModelProvider(a).get(AssignmentListViewModel.class);ok.set(m.rows().getValue()!=null&&m.rows().getValue().isEmpty());});return ok.get();});
    }
}
