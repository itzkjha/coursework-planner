package com.example.courseworkplanner.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.courseworkplanner.data.PlannerRepository;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.util.OperationResult;
import java.util.List;

/** Each screen/dialog owns its model; pending operations survive configuration changes. */
public class CourseViewModel extends AndroidViewModel {
    private final PlannerRepository repository;
    private final LiveData<List<Course>> courses;
    private final MediatorLiveData<OperationResult<?>> operation = new MediatorLiveData<>();
    public CourseViewModel(@NonNull Application application) {
        super(application);
        repository = PlannerRepository.getInstance(application);
        courses = repository.observeCourses();
    }
    public LiveData<List<Course>> courses() { return courses; }
    public LiveData<Course> course(long id) { return repository.observeCourse(id); }
    public LiveData<OperationResult<?>> operation() { return operation; }
    public boolean isBusy() {
        return operation.getValue() != null
                && operation.getValue().status == OperationResult.Status.PENDING;
    }
    public void save(long id, String code, String name) {
        if (isBusy()) return;
        operation.setValue(OperationResult.pending());
        if (id == 0) track(repository.insertCourse(code, name));
        else track(repository.updateCourse(id, code, name));
    }
    public void delete(long id) {
        if (isBusy()) return;
        operation.setValue(OperationResult.pending());
        track(repository.deleteCourse(id));
    }
    private <T> void track(LiveData<OperationResult<T>> source) {
        operation.addSource(source, result -> {
            operation.setValue(result);
            if (result.status != OperationResult.Status.PENDING) operation.removeSource(source);
        });
    }
}
