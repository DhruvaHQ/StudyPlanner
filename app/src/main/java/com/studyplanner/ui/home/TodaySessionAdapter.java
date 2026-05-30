package com.studyplanner.ui.home;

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

public class TodaySessionAdapter extends ListAdapter<StudySession, TodaySessionAdapter.VH> {

    private Map<Integer, Subject> subjectMap = new HashMap<>();

    public TodaySessionAdapter() { super(DIFF); }

    public void updateSubjectMap(Map<Integer, Subject> map) {
        this.subjectMap = map != null ? map : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_today_session, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StudySession s = getItem(pos);
        Subject sub = subjectMap.get(s.subjectId);

        h.tvTime.setText(DateUtils.formatTime(s.startHour, s.startMinute));
        h.tvTitle.setText(s.title);
        h.tvDuration.setText(DateUtils.formatDuration(s.durationMinutes));
        h.tvSubject.setText(sub != null ? sub.name : "");

        String hex = sub != null ? sub.colorHex : "#6750A4";
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(16f);
        try { gd.setColor(Color.parseColor(hex)); } catch (Exception e) { gd.setColor(0xFF6750A4); }
        h.colorBar.setBackground(gd);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTime, tvTitle, tvDuration, tvSubject;
        View colorBar;
        VH(View v) {
            super(v);
            tvTime     = v.findViewById(R.id.tvTime);
            tvTitle    = v.findViewById(R.id.tvTitle);
            tvDuration = v.findViewById(R.id.tvDuration);
            tvSubject  = v.findViewById(R.id.tvSubject);
            colorBar   = v.findViewById(R.id.colorBar);
        }
    }

    private static final DiffUtil.ItemCallback<StudySession> DIFF = new DiffUtil.ItemCallback<StudySession>() {
        @Override public boolean areItemsTheSame(@NonNull StudySession a, @NonNull StudySession b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull StudySession a, @NonNull StudySession b) { return a.title.equals(b.title) && a.isCompleted == b.isCompleted; }
    };
}
