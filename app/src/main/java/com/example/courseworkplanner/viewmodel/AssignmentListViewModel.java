package com.example.courseworkplanner.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import androidx.lifecycle.Observer;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.data.PlannerRepository;
import com.example.courseworkplanner.model.AssignmentListItem;
import com.example.courseworkplanner.util.AssignmentFilter;
import com.example.courseworkplanner.util.OperationResult;
import com.example.courseworkplanner.util.DateProvider;
import com.example.courseworkplanner.util.DateUtils;
import java.util.*;

/** Activity-scoped so filter selection survives replacing the destination fragment. */
public class AssignmentListViewModel extends AndroidViewModel {
    public enum Action { COMPLETE, REOPEN, DELETE }
    public static final class Event {
        public final long sequence, id;
        public final Action action;
        public final OperationResult.Status status;
        public final int message;
        Event(long sequence, long id, Action action, OperationResult.Status status, int message) {
            this.sequence=sequence; this.id=id; this.action=action;
            this.status=status; this.message=message;
        }
    }
    private final SavedStateHandle state;
    private final PlannerRepository repository;
    private final MutableLiveData<String> filterValue;
    private final LiveData<AssignmentFilter> filter;
    private final MediatorLiveData<List<AssignmentListItem>> rows=new MediatorLiveData<>();
    private final MutableLiveData<Event> events=new MutableLiveData<>();
    private final Map<LiveData<OperationResult<Integer>>, Observer<OperationResult<Integer>>> operations=new HashMap<>();
    private final MutableLiveData<Set<Long>> pending=new MutableLiveData<>(Collections.emptySet());
    private final DateProvider clock;
    private final MutableLiveData<Long> today;
    private LiveData<List<AssignmentListItem>> query;
    private long sequence;

    public AssignmentListViewModel(@NonNull Application app, SavedStateHandle state) {
        super(app); this.state=state;
        repository=PlannerRepository.getInstance(app);
        clock=DateUtils.provider();today=new MutableLiveData<>(DateUtils.todayEpochDay(clock));
        Long consumed=state.get("assignment_list_event");sequence=consumed==null ? 0:consumed;
        filterValue=state.getLiveData("assignment_filter",AssignmentFilter.ALL.name());
        filter=Transformations.map(filterValue,AssignmentFilter::fromSavedValue);
        rows.addSource(filterValue,value -> switchQuery());
    }
    public LiveData<AssignmentFilter> selectedFilter() { return filter; }
    public AssignmentFilter filter() { return AssignmentFilter.fromSavedValue(filterValue.getValue()); }
    public LiveData<List<AssignmentListItem>> rows() { return rows; }
    public LiveData<Long> today() { return today; }
    public LiveData<Set<Long>> pending() { return pending; }
    public LiveData<Event> events() { return events; }
    public long lastSequence() { return sequence; }
    public boolean isPending(long id) { return pending.getValue().contains(id); }

    public void selectFilter(AssignmentFilter next) {
        if (next != filter()) filterValue.setValue(next.name());
    }
    public void refreshDate() {
        long day=DateUtils.todayEpochDay(clock);
        if (today.getValue()!=day) {
            today.setValue(day);
            switchQuery();
        }
    }
    private void switchQuery() {
        if (query!=null) rows.removeSource(query);
        rows.setValue(null); // Loading; never show stale rows under a newly selected chip.
        switch (filter()) {
            case UPCOMING: query=repository.observeUpcoming(today.getValue()); break;
            case OVERDUE: query=repository.observeOverdue(today.getValue()); break;
            case COMPLETED: query=repository.observeCompleted(); break;
            default: query=repository.observeAll();
        }
        rows.addSource(query,values -> rows.setValue(values==null ? Collections.emptyList():values));
    }
    public void setCompleted(long id, boolean completed) {
        if (id<=0 || isPending(id)) return;
        start(id,completed ? Action.COMPLETE:Action.REOPEN,repository.setCompleted(id,completed));
    }
    public void delete(long id) {
        if (id<=0 || isPending(id)) return;
        start(id,Action.DELETE,repository.deleteAssignment(id));
    }
    private void start(long id,Action action,LiveData<OperationResult<Integer>> source) {
        long token=++sequence;
        Set<Long> ids=new HashSet<>(pending.getValue()); ids.add(id); pending.setValue(Collections.unmodifiableSet(ids));
        events.setValue(new Event(token,id,action,OperationResult.Status.PENDING,R.string.assignment_list_working));
        // Observe each in-flight result until completion even when the screen is inactive.
        Observer<OperationResult<Integer>> observer=new Observer<OperationResult<Integer>>() {
          @Override public void onChanged(OperationResult<Integer> result) {
            if (result.status==OperationResult.Status.PENDING) return;
            source.removeObserver(this);
            operations.remove(source);
            Set<Long> remaining=new HashSet<>(pending.getValue()); remaining.remove(id);
            pending.setValue(Collections.unmodifiableSet(remaining));
            int message;
            if (result.status==OperationResult.Status.SUCCESS)
                message=action==Action.DELETE ? R.string.assignment_deleted
                        : action==Action.COMPLETE ? R.string.assignment_list_completed:R.string.assignment_list_reopened;
            else message=result.error==OperationResult.Error.NOT_FOUND ? R.string.assignment_missing:R.string.assignment_list_failed;
            events.setValue(new Event(token,id,action,result.status,message));
          }
        };
        operations.put(source,observer);
        source.observeForever(observer);
    }
    @Override protected void onCleared() {
        for (Map.Entry<LiveData<OperationResult<Integer>>, Observer<OperationResult<Integer>>> entry:operations.entrySet())
            entry.getKey().removeObserver(entry.getValue());
        operations.clear();
        super.onCleared();
    }
    public boolean consume(Event event) {
        Long consumed=state.get("assignment_list_event");
        if (event.status==OperationResult.Status.PENDING || (consumed!=null && consumed>=event.sequence)) return false;
        state.set("assignment_list_event",event.sequence); return true;
    }
}
