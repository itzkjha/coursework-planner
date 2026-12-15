package com.example.courseworkplanner.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.*;
import androidx.lifecycle.ViewModelProvider;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.MainActivity;
import com.example.courseworkplanner.model.Course;
import com.example.courseworkplanner.util.AssignmentValidation;
import com.example.courseworkplanner.viewmodel.AssignmentEditViewModel;
import com.google.android.material.textfield.TextInputLayout;
import com.example.courseworkplanner.util.DateUtils;
import java.time.format.*;

public class AssignmentEditActivity extends AppCompatActivity {
    public static final String EXTRA_ID="assignment_id";
    private AssignmentEditViewModel model;
    private EditText title,notes;
    private TextInputLayout titleField,notesField;
    private TextView courseError,dateError,error;
    private Button course,date,priority,save;
    private boolean binding,handled;
    public AssignmentEditViewModel model() { return model; }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);EdgeToEdge.enable(this);setContentView(R.layout.activity_assignment_edit);
        setSupportActionBar(findViewById(R.id.assignment_toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.assignment_editor_root),(v,insets)-> {
            Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());
            Insets ime=insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,ime.bottom));return insets;
        });
        title=findViewById(R.id.assignment_title_input);notes=findViewById(R.id.assignment_notes_input);
        titleField=findViewById(R.id.assignment_title_field);notesField=findViewById(R.id.assignment_notes_field);
        course=findViewById(R.id.assignment_course_button);date=findViewById(R.id.assignment_date_button);
        priority=findViewById(R.id.assignment_priority_button);save=findViewById(R.id.assignment_save);
        courseError=findViewById(R.id.assignment_course_error);dateError=findViewById(R.id.assignment_date_error);error=findViewById(R.id.assignment_editor_error);
        model=new ViewModelProvider(this).get(AssignmentEditViewModel.class);
        long requested=getIntent().hasExtra(EXTRA_ID) ? getIntent().getLongExtra(EXTRA_ID,-1):0;
        model.initialize(getIntent().hasExtra(EXTRA_ID)&&requested<=0 ? -1:requested);
        setTitle(model.id()==0 ? R.string.assignment_create_title:R.string.assignment_edit_title);
        TextWatcher watcher=new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) { }
            public void onTextChanged(CharSequence s,int start,int before,int count) {
                if(!binding) { model.text(title.getText().toString(),notes.getText().toString());titleField.setError(null);notesField.setError(null); }
            }
            public void afterTextChanged(Editable e) { }
        };
        title.addTextChangedListener(watcher);notes.addTextChangedListener(watcher);
        course.setOnClickListener(v -> chooseCourse());
        date.setOnClickListener(v -> {if(getSupportFragmentManager().findFragmentByTag("assignment_date")==null)
            AssignmentDateDialogFragment.create(model.day()).show(getSupportFragmentManager(),"assignment_date");});
        priority.setOnClickListener(v -> {if(getSupportFragmentManager().findFragmentByTag("assignment_choice")==null)
            AssignmentChoiceDialogFragment.create(false,getResources().getStringArray(R.array.assignment_priorities),null,model.priority()).show(getSupportFragmentManager(),"assignment_choice");});
        save.setOnClickListener(v -> { if(validate())model.save(); });
        findViewById(R.id.assignment_go_courses).setOnClickListener(v -> {
            Intent intent=new Intent(this,MainActivity.class).putExtra(MainActivity.EXTRA_SHOW_COURSES,true);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(intent);finish();
        });
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { leave(); }
        });
        model.changes().observe(this,value -> render());
    }
    private void chooseCourse() {
        if(getSupportFragmentManager().findFragmentByTag("assignment_choice")!=null)return;
        String[] labels=new String[model.courses().size()];long[] ids=new long[labels.length];int selected=-1;
        for(int i=0;i<labels.length;i++) { Course c=model.courses().get(i);labels[i]=getString(R.string.assignment_course_label,c.code,c.name);ids[i]=c.id;if(c.id==model.courseId())selected=i; }
        AssignmentChoiceDialogFragment.create(true,labels,ids,selected).show(getSupportFragmentManager(),"assignment_choice");
    }
    private boolean validate() {
        model.text(title.getText().toString(),notes.getText().toString());
        boolean valid=model.valid();
        titleField.setError(AssignmentValidation.title(model.title()) ? null:getString(model.title().trim().isEmpty() ? R.string.assignment_title_required:R.string.assignment_title_long));
        notesField.setError(AssignmentValidation.notes(model.notes()) ? null:getString(R.string.assignment_notes_long));
        courseError.setText(model.validCourse() ? "":getString(R.string.assignment_course_required));
        dateError.setText(AssignmentValidation.date(model.day()) ? "":getString(R.string.assignment_date_required));
        if(titleField.getError()!=null)title.requestFocus();else if(notesField.getError()!=null)notes.requestFocus();
        return valid;
    }
    private void render() {
        if(model.finished() && !handled) {
            handled=true;setResult(RESULT_OK,new Intent().putExtra(EXTRA_ID,model.resultId()).putExtra("deleted",model.deleted()));
            Toast.makeText(this,model.deleted() ? R.string.assignment_deleted:R.string.assignment_saved,Toast.LENGTH_LONG).show();finish();return;
        }
        binding=true;
        if(!title.getText().toString().equals(model.title()))title.setText(model.title());
        if(!notes.getText().toString().equals(model.notes()))notes.setText(model.notes());
        binding=false;
        String selected=getString(R.string.assignment_choose_course);
        for(Course c:model.courses())if(c.id==model.courseId())selected=getString(R.string.assignment_course_label,c.code,c.name);
        course.setText(selected);course.setContentDescription(getString(R.string.assignment_course)+": "+selected);
        date.setText(model.day()==null ? getString(R.string.assignment_choose_date):DateUtils.displayDate(model.day()));
        date.setContentDescription(getString(R.string.assignment_due_date)+": "+date.getText());
        priority.setText(getString(R.string.assignment_priority_label,getResources().getStringArray(R.array.assignment_priorities)[model.priority()]));
        boolean enabled=!model.loading()&&!model.busy()&&!model.missing()&&!model.uncertain();
        title.setEnabled(enabled);notes.setEnabled(enabled);date.setEnabled(enabled);priority.setEnabled(enabled);
        course.setEnabled(enabled&&!model.courses().isEmpty());save.setEnabled(enabled&&!model.courses().isEmpty());
        findViewById(R.id.assignment_editor_progress).setVisibility(model.loading()||model.busy() ? View.VISIBLE:View.GONE);
        findViewById(R.id.assignment_no_courses).setVisibility(model.coursesLoaded()&&model.courses().isEmpty() ? View.VISIBLE:View.GONE);
        findViewById(R.id.assignment_go_courses).setEnabled(!model.busy());
        error.setText(model.missing() ? getString(R.string.assignment_missing):model.error());
        error.setVisibility(error.getText().length()==0 ? View.GONE:View.VISIBLE);
        if(model.courseId()>0&&!model.validCourse()&&model.coursesLoaded())courseError.setText(R.string.assignment_course_changed);else courseError.setText("");
        if(model.day()!=null)dateError.setText("");
        invalidateOptionsMenu();
    }
    private void leave() {
        if(model.busy()) {Toast.makeText(this,R.string.assignment_wait,Toast.LENGTH_SHORT).show();return;}
        if(!model.dirty()) {finish();return;}
        if(getSupportFragmentManager().findFragmentByTag("assignment_confirm")==null)
            AssignmentConfirmDialogFragment.create(false).show(getSupportFragmentManager(),"assignment_confirm");
    }
    @Override public boolean onSupportNavigateUp() {leave();return true;}
    @Override public boolean onCreateOptionsMenu(Menu menu) {getMenuInflater().inflate(R.menu.assignment_edit_menu,menu);return true;}
    @Override public boolean onPrepareOptionsMenu(Menu menu) {
        menu.findItem(R.id.assignment_delete).setVisible(model!=null&&model.id()>0).setEnabled(model!=null&&!model.loading()&&!model.busy()&&!model.missing());return super.onPrepareOptionsMenu(menu);
    }
    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId()==R.id.assignment_delete) {
            if(getSupportFragmentManager().findFragmentByTag("assignment_confirm")==null)
                AssignmentConfirmDialogFragment.create(true).show(getSupportFragmentManager(),"assignment_confirm");return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
