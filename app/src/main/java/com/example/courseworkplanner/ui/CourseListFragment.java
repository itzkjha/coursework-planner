package com.example.courseworkplanner.ui;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.viewmodel.CourseViewModel;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;

public class CourseListFragment extends Fragment {
    public static final String CHANGED = "course_changed";
    public CourseListFragment() { super(R.layout.fragment_course_list); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        CourseViewModel model = new ViewModelProvider(this).get(CourseViewModel.class);
        RecyclerView list = view.findViewById(R.id.course_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        CourseAdapter adapter = new CourseAdapter(new CourseAdapter.Actions() {
            @Override public void edit(Course course) { showEditor(course); }
            @Override public void delete(Course course) {
                if (getParentFragmentManager().findFragmentByTag("delete_course") == null)
                    ConfirmDeleteDialogFragment.forCourse(course).show(getParentFragmentManager(), "delete_course");
            }
        });
        list.setAdapter(adapter);
        view.findViewById(R.id.add_course).setOnClickListener(v -> showEditor(null));
        model.courses().observe(getViewLifecycleOwner(), courses -> {
            view.findViewById(R.id.course_loading).setVisibility(View.GONE);
            boolean empty = courses == null || courses.isEmpty();
            view.findViewById(R.id.course_empty).setVisibility(empty ? View.VISIBLE : View.GONE);
            list.setVisibility(empty ? View.GONE : View.VISIBLE);
            adapter.submitList(courses == null ? new ArrayList<>() : new ArrayList<>(courses));
        });
        getParentFragmentManager().setFragmentResultListener(CHANGED, getViewLifecycleOwner(), (key, data) ->
                Snackbar.make(view, data.getInt("message", R.string.course_saved), Snackbar.LENGTH_SHORT)
                        .setAnchorView(requireActivity().findViewById(R.id.bottom_navigation)).show());
    }
    private void showEditor(Course course) {
        if (getParentFragmentManager().findFragmentByTag("course_editor") == null)
            CourseDialogFragment.forCourse(course).show(getParentFragmentManager(), "course_editor");
    }
    @Override public void onDestroyView() {
        RecyclerView list = requireView().findViewById(R.id.course_list);
        list.setAdapter(null);
        super.onDestroyView();
    }
}
