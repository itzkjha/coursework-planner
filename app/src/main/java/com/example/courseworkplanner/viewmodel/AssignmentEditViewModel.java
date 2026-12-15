package com.example.courseworkplanner.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.courseworkplanner.data.PlannerRepository;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.util.*;
import java.util.*;

/** SavedStateHandle stores only draft primitives, never an Activity or View. */
public class AssignmentEditViewModel extends AndroidViewModel {
    private final SavedStateHandle state;
    private final PlannerRepository repository;
    private final MediatorLiveData<Integer> changes=new MediatorLiveData<>(0);
    private List<Course> courses=new ArrayList<>();
    private boolean coursesLoaded, loading, missing, busy, finished, deleted;
    private long resultId;
    private boolean started;
    private String error="";
    public AssignmentEditViewModel(@NonNull Application app, SavedStateHandle state) {
        super(app); this.state=state; repository=PlannerRepository.getInstance(app);
        if(Boolean.TRUE.equals(state.get("pending"))) {
            // The old process may have committed. Never replay an uncertain write automatically.
            error=app.getString(com.example.courseworkplanner.R.string.assignment_interrupted);
            state.set("uncertain",true);state.set("pending",false);
        }
        changes.addSource(repository.observeCourses(), values -> {
            courses=values==null ? new ArrayList<>() : new ArrayList<>(values);
            coursesLoaded=true; notifyChange();
        });
    }
    public void initialize(long id) {
        if(started)return;started=true;
        if(state.contains("id")) id=state.get("id"); else state.set("id",id);
        if(id<0) {missing=true;notifyChange();return;}
        if(id==0) {
            if(!state.contains("initialized")) {
                state.set("title","");state.set("notes","");state.set("course",0L);
                state.set("priority",Assignment.MEDIUM);state.set("initialized",true);
                state.set("baseline",fingerprint());
            }
            notifyChange();return;
        }
        loading=!Boolean.TRUE.equals(state.get("initialized"));
        changes.addSource(repository.observeAssignment(id), a -> {
            loading=false;missing=a==null;
            if(a!=null) {
                state.set("completed",a.completed);
                if(!Boolean.TRUE.equals(state.get("initialized"))) {
                    state.set("title",a.title);state.set("notes",a.notes==null ? "" : a.notes);
                    state.set("course",a.courseId);state.set("day",a.dueEpochDay);
                    state.set("priority",a.priority);state.set("initialized",true);
                    state.set("baseline",fingerprint());
                }
            }
            notifyChange();
        });
    }
    public LiveData<Integer> changes() { return changes; }
    private void notifyChange() { changes.setValue(changes.getValue()==null ? 1 : changes.getValue()+1); }
    public long id() { Long n=state.get("id");return n==null ? 0:n; }
    public String title() { String s=state.get("title");return s==null ? "":s; }
    public String notes() { String s=state.get("notes");return s==null ? "":s; }
    public long courseId() { Long n=state.get("course");return n==null ? 0:n; }
    public Long day() { return state.get("day"); }
    public int priority() { Integer n=state.get("priority");return n==null ? Assignment.MEDIUM:n; }
    public List<Course> courses() { return Collections.unmodifiableList(courses); }
    public boolean coursesLoaded() { return coursesLoaded; }
    public boolean loading() { return loading || !coursesLoaded; }
    public boolean missing() { return missing; }
    public boolean busy() { return busy; }
    public boolean finished() { return finished; }
    public boolean deleted() { return deleted; }
    public long resultId() { return resultId; }
    public String error() { return error; }
    public boolean uncertain() { return Boolean.TRUE.equals(state.get("uncertain")); }
    public boolean validCourse() { for(Course c:courses) if(c.id==courseId()) return true;return false; }
    public void text(String title,String notes) { state.set("title",title);state.set("notes",notes); }
    public void selectCourse(long id) { if(!busy) {state.set("course",id);notifyChange();} }
    public void selectDay(long day) { if(!busy) {state.set("day",day);notifyChange();} }
    public void selectPriority(int value) { if(!busy) {state.set("priority",value);notifyChange();} }
    private String fingerprint() { return title()+"\u0000"+notes()+"\u0000"+courseId()+"\u0000"+day()+"\u0000"+priority(); }
    public boolean dirty() { return !loading && Boolean.TRUE.equals(state.get("initialized")) && !fingerprint().equals(state.get("baseline")); }
    public boolean valid() { return AssignmentValidation.title(title()) && AssignmentValidation.notes(notes()) && validCourse() && AssignmentValidation.date(day()) && AssignmentValidation.priority(priority()); }
    public void save() {
        if(busy || loading() || missing || uncertain() || finished) return;
        if(!valid()) {error=getApplication().getString(com.example.courseworkplanner.R.string.assignment_invalid);notifyChange();return;}
        Assignment a=new Assignment();a.id=id();a.title=title().trim();a.notes=notes();a.courseId=courseId();a.dueEpochDay=day();a.priority=priority();
        a.completed=Boolean.TRUE.equals(state.get("completed"));
        begin();
        if(id()==0) track(repository.insertAssignment(a),true,false);else track(repository.updateAssignment(a),false,false);
    }
    public void delete() {
        if(busy || loading() || id()<=0 || missing || finished) return;
        begin();track(repository.deleteAssignment(id()),false,true);
    }
    private void begin() { busy=true;error="";state.set("pending",true);notifyChange(); }
    private <T> void track(LiveData<OperationResult<T>> source,boolean insert,boolean delete) {
        changes.addSource(source,r -> {
            if(r.status==OperationResult.Status.PENDING)return;
            changes.removeSource(source);busy=false;state.set("pending",false);
            if(r.status==OperationResult.Status.SUCCESS) {
                finished=true;deleted=delete;resultId=insert ? ((Number)r.value).longValue():id();
            } else {
                missing=r.error==OperationResult.Error.NOT_FOUND;
                error=getApplication().getString(missing ? com.example.courseworkplanner.R.string.assignment_missing : com.example.courseworkplanner.R.string.assignment_write_failed);
            }
            notifyChange();
        });
    }
}
