package com.example.courseworkplanner;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.util.AssignmentFilter;
import com.example.courseworkplanner.util.DateUtils;
import com.example.courseworkplanner.util.DateRefreshController;
import com.example.courseworkplanner.viewmodel.DashboardViewModel;
import com.example.courseworkplanner.viewmodel.AssignmentListViewModel;
import com.example.courseworkplanner.ui.DashboardFragment;
import com.example.courseworkplanner.ui.AssignmentListFragment;
import com.example.courseworkplanner.ui.CourseListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Three destinations; FragmentManager owns restoration across recreation. */
public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_SHOW_COURSES="show_courses";
    private static final String SELECTED = "selected_destination";
    private int selected = R.id.nav_dashboard;
    private BottomNavigationView navigation;
    private OnBackPressedCallback returnToDashboard;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        DashboardViewModel dashboardModel=new ViewModelProvider(this).get(DashboardViewModel.class);
        AssignmentListViewModel listModel=new ViewModelProvider(this).get(AssignmentListViewModel.class);
        getLifecycle().addObserver(new DateRefreshController(getApplicationContext(),DateUtils.provider(),() -> {
            dashboardModel.refreshDate();listModel.refreshDate();
        }));
        navigation = findViewById(R.id.bottom_navigation);
        selected = state == null ? R.id.nav_dashboard : state.getInt(SELECTED, R.id.nav_dashboard);
        returnToDashboard = new OnBackPressedCallback(selected != R.id.nav_dashboard) {
            @Override public void handleOnBackPressed() {
                navigation.setSelectedItemId(R.id.nav_dashboard);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, returnToDashboard);
        // Select before attaching the listener: restored fragments must not be replaced.
        navigation.setSelectedItemId(selected);
        navigation.setOnItemSelectedListener(item -> {
            showDestination(item.getItemId());
            return true;
        });
        navigation.setOnItemReselectedListener(item -> { });
        if (state == null) showDestination(selected);
        if(getIntent().getBooleanExtra(EXTRA_SHOW_COURSES,false)) {getIntent().removeExtra(EXTRA_SHOW_COURSES);navigation.setSelectedItemId(R.id.nav_courses);}
    }
    @Override protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);setIntent(intent);
        if(intent.getBooleanExtra(EXTRA_SHOW_COURSES,false)) {intent.removeExtra(EXTRA_SHOW_COURSES);navigation.setSelectedItemId(R.id.nav_courses);}
    }
    public void openAssignments(AssignmentFilter filter) {
        if(getSupportFragmentManager().isStateSaved())return;
        new ViewModelProvider(this).get(AssignmentListViewModel.class).selectFilter(filter);
        navigation.setSelectedItemId(R.id.nav_assignments);
    }
    private void showDestination(int id) {
        if (getSupportFragmentManager().isStateSaved()) return;
        Fragment fragment;
        if (id == R.id.nav_assignments) fragment = new AssignmentListFragment();
        else if (id == R.id.nav_courses) fragment = new CourseListFragment();
        else fragment = new DashboardFragment();
        selected = id;
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true).replace(R.id.fragment_container, fragment).commitNow();
        returnToDashboard.setEnabled(id != R.id.nav_dashboard);
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt(SELECTED, selected);
        super.onSaveInstanceState(state);
    }
}
