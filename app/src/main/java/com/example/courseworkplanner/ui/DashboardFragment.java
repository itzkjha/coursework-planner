package com.example.courseworkplanner.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.MainActivity;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.util.AssignmentFilter;
import com.example.courseworkplanner.viewmodel.DashboardViewModel;

public class DashboardFragment extends Fragment {
    private DashboardViewModel model;
    private static final int[] CARDS={R.id.dashboard_total_card,R.id.dashboard_upcoming_card,R.id.dashboard_overdue_card,R.id.dashboard_completed_card};
    private static final int[] COUNTS={R.id.dashboard_total_count,R.id.dashboard_upcoming_count,R.id.dashboard_overdue_count,R.id.dashboard_completed_count};
    private static final int[] LABELS={R.string.total_assignments,R.string.upcoming,R.string.overdue,R.string.completed};
    public DashboardFragment() {super(R.layout.fragment_dashboard);}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle state) {
        model=new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);
        view.findViewById(R.id.add_assignment).setOnClickListener(v -> startActivity(new Intent(requireContext(),AssignmentEditActivity.class)));
        AssignmentFilter[] filters={AssignmentFilter.ALL,AssignmentFilter.UPCOMING,AssignmentFilter.OVERDUE,AssignmentFilter.COMPLETED};
        for(int i=0;i<CARDS.length;i++) {
            AssignmentFilter filter=filters[i];
            view.findViewById(CARDS[i]).setOnClickListener(v -> ((MainActivity)requireActivity()).openAssignments(filter));
        }
        model.counts().observe(getViewLifecycleOwner(),counts -> {
            boolean loading=counts==null;
            view.findViewById(R.id.dashboard_loading).setVisibility(loading ? View.VISIBLE:View.GONE);
            view.findViewById(R.id.dashboard_empty).setVisibility(!loading&&counts.total==0 ? View.VISIBLE:View.GONE);
            long[] values=loading ? null:new long[]{counts.total,counts.upcoming,counts.overdue,counts.completed};
            for(int i=0;i<CARDS.length;i++) {
                TextView number=view.findViewById(COUNTS[i]);View card=view.findViewById(CARDS[i]);
                card.setEnabled(!loading);number.setText(loading ? "":getString(R.string.dashboard_count,values[i]));
                card.setContentDescription(loading ? getString(R.string.dashboard_card_loading,getString(LABELS[i]))
                        :getString(R.string.dashboard_card_description,getString(LABELS[i]),values[i],getString(filterLabel(filters[i]))));
            }
        });
    }
    private static int filterLabel(AssignmentFilter filter) {
        switch(filter) {
            case UPCOMING:return R.string.upcoming;
            case OVERDUE:return R.string.overdue;
            case COMPLETED:return R.string.completed;
            default:return R.string.assignment_filter_all;
        }
    }
    @Override public void onResume() {super.onResume();if(model!=null)model.refreshDate();}
}
