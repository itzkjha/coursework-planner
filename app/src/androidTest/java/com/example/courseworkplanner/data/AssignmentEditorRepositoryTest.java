package com.example.courseworkplanner.data;
import android.content.Context;
import androidx.room.Room;
import androidx.lifecycle.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.util.OperationResult;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class AssignmentEditorRepositoryTest {
    private PlannerDatabase db;private PlannerRepository repository;private ExecutorService executor;private long courseId;
    @Before public void setup() {
        Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();db=Room.inMemoryDatabaseBuilder(c,PlannerDatabase.class).build();
        executor=Executors.newSingleThreadExecutor();repository=new PlannerRepository(db,executor,()->1000L);
        Course course=new Course();course.code="S8ONLY";course.name="Isolated";courseId=db.courseDao().insert(course);
    }
    @After public void cleanup() throws Exception {executor.shutdown();assertTrue(executor.awaitTermination(5,TimeUnit.SECONDS));db.close();}
    private <T> OperationResult<T> await(java.util.function.Supplier<LiveData<OperationResult<T>>> call) throws Exception {
        CountDownLatch done=new CountDownLatch(1);AtomicReference<OperationResult<T>> result=new AtomicReference<>();
        AtomicReference<LiveData<OperationResult<T>>> source=new AtomicReference<>();
        Observer<OperationResult<T>> observer=value -> {if(value.status!=OperationResult.Status.PENDING){result.set(value);done.countDown();}};
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{source.set(call.get());source.get().observeForever(observer);});
        try {assertTrue(done.await(5,TimeUnit.SECONDS));return result.get();}
        finally {InstrumentationRegistry.getInstrumentation().runOnMainSync(()->source.get().removeObserver(observer));}
    }
    private Assignment assignment() {Assignment a=new Assignment();a.courseId=courseId;a.title="Task";a.dueEpochDay=java.time.LocalDate.of(2020,2,29).toEpochDay();return a;}
    @Test public void invalidReferencesLengthsAndDatesRejected() throws Exception {
        Assignment a=assignment();a.courseId=Long.MAX_VALUE;assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
        a.courseId=courseId;a.title="x".repeat(151);assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
        a.title="Task";a.notes="n".repeat(2001);assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
        a.notes="";a.dueEpochDay=Long.MAX_VALUE;assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
        a.dueEpochDay=0;a.priority=3;assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
    }
    @Test public void validBoundariesPastDatesAndCurrentCompletionPreserved() throws Exception {
        Assignment a=assignment();a.title="  "+"x".repeat(150)+"  ";a.notes="n".repeat(2000);
        OperationResult<Long> insert=await(()->repository.insertAssignment(a));assertEquals(OperationResult.Status.SUCCESS,insert.status);
        a.id=insert.value;Assignment old=db.assignmentDao().getById(a.id);assertEquals(150,old.title.length());assertEquals(1000,old.createdAt);
        assertEquals(OperationResult.Status.SUCCESS,await(()->repository.setCompleted(a.id,true)).status);
        a.completed=false;a.title="Edited while completed";
        assertEquals(OperationResult.Status.SUCCESS,await(()->repository.updateAssignment(a)).status);
        Assignment edited=db.assignmentDao().getById(a.id);assertEquals(old.createdAt,edited.createdAt);assertTrue(edited.updatedAt>old.updatedAt);assertTrue(edited.completed);
    }
    @Test public void repositoryRejectsDatesOutsideUiRange() throws Exception {
        Assignment a=assignment();a.dueEpochDay=java.time.LocalDate.of(10000,1,1).toEpochDay();
        assertFalse(com.example.courseworkplanner.util.AssignmentValidation.date(a.dueEpochDay));
        assertEquals(OperationResult.Error.VALIDATION,await(()->repository.insertAssignment(a)).error);
    }
}
