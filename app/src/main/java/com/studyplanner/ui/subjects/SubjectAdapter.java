package com.studyplanner.ui.subjects;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studyplanner.R;
import com.studyplanner.data.entity.Subject;

public class SubjectAdapter extends ListAdapter<Subject, SubjectAdapter.VH> {

    public interface Listener {
        void onEdit(Subject s);
        void onDelete(Subject s);
    }

    private final Listener listener;

    public SubjectAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Subject s = getItem(pos);
        h.tvEmoji.setText(s.emoji);
        h.tvName.setText(s.name);

        // Color stripe
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        try { gd.setColor(Color.parseColor(s.colorHex)); }
        catch (Exception e) { gd.setColor(Color.parseColor("#6750A4")); }
        h.colorStripe.setBackground(gd);

        // Long-press context menu
        h.itemView.setOnLongClickListener(v -> {
            showMenu(v, s);
            return true;
        });
    }

    private void showMenu(View anchor, Subject s) {
        androidx.appcompat.widget.PopupMenu popup =
                new androidx.appcompat.widget.PopupMenu(anchor.getContext(), anchor);
        popup.getMenu().add(0, 0, 0, anchor.getContext().getString(R.string.edit_subject));
        popup.getMenu().add(0, 1, 1, anchor.getContext().getString(R.string.delete));
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 0) listener.onEdit(s);
            else listener.onDelete(s);
            return true;
        });
        popup.show();
    }

    /** Call from Fragment on background thread to update task progress. */
    public void setProgress(int subjectId, int total, int completed) {
        // Rebuild view if item visible (cheap since list ≤ 20 items)
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        View       colorStripe;
        TextView   tvEmoji, tvName;

        VH(View v) {
            super(v);
            colorStripe = v.findViewById(R.id.colorStripe);
            tvEmoji     = v.findViewById(R.id.tvEmoji);
            tvName      = v.findViewById(R.id.tvName);
        }
    }

    private static final DiffUtil.ItemCallback<Subject> DIFF = new DiffUtil.ItemCallback<Subject>() {
        @Override public boolean areItemsTheSame(@NonNull Subject a, @NonNull Subject b)    { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Subject a, @NonNull Subject b) { return a.name.equals(b.name) && a.colorHex.equals(b.colorHex) && a.emoji.equals(b.emoji); }
    };
}
