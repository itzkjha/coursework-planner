package com.example.courseworkplanner.ui;

import android.view.*;
import android.widget.TextView;
import android.widget.Button;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.example.courseworkplanner.R;
import com.example.courseworkplanner.model.*;
import com.example.courseworkplanner.util.DateUtils;
import java.time.format.*;
import java.util.*;

public class AssignmentAdapter extends ListAdapter<AssignmentListItem,AssignmentAdapter.Holder> {
    public interface Actions {
        void edit(AssignmentListItem item);
        void delete(AssignmentListItem item);
        void complete(AssignmentListItem item);
    }
    private final Actions actions;
    private Set<Long> pending=Collections.emptySet();
    private long today=DateUtils.todayEpochDay();
    public AssignmentAdapter(Actions actions) {
        super(new DiffUtil.ItemCallback<AssignmentListItem>() {
            @Override public boolean areItemsTheSame(@NonNull AssignmentListItem a,@NonNull AssignmentListItem b) {
                return a.assignment.id==b.assignment.id;
            }
            @Override public boolean areContentsTheSame(@NonNull AssignmentListItem a,@NonNull AssignmentListItem b) {
                Assignment x=a.assignment,y=b.assignment;
                return x.courseId==y.courseId && Objects.equals(x.title,y.title) && Objects.equals(x.notes,y.notes)
                        && x.dueEpochDay==y.dueEpochDay && x.priority==y.priority && x.completed==y.completed
                        && x.createdAt==y.createdAt && x.updatedAt==y.updatedAt
                        && Objects.equals(a.courseCode,b.courseCode) && Objects.equals(a.courseName,b.courseName);
            }
        });
        this.actions=actions;setHasStableIds(true);
    }
    public void setPending(Set<Long> ids) {
        Set<Long> changed=new HashSet<>(pending);changed.addAll(ids);
        pending=new HashSet<>(ids);
        for(int i=0;i<getItemCount();i++)if(changed.contains(getItemId(i)))notifyItemChanged(i);
    }
    public void setToday(long day) {
        if(today!=day) {today=day;notifyItemRangeChanged(0,getItemCount());}
    }
    @Override public long getItemId(int position) { return getItem(position).assignment.id; }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent,int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment,parent,false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder,int position) {
        AssignmentListItem item=getItem(position); Assignment a=item.assignment;
        android.content.Context c=holder.itemView.getContext();
        holder.title.setText(a.title);
        holder.course.setText(c.getString(R.string.assignment_course_label,item.courseCode,item.courseName));
        String due=DateUtils.displayDate(a.dueEpochDay);
        holder.due.setText(c.getString(R.string.assignment_list_due,due));
        holder.priority.setText(c.getString(R.string.assignment_priority_label,c.getResources().getStringArray(R.array.assignment_priorities)[a.priority]));
        holder.status.setText(a.completed ? R.string.completed:a.dueEpochDay<today ? R.string.assignment_status_overdue:R.string.assignment_status_incomplete);
        holder.complete.setText(a.completed ? R.string.assignment_reopen:R.string.assignment_complete);
        holder.complete.setContentDescription(c.getString(a.completed ? R.string.assignment_reopen_description:R.string.assignment_complete_description,a.title));
        holder.edit.setContentDescription(c.getString(R.string.assignment_edit_description,a.title));
        holder.delete.setContentDescription(c.getString(R.string.assignment_delete_description,a.title));
        boolean busy=pending.contains(a.id);
        holder.edit.setEnabled(!busy);holder.delete.setEnabled(!busy);holder.complete.setEnabled(!busy);
        holder.progress.setVisibility(busy ? View.VISIBLE:View.GONE);
        // Bind immutable item identity, never a position captured before recycling or a filter change.
        holder.edit.setOnClickListener(v -> actions.edit(item));
        holder.delete.setOnClickListener(v -> actions.delete(item));
        holder.complete.setOnClickListener(v -> actions.complete(item));
    }
    static final class Holder extends RecyclerView.ViewHolder {
        final TextView title,course,due,priority,status;
        final Button edit,delete,complete;
        final ProgressBar progress;
        Holder(View view) {
            super(view);title=view.findViewById(R.id.assignment_row_title);course=view.findViewById(R.id.assignment_row_course);
            due=view.findViewById(R.id.assignment_row_due);priority=view.findViewById(R.id.assignment_row_priority);
            status=view.findViewById(R.id.assignment_row_status);edit=view.findViewById(R.id.assignment_row_edit);
            delete=view.findViewById(R.id.assignment_row_delete);complete=view.findViewById(R.id.assignment_row_complete);
            progress=view.findViewById(R.id.assignment_row_progress);
        }
    }
}
