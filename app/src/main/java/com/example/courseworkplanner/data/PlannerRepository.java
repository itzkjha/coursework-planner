package com.example.courseworkplanner.data;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.util.OperationResult;
import com.example.courseworkplanner.util.CourseValidation;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.LongSupplier;

/** Observable reads and serialized asynchronous writes; no Activity references. */
public final class PlannerRepository {
    private static volatile PlannerRepository instance;
    private final PlannerDatabase db;
    private final CourseDao courses;
    private final AssignmentDao assignments;
    private final ExecutorService writer;
    private final LongSupplier clock;

    public static PlannerRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (PlannerRepository.class) {
                if (instance == null) instance = new PlannerRepository(
                        PlannerDatabase.getInstance(context), Executors.newSingleThreadExecutor(),
                        System::currentTimeMillis);
            }
        }
        return instance;
    }
    // Package-private injection keeps tests isolated from the production singleton/file.
    PlannerRepository(PlannerDatabase db, ExecutorService writer, LongSupplier clock) {
        this.db = db;
        courses = db.courseDao();
        assignments = db.assignmentDao();
        this.writer = writer;
        this.clock = clock;
    }
    public LiveData<List<Course>> observeCourses() { return courses.observeAll(); }
    public LiveData<Course> observeCourse(long id) { return courses.observeById(id); }
    public LiveData<Assignment> observeAssignment(long id) { return assignments.observeById(id); }
    public LiveData<List<AssignmentListItem>> observeAll() { return assignments.observeAll(); }
    public LiveData<List<AssignmentListItem>> observeUpcoming(long today) {
        return assignments.observeUpcoming(today);
    }
    public LiveData<List<AssignmentListItem>> observeOverdue(long today) {
        return assignments.observeOverdue(today);
    }
    public LiveData<List<AssignmentListItem>> observeCompleted() { return assignments.observeCompleted(); }
    public LiveData<DashboardCounts> observeCounts(long today) { return assignments.observeCounts(today); }

    public LiveData<OperationResult<Long>> insertCourse(String code, String name) {
        return submit(() -> {
            Course c = course(0, code, name);
            return courses.insert(c);
        });
    }
    public LiveData<OperationResult<Integer>> updateCourse(long id, String code, String name) {
        return submit(() -> {
            Course c = course(id, code, name);
            requireId(id);
            return requireAffected(courses.update(c));
        });
    }
    public LiveData<OperationResult<Integer>> deleteCourse(long id) {
        return submit(() -> db.runInTransaction(() -> {
            requireId(id);
            if (courses.getById(id) == null) throw missing();
            if (courses.deleteUnused(id) == 0) throw new DataFailure(
                    OperationResult.Error.COURSE_IN_USE, "Move or delete this course's assignments first.");
            return 1;
        }));
    }
    public LiveData<OperationResult<Long>> insertAssignment(Assignment input) {
        Assignment snapshot = copy(input);
        return submit(() -> db.runInTransaction(() -> {
            validate(snapshot);
            snapshot.id = 0;
            snapshot.createdAt = clock.getAsLong();
            snapshot.updatedAt = snapshot.createdAt;
            return assignments.insert(snapshot);
        }));
    }
    public LiveData<OperationResult<Integer>> updateAssignment(Assignment input) {
        Assignment snapshot = copy(input);
        return submit(() -> db.runInTransaction(() -> {
            validate(snapshot);
            requireId(snapshot.id);
            Assignment old = assignments.getById(snapshot.id);
            if (old == null) throw missing();
            snapshot.completed = old.completed; // Completion changes use setCompleted, never the editor snapshot.
            snapshot.createdAt = old.createdAt;
            snapshot.updatedAt = Math.max(clock.getAsLong(), old.updatedAt + 1);
            return requireAffected(assignments.update(snapshot));
        }));
    }
    public LiveData<OperationResult<Integer>> deleteAssignment(long id) {
        return submit(() -> { requireId(id); return requireAffected(assignments.delete(id)); });
    }
    public LiveData<OperationResult<Integer>> setCompleted(long id, boolean completed) {
        return submit(() -> db.runInTransaction(() -> {
            requireId(id);
            Assignment old = assignments.getById(id);
            if (old == null) throw missing();
            long now = Math.max(clock.getAsLong(), old.updatedAt + 1);
            return requireAffected(assignments.setCompleted(id, completed, now));
        }));
    }
    private <T> LiveData<OperationResult<T>> submit(Callable<T> operation) {
        MutableLiveData<OperationResult<T>> result = new MutableLiveData<>(OperationResult.pending());
        writer.execute(() -> {
            try { result.postValue(OperationResult.success(operation.call())); }
            catch (DataFailure ex) { result.postValue(OperationResult.failure(ex.kind, ex.getMessage())); }
            catch (Exception ex) {
                Log.e("PlannerRepository", "Database operation failed", ex);
                result.postValue(OperationResult.failure(OperationResult.Error.DATABASE,
                        "The database operation failed. Your changes were not confirmed; please retry."));
            }
        });
        return result;
    }
    private Course course(long id, String code, String name) {
        Course c = new Course(); c.id = id;
        c.code = required(code, "Course code"); c.name = required(name, "Course name");
        if (CourseValidation.code(c.code) != CourseValidation.Problem.NONE)
            throw invalid("Course code must be at most 20 characters.");
        if (CourseValidation.name(c.name) != CourseValidation.Problem.NONE)
            throw invalid("Course name must be at most 100 characters.");
        return c;
    }
    private void validate(Assignment a) {
        if (a == null) throw invalid("Assignment is required.");
        a.title = required(a.title, "Assignment title");
        if (a.title.length() > 150) throw invalid("Assignment title must be at most 150 characters.");
        if (a.notes != null && a.notes.length() > 2000) throw invalid("Notes must be at most 2000 characters.");
        if (a.priority < Assignment.LOW || a.priority > Assignment.HIGH)
            throw invalid("Choose Low, Medium, or High priority.");
        if (!com.example.courseworkplanner.util.AssignmentValidation.date(a.dueEpochDay))
            throw invalid("Choose a valid due date between years 1 and 9999.");
        if (a.courseId <= 0 || courses.getById(a.courseId) == null)
            throw invalid("Choose an existing course.");
    }
    private static Assignment copy(Assignment a) {
        if (a == null) return null;
        Assignment b = new Assignment();
        b.id=a.id; b.courseId=a.courseId; b.title=a.title; b.notes=a.notes;
        b.dueEpochDay=a.dueEpochDay; b.priority=a.priority; b.completed=a.completed;
        b.createdAt=a.createdAt; b.updatedAt=a.updatedAt;
        return b;
    }
    private static String required(String text, String label) {
        if (text == null || text.trim().isEmpty()) throw invalid(label + " is required.");
        return text.trim();
    }
    private static void requireId(long id) { if (id <= 0) throw invalid("A valid record ID is required."); }
    private static int requireAffected(int rows) { if (rows == 0) throw missing(); return rows; }
    private static DataFailure missing() {
        return new DataFailure(OperationResult.Error.NOT_FOUND, "This record no longer exists.");
    }
    private static DataFailure invalid(String message) {
        return new DataFailure(OperationResult.Error.VALIDATION, message);
    }
    private static final class DataFailure extends RuntimeException {
        final OperationResult.Error kind;
        DataFailure(OperationResult.Error kind, String message) { super(message); this.kind = kind; }
    }
}
