package com.example.courseworkplanner.data;

import android.app.Application;
import androidx.lifecycle.SavedStateHandle;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.courseworkplanner.model.Assignment;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.viewmodel.AssignmentListViewModel;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class InactiveOperationTest {
    @Test public void completedWritesClearPendingWithoutAnEventObserver() {
        Application app=(Application)InstrumentationRegistry.getInstrumentation().getTargetContext().getApplicationContext();
        PlannerDatabase db=PlannerDatabase.getInstance(app);
        Course c=new Course();c.code="T"+UUID.randomUUID().toString().substring(0,8);c.name="Synthetic lifecycle regression";
        long course=db.courseDao().insert(c);
        Assignment a=new Assignment();a.courseId=course;a.title="Synthetic operation";a.dueEpochDay=0;
        long first=db.assignmentDao().insert(a);a.id=0;long second=db.assignmentDao().insert(a);
        AtomicReference<AssignmentListViewModel> model=new AtomicReference<>();
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
                model.set(new AssignmentListViewModel(app,new SavedStateHandle()));
                model.get().setCompleted(first,true);model.get().setCompleted(second,true);
                assertTrue(model.get().isPending(first));assertTrue(model.get().isPending(second));
            });
            long end=System.currentTimeMillis()+5000;
            while(System.currentTimeMillis()<end && !(db.assignmentDao().getById(first).completed && db.assignmentDao().getById(second).completed)) android.os.SystemClock.sleep(20);
            assertTrue(db.assignmentDao().getById(first).completed);assertTrue(db.assignmentDao().getById(second).completed);
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
                assertFalse("Completed first write must not remain pending without a screen observer",model.get().isPending(first));
                assertFalse("Completed second write must not remain pending without a screen observer",model.get().isPending(second));
            });
        } finally {db.assignmentDao().delete(first);db.assignmentDao().delete(second);db.courseDao().deleteUnused(course);}
    }
}
