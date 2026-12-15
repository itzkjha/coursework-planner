package com.example.courseworkplanner.ui;
import android.app.*;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import java.time.*;
import com.example.courseworkplanner.util.DateUtils;
public class AssignmentDateDialogFragment extends DialogFragment {
    public static AssignmentDateDialogFragment create(Long day) {
        AssignmentDateDialogFragment f=new AssignmentDateDialogFragment();Bundle b=new Bundle();
        b.putLong("day",day==null ? DateUtils.todayEpochDay():day);f.setArguments(b);return f;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        LocalDate d=LocalDate.ofEpochDay(requireArguments().getLong("day"));
        return new DatePickerDialog(requireContext(),(picker,y,m,day)->
            ((AssignmentEditActivity)requireActivity()).model().selectDay(LocalDate.of(y,m+1,day).toEpochDay()),d.getYear(),d.getMonthValue()-1,d.getDayOfMonth());
    }
}
