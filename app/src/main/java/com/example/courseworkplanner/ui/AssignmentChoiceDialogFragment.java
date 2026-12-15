package com.example.courseworkplanner.ui;
import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.example.courseworkplanner.R;
public class AssignmentChoiceDialogFragment extends DialogFragment {
    public static AssignmentChoiceDialogFragment create(boolean course,String[] labels,long[] ids,int selected) {
        AssignmentChoiceDialogFragment f=new AssignmentChoiceDialogFragment();Bundle b=new Bundle();
        b.putBoolean("course",course);b.putStringArray("labels",labels);b.putLongArray("ids",ids);b.putInt("selected",selected);f.setArguments(b);return f;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        Bundle b=requireArguments();boolean course=b.getBoolean("course");
        return new MaterialAlertDialogBuilder(requireContext()).setTitle(course ? R.string.assignment_course:R.string.assignment_priority)
            .setSingleChoiceItems(b.getStringArray("labels"),b.getInt("selected"),(dialog,index)-> {
                AssignmentEditActivity a=(AssignmentEditActivity)requireActivity();
                if(course)a.model().selectCourse(b.getLongArray("ids")[index]);else a.model().selectPriority(index);
                dismiss();
            }).setNegativeButton(R.string.cancel,null).create();
    }
}
