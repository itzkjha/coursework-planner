package com.example.courseworkplanner;

import android.content.pm.ActivityInfo;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.fragment.app.Fragment;
import com.example.courseworkplanner.ui.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class NavigationShellTest {
    private void destination(ActivityScenario<MainActivity> scenario, int id, Class<?> type) {
        scenario.onActivity(activity -> {
            assertEquals(id, ((BottomNavigationView) activity.findViewById(R.id.bottom_navigation)).getSelectedItemId());
            Fragment current = activity.getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            assertTrue(type.isInstance(current));
            assertEquals(1, activity.getSupportFragmentManager().getFragments().size());
        });
    }
    @Test public void repeatedNavigationAndBack() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
            for (int i=0; i<3; i++) {
                onView(withId(R.id.nav_assignments)).perform(click());
                destination(scenario, R.id.nav_assignments, AssignmentListFragment.class);
                onView(withId(R.id.nav_courses)).perform(click());
                destination(scenario, R.id.nav_courses, CourseListFragment.class);
                onView(withId(R.id.nav_dashboard)).perform(click());
                destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
            }
            onView(withId(R.id.nav_assignments)).perform(click());
            pressBack(); destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
            onView(withId(R.id.nav_courses)).perform(click());
            pressBack(); destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
            pressBackUnconditionally();
            // Android 12+ backgrounds a root launcher activity on Back.
            assertFalse(scenario.getState().isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED));
        }
    }
    @Test public void eachDestinationSurvivesRecreationWithoutDuplicates() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.recreate(); destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
            onView(withId(R.id.nav_assignments)).perform(click());
            scenario.recreate(); destination(scenario, R.id.nav_assignments, AssignmentListFragment.class);
            onView(withId(R.id.nav_courses)).perform(click());
            scenario.recreate(); destination(scenario, R.id.nav_courses, CourseListFragment.class);
            pressBack(); destination(scenario, R.id.nav_dashboard, DashboardFragment.class);
        }
    }
    @Test public void selectionSurvivesLandscapeAndPortrait() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.nav_courses)).perform(click());
            scenario.onActivity(a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
            onView(withId(R.id.nav_courses)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
            destination(scenario, R.id.nav_courses, CourseListFragment.class);
            scenario.onActivity(a -> a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
            onView(withId(R.id.nav_courses)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
            destination(scenario, R.id.nav_courses, CourseListFragment.class);
        }
    }
}
