package com.example.courseworkplanner.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.courseworkplanner.data.PlannerRepository;
import com.example.courseworkplanner.model.DashboardCounts;
import com.example.courseworkplanner.util.*;

public class DashboardViewModel extends AndroidViewModel {
    private final PlannerRepository repository;
    private final DateProvider clock;
    private final MediatorLiveData<DashboardCounts> counts=new MediatorLiveData<>();
    private LiveData<DashboardCounts> query;
    private long today;
    public DashboardViewModel(@NonNull Application application) {
        this(application,DateUtils.provider());
    }
    public DashboardViewModel(@NonNull Application application,DateProvider clock) {
        super(application);this.clock=clock;repository=PlannerRepository.getInstance(application);
        today=DateUtils.todayEpochDay(clock);switchQuery();
    }
    public LiveData<DashboardCounts> counts() {return counts;}
    public void refreshDate() {
        long current=DateUtils.todayEpochDay(clock);
        if(today!=current) {today=current;switchQuery();}
    }
    private void switchQuery() {
        if(query!=null)counts.removeSource(query);
        counts.setValue(null);
        query=repository.observeCounts(today);
        counts.addSource(query,counts::setValue);
    }
}
