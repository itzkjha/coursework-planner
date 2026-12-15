package com.example.courseworkplanner.ui;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.util.OperationResult;
import com.example.courseworkplanner.viewmodel.CourseViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ConfirmDeleteDialogFragment extends DialogFragment {
    private CourseViewModel model;
    private boolean missing, finished;
    public static ConfirmDeleteDialogFragment forCourse(Course course) {
        ConfirmDeleteDialogFragment dialog=new ConfirmDeleteDialogFragment();
        Bundle args=new Bundle(); args.putLong("id",course.id); args.putString("code",course.code); args.putString("name",course.name);
        dialog.setArguments(args); return dialog;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        model=new ViewModelProvider(this).get(CourseViewModel.class);
        AlertDialog dialog=new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_course_title)
                .setMessage(getString(R.string.delete_course_prompt,requireArguments().getString("code"), requireArguments().getString("name")))
                .setPositiveButton(R.string.delete, null).setNegativeButton(R.string.cancel,(d,w)->dismiss()).create();
        model.operation().observe(this, result -> render(result));
        model.course(requireArguments().getLong("id")).observe(this, course -> {
            missing=course == null;
            if (!model.isBusy() && model.operation().getValue() == null && getDialog()!=null) {
                AlertDialog current=(AlertDialog)getDialog();
                current.setMessage(missing ? getString(R.string.course_missing)
                        : getString(R.string.delete_course_prompt,course.code,course.name));
                if (current.getButton(AlertDialog.BUTTON_POSITIVE)!=null)
                    current.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!missing);
            }
        });
        return dialog;
    }
    @Override public void onStart() {
        super.onStart();
        ((AlertDialog)requireDialog()).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!missing && !model.isBusy()) model.delete(requireArguments().getLong("id"));
        });
        render(model.operation().getValue());
    }
    private void render(OperationResult<?> result) {
        if (getDialog()==null || !getDialog().isShowing()) return;
        AlertDialog dialog=(AlertDialog)getDialog(); boolean busy=model.isBusy();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!busy && !missing);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!busy); setCancelable(!busy);
        if (busy) { dialog.setMessage(getString(R.string.course_deleting)); return; }
        if (result==null) return;
        if (result.status==OperationResult.Status.SUCCESS && !finished) {
            finished=true; Bundle data=new Bundle();data.putInt("message",R.string.course_deleted);
            getParentFragmentManager().setFragmentResult(CourseListFragment.CHANGED,data); dismiss();
        } else if (result.status==OperationResult.Status.ERROR) {
            int message=result.error==OperationResult.Error.COURSE_IN_USE ? R.string.course_in_use
                    : result.error==OperationResult.Error.NOT_FOUND ? R.string.course_missing : R.string.course_delete_failed;
            dialog.setMessage(getString(message));
            if (result.error==OperationResult.Error.NOT_FOUND || result.error==OperationResult.Error.COURSE_IN_USE)
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        }
    }
}
