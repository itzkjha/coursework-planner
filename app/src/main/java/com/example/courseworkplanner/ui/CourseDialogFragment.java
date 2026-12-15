package com.example.courseworkplanner.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.util.CourseValidation;
import com.example.courseworkplanner.util.OperationResult;
import com.example.courseworkplanner.viewmodel.CourseViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CourseDialogFragment extends DialogFragment {
    private CourseViewModel model;
    private TextInputEditText code, name;
    private TextInputLayout codeField, nameField;
    private TextView error;
    private View progress;
    private boolean finished;
    public static CourseDialogFragment forCourse(Course course) {
        CourseDialogFragment dialog = new CourseDialogFragment();
        Bundle args = new Bundle();
        if (course != null) { args.putLong("id", course.id); args.putString("code", course.code); args.putString("name", course.name); }
        dialog.setArguments(args); return dialog;
    }
    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        model = new ViewModelProvider(this).get(CourseViewModel.class);
        View content = getLayoutInflater().inflate(R.layout.dialog_course, null);
        code=content.findViewById(R.id.course_code_input); name=content.findViewById(R.id.course_name_input);
        codeField=content.findViewById(R.id.course_code_field); nameField=content.findViewById(R.id.course_name_field);
        error=content.findViewById(R.id.course_dialog_error); progress=content.findViewById(R.id.course_saving);
        Bundle values = state == null ? requireArguments() : state;
        code.setText(values.getString("code", "")); name.setText(values.getString("name", ""));
        clearErrorWhenEdited(code, codeField); clearErrorWhenEdited(name, nameField);
        if (state != null && state.getBoolean("pending") && !model.isBusy()) {
            error.setText(R.string.course_interrupted); error.setVisibility(View.VISIBLE);
        }
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(id() == 0 ? R.string.add_course : R.string.edit_course_title)
                .setView(content).setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, (d, which) -> dismiss()).create();
        model.operation().observe(this, result -> render(result));
        return dialog;
    }
    @Override public void onStart() {
        super.onStart();
        AlertDialog dialog=(AlertDialog) requireDialog();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> save());
        render(model.operation().getValue());
    }
    private long id() { return requireArguments().getLong("id", 0); }
    private String text(TextInputEditText field) { return field.getText() == null ? "" : field.getText().toString(); }
    private boolean validate() {
        CourseValidation.Problem c=CourseValidation.code(text(code)), n=CourseValidation.name(text(name));
        codeField.setError(c == CourseValidation.Problem.REQUIRED ? getString(R.string.code_required)
                : c == CourseValidation.Problem.TOO_LONG ? getString(R.string.code_too_long) : null);
        nameField.setError(n == CourseValidation.Problem.REQUIRED ? getString(R.string.name_required)
                : n == CourseValidation.Problem.TOO_LONG ? getString(R.string.name_too_long) : null);
        if (c != CourseValidation.Problem.NONE) code.requestFocus();
        else if (n != CourseValidation.Problem.NONE) name.requestFocus();
        return c == CourseValidation.Problem.NONE && n == CourseValidation.Problem.NONE;
    }
    private void clearErrorWhenEdited(TextInputEditText input, TextInputLayout field) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable value) { field.setError(null); }
        });
    }
    private void save() {
        if (model.isBusy() || !validate()) return;
        error.setVisibility(View.GONE);
        model.save(id(), text(code), text(name));
    }
    private void render(OperationResult<?> result) {
        if (getDialog() == null || !getDialog().isShowing()) return;
        boolean busy=model.isBusy();
        AlertDialog dialog=(AlertDialog) getDialog();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!busy);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!busy);
        code.setEnabled(!busy); name.setEnabled(!busy); setCancelable(!busy);
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        if (result == null || busy) return;
        if (result.status == OperationResult.Status.SUCCESS && !finished) {
            finished=true;
            Bundle data=new Bundle(); data.putInt("message", R.string.course_saved);
            getParentFragmentManager().setFragmentResult(CourseListFragment.CHANGED, data);
            dismiss();
        } else if (result.status == OperationResult.Status.ERROR) {
            error.setText(result.error == OperationResult.Error.NOT_FOUND ? R.string.course_missing : R.string.course_save_failed);
            error.setVisibility(View.VISIBLE);
            if (result.error == OperationResult.Error.NOT_FOUND) dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        }
    }
    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        state.putString("code",text(code)); state.putString("name",text(name)); state.putBoolean("pending",model.isBusy());
        super.onSaveInstanceState(state);
    }
}
