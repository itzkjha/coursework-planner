package com.example.courseworkplanner.ui;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.util.OperationResult;
import com.example.courseworkplanner.viewmodel.AssignmentListViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AssignmentListDeleteDialogFragment extends DialogFragment {
    private AssignmentListViewModel model;
    private long after;
    private int message=R.string.assignment_delete_message;
    private boolean unavailable;
    public static AssignmentListDeleteDialogFragment create(long id) {
        AssignmentListDeleteDialogFragment f=new AssignmentListDeleteDialogFragment();Bundle args=new Bundle();
        args.putLong("id",id);f.setArguments(args);return f;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        model=new ViewModelProvider(requireActivity()).get(AssignmentListViewModel.class);
        after=state==null ? model.lastSequence():state.getLong("after");
        if(state!=null) {message=state.getInt("message",message);unavailable=state.getBoolean("unavailable");}
        AlertDialog dialog=new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.assignment_delete_title)
                .setMessage(message).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.delete,null).create();
        model.pending().observe(this,ids -> render());
        model.events().observe(this,event -> {
            if(event==null || event.id!=id() || event.action!=AssignmentListViewModel.Action.DELETE || event.sequence<=after)return;
            if(event.status==OperationResult.Status.SUCCESS) {dismiss();return;}
            if(event.status==OperationResult.Status.ERROR) {message=event.message;unavailable=message==R.string.assignment_missing;}
            render();
        });
        return dialog;
    }
    private long id() {return requireArguments().getLong("id");}
    @Override public void onStart() {
        super.onStart();
        ((AlertDialog)requireDialog()).getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> model.delete(id()));
        render();
    }
    private void render() {
        if(getDialog()==null || !getDialog().isShowing())return;
        AlertDialog dialog=(AlertDialog)getDialog();boolean busy=model.isPending(id());
        dialog.setMessage(getString(busy ? R.string.assignment_list_working:message));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!busy&&!unavailable);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!busy);setCancelable(!busy);
    }
    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        state.putLong("after",after);state.putInt("message",message);state.putBoolean("unavailable",unavailable);
        super.onSaveInstanceState(state);
    }
}
