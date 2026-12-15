package com.example.courseworkplanner.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.util.OperationResult;
import org.junit.*;
import org.junit.runner.RunWith;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Predicate;
import java.util.function.Supplier;
import static org.junit.Assert.*;

/** Uses only step5-test-UUID.db, never the application's production database. */
@RunWith(AndroidJUnit4.class)
public class PlannerDataLayerTest {
    private Context context;
    private String testFile;
    private PlannerDatabase db;
    private ExecutorService writer;
    private PlannerRepository repo;
    private AtomicLong clock;
    private final long today = LocalDate.of(2026, 11, 21).toEpochDay();

    @Before public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        testFile = "step5-test-" + UUID.randomUUID() + ".db";
        db = open(); writer = Executors.newSingleThreadExecutor();
        clock = new AtomicLong(1000);
        repo = new PlannerRepository(db, writer, clock::getAndIncrement);
    }
    private PlannerDatabase open() {
        return Room.databaseBuilder(context, PlannerDatabase.class, testFile).build();
    }
    @After public void tearDown() throws Exception {
        writer.shutdown(); assertTrue(writer.awaitTermination(30, TimeUnit.SECONDS));
        db.close(); context.deleteDatabase(testFile);
    }
    private Course course(String code) {
        Course c = new Course(); c.code=code; c.name="Course " + code;
        c.id=db.courseDao().insert(c); return c;
    }
    private Assignment assignment(long courseId, String title, long day, int priority) {
        Assignment a=new Assignment(); a.courseId=courseId; a.title=title;
        a.dueEpochDay=day; a.priority=priority; a.createdAt=100; a.updatedAt=100;
        return a;
    }
    private long add(Assignment a) { a.id=db.assignmentDao().insert(a); return a.id; }
    private <T> T read(LiveData<T> data) throws Exception { return read(data, x -> x != null); }
    private <T> T read(LiveData<T> data, Predicate<T> accept) throws Exception {
        CountDownLatch ready=new CountDownLatch(1);
        AtomicReference<T> value=new AtomicReference<>();
        Observer<T> observer=x -> { if(x != null && accept.test(x)) { value.set(x); ready.countDown(); } };
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> data.observeForever(observer));
        try { assertTrue("LiveData timed out", ready.await(30, TimeUnit.SECONDS)); return value.get(); }
        finally { InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> data.removeObserver(observer)); }
    }
    private <T> LiveData<OperationResult<T>> start(Supplier<LiveData<OperationResult<T>>> action) {
        AtomicReference<LiveData<OperationResult<T>>> value=new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> value.set(action.get()));
        return value.get();
    }
    private <T> OperationResult<T> finish(LiveData<OperationResult<T>> data) throws Exception {
        return read(data, x -> x.status != OperationResult.Status.PENDING);
    }
    private <T> T ok(Supplier<LiveData<OperationResult<T>>> action) throws Exception {
        OperationResult<T> r=finish(start(action));
        assertEquals(r.message, OperationResult.Status.SUCCESS,r.status); return r.value;
    }
    private <T> void error(OperationResult.Error expected,
            Supplier<LiveData<OperationResult<T>>> action) throws Exception {
        OperationResult<T> r=finish(start(action));
        assertEquals(OperationResult.Status.ERROR,r.status); assertEquals(expected,r.error);
        assertFalse(r.message.isEmpty());
    }
    private List<Long> ids(List<AssignmentListItem> items) {
        List<Long> ids=new ArrayList<>(); for(AssignmentListItem i:items)ids.add(i.assignment.id); return ids;
    }

    @Test public void courseCrudAndObservableList() throws Exception {
        Course c=course("CS430"); assertTrue(c.id>0);
        assertEquals("CS430",db.courseDao().getById(c.id).code);
        c.name="Mobile Development"; assertEquals(1,db.courseDao().update(c));
        assertEquals(c.name,read(db.courseDao().observeById(c.id)).name);
        assertEquals(1,read(db.courseDao().observeAll()).size());
        assertEquals(0,db.courseDao().countAssignments(c.id));
        assertEquals(1,db.courseDao().deleteUnused(c.id)); assertNull(db.courseDao().getById(c.id));
    }
    @Test public void assignmentCrudAndCompletion() throws Exception {
        Course c=course("CS430"); Assignment a=assignment(c.id,"Lab",today,1); add(a);
        assertTrue(a.id>0); assertNull(db.assignmentDao().getById(a.id).notes);
        a.title="Edited"; a.notes="Details"; a.dueEpochDay=today+1; a.priority=2;
        assertEquals(1,db.assignmentDao().update(a));
        Assignment saved=read(db.assignmentDao().observeById(a.id));
        assertEquals("Edited",saved.title); assertEquals("Details",saved.notes);
        assertEquals(today+1,saved.dueEpochDay); assertEquals(2,saved.priority);
        assertEquals(1,db.assignmentDao().setCompleted(a.id,true,200));
        assertTrue(db.assignmentDao().getById(a.id).completed);
        assertEquals(1,db.assignmentDao().setCompleted(a.id,false,300));
        assertFalse(db.assignmentDao().getById(a.id).completed);
        assertEquals(1,db.assignmentDao().delete(a.id)); assertNull(db.assignmentDao().getById(a.id));
    }
    @Test public void foreignKeysRejectOrphanAndParentDeletion() {
        try { add(assignment(999,"Orphan",today,1)); fail("Orphan inserted"); }
        catch(SQLiteConstraintException expected) { }
        Course c=course("CS430"); Assignment a=assignment(c.id,"Linked",today,1);add(a);
        assertEquals(1,db.courseDao().countAssignments(c.id));
        assertEquals(0,db.courseDao().deleteUnused(c.id));
        try { db.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM courses WHERE id=?",new Object[]{c.id});
            fail("Foreign key allowed parent deletion"); }
        catch(SQLiteConstraintException expected) { }
        assertNotNull(db.courseDao().getById(c.id)); assertNotNull(db.assignmentDao().getById(a.id));
        a.courseId=999;
        try { db.assignmentDao().update(a); fail("Invalid reassignment accepted"); }
        catch(SQLiteConstraintException expected) { }
    }
    @Test public void persistenceAfterClosingAndReopening() throws Exception {
        Course c=course("CS430"); Assignment a=assignment(c.id,"Persisted",today,2);add(a);
        db.close(); db=open();
        assertEquals("CS430",db.courseDao().getById(c.id).code);
        assertEquals("Persisted",db.assignmentDao().getById(a.id).title);
        assertEquals(today,db.assignmentDao().getById(a.id).dueEpochDay);
    }
    @Test public void emptyDashboardHasZeroCounts() throws Exception {
        DashboardCounts d=read(db.assignmentDao().observeCounts(today));
        assertEquals(0,d.total);assertEquals(0,d.upcoming);assertEquals(0,d.overdue);assertEquals(0,d.completed);
    }
    @Test public void dateFiltersProjectionsCountsAndStableSorting() throws Exception {
        Course c=course("CS430");
        long yesterday=add(assignment(c.id,"Yesterday",today-1,0));
        long medium=add(assignment(c.id,"Today medium",today,1));
        long high1=add(assignment(c.id,"Today high 1",today,2));
        long high2=add(assignment(c.id,"Today high 2",today,2));
        long tomorrow=add(assignment(c.id,"Tomorrow",today+1,2));
        Assignment done1=assignment(c.id,"Done old",today-1,0);done1.completed=true;done1.updatedAt=200;add(done1);
        Assignment done2=assignment(c.id,"Done new",today+1,0);done2.completed=true;done2.updatedAt=300;add(done2);
        assertEquals(Arrays.asList(high1,high2,medium,tomorrow),ids(read(repo.observeUpcoming(today))));
        assertEquals(Collections.singletonList(yesterday),ids(read(repo.observeOverdue(today))));
        assertEquals(Arrays.asList(done2.id,done1.id),ids(read(repo.observeCompleted())));
        List<AssignmentListItem> all=read(repo.observeAll());
        assertEquals(Arrays.asList(yesterday,high1,high2,medium,tomorrow,done2.id,done1.id),ids(all));
        assertEquals(c.code,all.get(0).courseCode);assertEquals(c.name,all.get(0).courseName);
        DashboardCounts d=read(repo.observeCounts(today));
        assertEquals(7,d.total);assertEquals(4,d.upcoming);assertEquals(1,d.overdue);assertEquals(2,d.completed);
        assertEquals(d.total,d.upcoming+d.overdue+d.completed);
        DashboardCounts next=read(repo.observeCounts(today+1));
        assertEquals(1,next.upcoming);assertEquals(4,next.overdue);assertEquals(2,next.completed);
    }
    @Test public void repositoryWritesReturnCommittedResultsAndPreserveTimestamps() throws Exception {
        long c=ok(() -> repo.insertCourse(" CS430 "," Mobile Apps "));
        assertEquals("CS430",db.courseDao().getById(c).code);
        ok(() -> repo.updateCourse(c,"CS430","Updated course"));
        Assignment a=assignment(c," Lab ",today,1);
        long id=ok(() -> repo.insertAssignment(a));a.id=id;
        Assignment stored=db.assignmentDao().getById(id);
        assertEquals("Lab",stored.title);assertEquals(1000,stored.createdAt);assertEquals(stored.createdAt,stored.updatedAt);
        a.title="Edited";a.createdAt=0;
        ok(() -> repo.updateAssignment(a));stored=db.assignmentDao().getById(id);
        assertEquals(1000,stored.createdAt);assertTrue(stored.updatedAt>stored.createdAt);
        long updated=stored.updatedAt;
        ok(() -> repo.setCompleted(id,true));assertTrue(db.assignmentDao().getById(id).completed);
        assertTrue(db.assignmentDao().getById(id).updatedAt>updated);
        ok(() -> repo.setCompleted(id,false));assertFalse(db.assignmentDao().getById(id).completed);
        error(OperationResult.Error.COURSE_IN_USE,() -> repo.deleteCourse(c));
        ok(() -> repo.deleteAssignment(id));ok(() -> repo.deleteCourse(c));
        assertNull(db.courseDao().getById(c));
    }
    @Test public void repositoryRejectsInvalidInputsAndMissingRecords() throws Exception {
        error(OperationResult.Error.VALIDATION,() -> repo.insertCourse(" ","Name"));
        error(OperationResult.Error.VALIDATION,() -> repo.insertAssignment(null));
        Course c=course("CS430");Assignment a=assignment(c.id,"Title",today,3);
        error(OperationResult.Error.VALIDATION,() -> repo.insertAssignment(a));
        a.priority=1;a.title=" ";error(OperationResult.Error.VALIDATION,() -> repo.insertAssignment(a));
        a.title="Title";a.courseId=999;error(OperationResult.Error.VALIDATION,() -> repo.insertAssignment(a));
        a.courseId=c.id;a.dueEpochDay=Long.MAX_VALUE;
        error(OperationResult.Error.VALIDATION,() -> repo.insertAssignment(a));
        error(OperationResult.Error.NOT_FOUND,() -> repo.deleteAssignment(999));
        error(OperationResult.Error.NOT_FOUND,() -> repo.setCompleted(999,true));
        error(OperationResult.Error.NOT_FOUND,() -> repo.updateCourse(999,"CS","Name"));
        error(OperationResult.Error.NOT_FOUND,() -> repo.deleteCourse(999));
    }
    @Test public void repositoryDoesNotReportSuccessWhileWriteIsQueued() throws Exception {
        CountDownLatch release=new CountDownLatch(1);
        writer.execute(() -> { try { release.await(30,TimeUnit.SECONDS); }
            catch(InterruptedException e) { Thread.currentThread().interrupt(); } });
        LiveData<OperationResult<Long>> result=start(() -> repo.insertCourse("CS430","Mobile"));
        try { assertEquals(OperationResult.Status.PENDING,result.getValue().status); }
        finally { release.countDown(); }
        OperationResult<Long> saved=finish(result);assertEquals(OperationResult.Status.SUCCESS,saved.status);
        assertNotNull(db.courseDao().getById(saved.value));
    }
    @Test public void liveCountsRefreshAfterCommittedWrites() throws Exception {
        Course c=course("CS430"); LiveData<DashboardCounts> counts=repo.observeCounts(today);
        assertEquals(0,read(counts).total);
        Assignment a=assignment(c.id,"Reactive",today-1,1);
        long id=ok(() -> repo.insertAssignment(a));
        assertEquals(1,read(counts,d -> d.total==1).overdue);
        ok(() -> repo.setCompleted(id,true));
        DashboardCounts done=read(counts,d -> d.completed==1);
        assertEquals(0,done.overdue);assertEquals(done.total,done.upcoming+done.overdue+done.completed);
    }
}
