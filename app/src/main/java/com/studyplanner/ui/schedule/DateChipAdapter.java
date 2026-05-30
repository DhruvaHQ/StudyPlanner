package com.studyplanner.ui.schedule;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studyplanner.R;
import com.studyplanner.util.DateUtils;

import java.util.List;

public class DateChipAdapter extends RecyclerView.Adapter<DateChipAdapter.VH> {

    public interface Listener { void onDateSelected(long midnightMillis); }

    private final List<Long> dates;   // sorted list of midnight millis
    private long selectedDate;
    private final Listener listener;

    public DateChipAdapter(List<Long> dates, long initialDate, Listener listener) {
        this.dates        = dates;
        this.selectedDate = initialDate;
        this.listener     = listener;
    }

    public void setSelected(long midnightMillis) {
        this.selectedDate = midnightMillis;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_date_chip, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        long d = dates.get(pos);
        boolean sel = d == selectedDate;

        h.tvDay.setText(DateUtils.dayLetter(d));
        h.tvNum.setText(DateUtils.dayNumber(d));

        // Highlight selected
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(50f);
        if (sel) {
            gd.setColor(0xFF6750A4);
            h.tvDay.setTextColor(Color.WHITE);
            h.tvNum.setTextColor(Color.WHITE);
        } else {
            gd.setColor(Color.TRANSPARENT);
            h.tvDay.setTextColor(0xFF49454F);
            h.tvNum.setTextColor(0xFF1C1B1F);
        }
        h.container.setBackground(gd);

        h.itemView.setOnClickListener(v -> {
            selectedDate = d;
            notifyDataSetChanged();
            listener.onDateSelected(d);
        });
    }

    @Override public int getItemCount() { return dates.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDay, tvNum;
        View container;
        VH(View v) {
            super(v);
            tvDay     = v.findViewById(R.id.tvDayLetter);
            tvNum     = v.findViewById(R.id.tvDayNumber);
            container = v.findViewById(R.id.dateChipContainer);
        }
    }
}
