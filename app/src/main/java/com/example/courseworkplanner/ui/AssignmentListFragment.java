package com.example.courseworkplanner.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.AssignmentListItem;
import com.example.courseworkplanner.util.AssignmentFilter;
import com.example.courseworkplanner.viewmodel.AssignmentListViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;

public class AssignmentListFragment extends Fragment {
    private AssignmentListViewModel model;
    public AssignmentListFragment() {super(R.layout.fragment_assignment_list);}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle state) {
        model=new ViewModelProvider(requireActivity()).get(AssignmentListViewModel.class);
        RecyclerView list=view.findViewById(R.id.assignment_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        AssignmentAdapter adapter=new AssignmentAdapter(new AssignmentAdapter.Actions() {
            public void edit(AssignmentListItem item) {
                if(!model.isPending(item.assignment.id)) startActivity(new Intent(requireContext(),AssignmentEditActivity.class)
                        .putExtra(AssignmentEditActivity.EXTRA_ID,item.assignment.id));
            }
            public void delete(AssignmentListItem item) {
                if(!model.isPending(item.assignment.id) && getParentFragmentManager().findFragmentByTag("assignment_list_delete")==null)
                    AssignmentListDeleteDialogFragment.create(item.assignment.id).show(getParentFragmentManager(),"assignment_list_delete");
            }
            public void complete(AssignmentListItem item) {model.setCompleted(item.assignment.id,!item.assignment.completed);}
        });
        list.setAdapter(adapter);
        view.findViewById(R.id.add_assignment).setOnClickListener(v -> startActivity(new Intent(requireContext(),AssignmentEditActivity.class)));
        ChipGroup filters=view.findViewById(R.id.assignment_filters);
        filters.setOnCheckedStateChangeListener((group,ids) -> {
            if(!ids.isEmpty())model.selectFilter(filterFor(ids.get(0)));
        });
        model.selectedFilter().observe(getViewLifecycleOwner(),filter -> {
            filters.check(chipFor(filter));updateEmpty(view,filter);
        });
        model.rows().observe(getViewLifecycleOwner(),rows -> {
            boolean loading=rows==null,empty=!loading&&rows.isEmpty();
            view.findViewById(R.id.assignment_list_loading).setVisibility(loading ? View.VISIBLE:View.GONE);
            view.findViewById(R.id.assignment_list_empty).setVisibility(empty ? View.VISIBLE:View.GONE);
            list.setVisibility(loading||empty ? View.GONE:View.VISIBLE);
            adapter.submitList(rows==null ? new ArrayList<>():new ArrayList<>(rows));
        });
        model.today().observe(getViewLifecycleOwner(),adapter::setToday);
        model.pending().observe(getViewLifecycleOwner(),adapter::setPending);
        model.events().observe(getViewLifecycleOwner(),event -> {
            if(event!=null && model.consume(event)) Snackbar.make(view,event.message,Snackbar.LENGTH_LONG)
                    .setAnchorView(requireActivity().findViewById(R.id.bottom_navigation)).show();
        });
    }
    @Override public void onResume() {super.onResume();if(model!=null)model.refreshDate();}
    private static AssignmentFilter filterFor(int id) {
        if(id==R.id.filter_upcoming)return AssignmentFilter.UPCOMING;
        if(id==R.id.filter_overdue)return AssignmentFilter.OVERDUE;
        if(id==R.id.filter_completed)return AssignmentFilter.COMPLETED;
        return AssignmentFilter.ALL;
    }
    private static int chipFor(AssignmentFilter filter) {
        switch(filter) {
            case UPCOMING:return R.id.filter_upcoming;
            case OVERDUE:return R.id.filter_overdue;
            case COMPLETED:return R.id.filter_completed;
            default:return R.id.filter_all;
        }
    }
    private static void updateEmpty(View view,AssignmentFilter filter) {
        int message=filter==AssignmentFilter.UPCOMING ? R.string.assignment_empty_upcoming
                : filter==AssignmentFilter.OVERDUE ? R.string.assignment_empty_overdue
                : filter==AssignmentFilter.COMPLETED ? R.string.assignment_empty_completed:R.string.assignment_empty_all;
        ((TextView)view.findViewById(R.id.assignment_list_empty)).setText(message);
    }
    @Override public void onDestroyView() {
        ((RecyclerView)requireView().findViewById(R.id.assignment_list)).setAdapter(null);
        super.onDestroyView();
    }
}
