package com.example.courseworkplanner.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.Course;

public class CourseAdapter extends ListAdapter<Course, CourseAdapter.Holder> {
    public interface Actions { void edit(Course course); void delete(Course course); }
    private final Actions actions;
    public CourseAdapter(Actions actions) {
        super(new DiffUtil.ItemCallback<Course>() {
            @Override public boolean areItemsTheSame(@NonNull Course a, @NonNull Course b) {
                return a.id == b.id;
            }
            @Override public boolean areContentsTheSame(@NonNull Course a, @NonNull Course b) {
                return a.code.equals(b.code) && a.name.equals(b.name);
            }
        });
        this.actions = actions;
        setHasStableIds(true);
    }
    @Override public long getItemId(int position) { return getItem(position).id; }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Course course = getItem(position);
        holder.code.setText(course.code);
        holder.name.setText(course.name);
        holder.edit.setContentDescription(holder.itemView.getContext().getString(R.string.edit_course_description, course.code));
        holder.delete.setContentDescription(holder.itemView.getContext().getString(R.string.delete_course_description, course.code));
        // Bind the record itself, never a stale adapter position.
        holder.edit.setOnClickListener(v -> actions.edit(course));
        holder.delete.setOnClickListener(v -> actions.delete(course));
    }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView code, name;
        final View edit, delete;
        Holder(View view) {
            super(view); code=view.findViewById(R.id.course_code); name=view.findViewById(R.id.course_name);
            edit=view.findViewById(R.id.edit_course); delete=view.findViewById(R.id.delete_course);
        }
    }
}
