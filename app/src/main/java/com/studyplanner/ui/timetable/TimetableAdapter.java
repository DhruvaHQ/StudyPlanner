package com.studyplanner.ui.timetable;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studyplanner.R;
import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.util.DateUtils;
import com.studyplanner.util.PlannerEngine;

public class TimetableAdapter extends ListAdapter<TimetableEntry, TimetableAdapter.VH> {

    public interface Listener {
        void onDelete(TimetableEntry entry);
    }

    private final Listener listener;

    public TimetableAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timetable_entry, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        TimetableEntry e = getItem(pos);
        h.tvEmoji.setText(e.emoji);
        h.tvName.setText(e.subjectName);
        h.tvExam.setText("Exam: " + DateUtils.formatDateLong(e.examDateMillis));

        int daysLeft = PlannerEngine.daysBetween(DateUtils.todayMidnight(), e.examDateMillis);
        h.tvDaysLeft.setText(daysLeft + " days left");
        h.tvDaysLeft.setTextColor(daysLeft <= 3
                ? Color.parseColor("#FF6B6B")
                : Color.parseColor("#4CAF50"));

        h.tvSessions.setText(e.generatedSessionCount + " sessions generated · "
                + e.dailyHours + "h/day");

        try {
            h.tvEmoji.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor(e.colorHex + "33"))); // 20% alpha
        } catch (Exception ignored) {}

        h.btnDelete.setOnClickListener(v -> listener.onDelete(e));
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView    tvEmoji, tvName, tvExam, tvDaysLeft, tvSessions;
        ImageButton btnDelete;
        VH(View v) {
            super(v);
            tvEmoji    = v.findViewById(R.id.tvEntryEmoji);
            tvName     = v.findViewById(R.id.tvEntryName);
            tvExam     = v.findViewById(R.id.tvEntryExam);
            tvDaysLeft = v.findViewById(R.id.tvEntryDaysLeft);
            tvSessions = v.findViewById(R.id.tvEntrySessions);
            btnDelete  = v.findViewById(R.id.btnEntryDelete);
        }
    }

    private static final DiffUtil.ItemCallback<TimetableEntry> DIFF =
            new DiffUtil.ItemCallback<TimetableEntry>() {
                @Override public boolean areItemsTheSame(@NonNull TimetableEntry a, @NonNull TimetableEntry b) {
                    return a.id == b.id;
                }
                @Override public boolean areContentsTheSame(@NonNull TimetableEntry a, @NonNull TimetableEntry b) {
                    return a.subjectName.equals(b.subjectName)
                            && a.examDateMillis == b.examDateMillis
                            && a.generatedSessionCount == b.generatedSessionCount;
                }
            };
}
