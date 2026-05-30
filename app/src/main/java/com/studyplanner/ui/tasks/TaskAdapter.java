package com.studyplanner.ui.tasks;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studyplanner.R;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.Task;
import com.studyplanner.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.VH> {

    public interface Listener {
        void onToggle(Task task, boolean checked);
        void onDelete(Task task);
    }

    private Map<Integer, Subject> subjectMap = new HashMap<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void updateSubjectMap(Map<Integer, Subject> map) {
        this.subjectMap = map != null ? map : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Task t = getItem(pos);
        Subject sub = subjectMap.get(t.subjectId);

        h.cb.setOnCheckedChangeListener(null);
        h.cb.setChecked(t.isCompleted);
        h.tvTitle.setText(t.title);

        // Due date
        if (t.dueDateMillis != null && t.dueDateMillis > 0) {
            h.tvDue.setVisibility(View.VISIBLE);
            h.tvDue.setText(DateUtils.formatShort(t.dueDateMillis));
        } else {
            h.tvDue.setVisibility(View.GONE);
        }

        // Subject chip color
        String hex = sub != null ? sub.colorHex : "#6750A4";
        h.tvSubject.setText(sub != null ? sub.emoji + " " + sub.name : "—");
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(24f);
        try { gd.setColor(Color.parseColor(hex) & 0x33FFFFFF | (Color.parseColor(hex) & 0xFF000000)); }
        catch (Exception e) { gd.setColor(0x336750A4); }
        h.tvSubject.setBackground(gd);

        // Priority dot
        int priorityColor = t.priority == Task.PRIORITY_HIGH   ? 0xFFEF4444 :
                            t.priority == Task.PRIORITY_MEDIUM  ? 0xFFF59E0B : 0xFF22C55E;
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(priorityColor);
        h.priorityDot.setBackground(dot);

        h.cb.setOnCheckedChangeListener((btn, checked) -> listener.onToggle(t, checked));
        h.itemView.setOnLongClickListener(v -> { listener.onDelete(t); return true; });
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox cb;
        TextView tvTitle, tvDue, tvSubject;
        View     priorityDot;
        VH(View v) {
            super(v);
            cb          = v.findViewById(R.id.cbTask);
            tvTitle     = v.findViewById(R.id.tvTitle);
            tvDue       = v.findViewById(R.id.tvDue);
            tvSubject   = v.findViewById(R.id.tvSubject);
            priorityDot = v.findViewById(R.id.priorityDot);
        }
    }

    private static final DiffUtil.ItemCallback<Task> DIFF = new DiffUtil.ItemCallback<Task>() {
        @Override public boolean areItemsTheSame(@NonNull Task a, @NonNull Task b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Task a, @NonNull Task b) {
            return a.isCompleted == b.isCompleted && a.title.equals(b.title);
        }
    };
}
