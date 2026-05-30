package com.studyplanner.ui.schedule;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studyplanner.R;
import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.util.DateUtils;

import java.util.HashMap;
import java.util.Map;

public class SessionAdapter extends ListAdapter<StudySession, SessionAdapter.VH> {

    public interface Listener {
        void onEdit(StudySession s);
        void onDelete(StudySession s);
        void onToggleComplete(StudySession s);
    }

    private Map<Integer, Subject> subjectMap = new HashMap<>();
    private final Listener listener;

    public SessionAdapter(Listener listener) {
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
                .inflate(R.layout.item_session, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StudySession s = getItem(pos);
        Subject sub = subjectMap.get(s.subjectId);

        h.tvTime.setText(DateUtils.formatTime(s.startHour, s.startMinute));
        h.tvTitle.setText(s.title);
        h.tvDuration.setText(DateUtils.formatDuration(s.durationMinutes));
        h.tvSubject.setText(sub != null ? sub.emoji + " " + sub.name : "—");

        // Color dot
        String hex = sub != null ? sub.colorHex : "#6750A4";
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        try { gd.setColor(Color.parseColor(hex)); } catch (Exception e) { gd.setColor(0xFF6750A4); }
        h.colorDot.setBackground(gd);

        // Strike-through if completed
        h.tvTitle.setPaintFlags(s.isCompleted
                ? h.tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                : h.tvTitle.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);

        h.itemView.setOnClickListener(v -> listener.onToggleComplete(s));
        h.itemView.setOnLongClickListener(v -> { showMenu(v, s); return true; });
    }

    private void showMenu(View anchor, StudySession s) {
        androidx.appcompat.widget.PopupMenu popup =
                new androidx.appcompat.widget.PopupMenu(anchor.getContext(), anchor);
        popup.getMenu().add(0, 0, 0, anchor.getContext().getString(R.string.edit_session));
        popup.getMenu().add(0, 1, 1, anchor.getContext().getString(R.string.delete));
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 0) listener.onEdit(s);
            else listener.onDelete(s);
            return true;
        });
        popup.show();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTime, tvTitle, tvDuration, tvSubject;
        View     colorDot;
        VH(View v) {
            super(v);
            tvTime     = v.findViewById(R.id.tvTime);
            tvTitle    = v.findViewById(R.id.tvTitle);
            tvDuration = v.findViewById(R.id.tvDuration);
            tvSubject  = v.findViewById(R.id.tvSubject);
            colorDot   = v.findViewById(R.id.colorDot);
        }
    }

    private static final DiffUtil.ItemCallback<StudySession> DIFF = new DiffUtil.ItemCallback<StudySession>() {
        @Override public boolean areItemsTheSame(@NonNull StudySession a, @NonNull StudySession b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull StudySession a, @NonNull StudySession b) {
            return a.title.equals(b.title) && a.startHour == b.startHour && a.isCompleted == b.isCompleted;
        }
    };
}
