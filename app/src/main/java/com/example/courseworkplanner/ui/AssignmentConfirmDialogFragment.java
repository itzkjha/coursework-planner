package com.example.courseworkplanner.ui;
import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.example.courseworkplanner.R;
public class AssignmentConfirmDialogFragment extends DialogFragment {
    public static AssignmentConfirmDialogFragment create(boolean delete) {
        AssignmentConfirmDialogFragment f=new AssignmentConfirmDialogFragment();Bundle b=new Bundle();b.putBoolean("delete",delete);f.setArguments(b);return f;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        boolean delete=requireArguments().getBoolean("delete");
        return new MaterialAlertDialogBuilder(requireContext())
            .setTitle(delete ? R.string.assignment_delete_title:R.string.assignment_discard_title)
            .setMessage(delete ? R.string.assignment_delete_message:R.string.assignment_discard_message)
            .setNegativeButton(R.string.cancel,null)
            .setPositiveButton(delete ? R.string.delete:R.string.assignment_discard,(dialog,which)-> {
                AssignmentEditActivity a=(AssignmentEditActivity)requireActivity();
                if(delete)a.model().delete();else a.finish();
            }).create();
    }
}
