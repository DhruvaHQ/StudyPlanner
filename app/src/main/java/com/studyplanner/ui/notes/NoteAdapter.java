package com.studyplanner.ui.notes;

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
import com.studyplanner.data.entity.Note;
import com.studyplanner.util.DateUtils;

public class NoteAdapter extends ListAdapter<Note, NoteAdapter.VH> {

    public interface OnNoteClick   { void onClick(Note note); }
    public interface OnNoteDelete  { void onDelete(Note note); }
    public interface OnNotePin     { void onPin(Note note); }

    private final OnNoteClick  clickListener;
    private final OnNoteDelete deleteListener;
    private final OnNotePin    pinListener;

    private static final String[] CARD_COLORS = {
        "#FFF9C4", "#C8E6C9", "#BBDEFB", "#F8BBD0",
        "#E1BEE7", "#B2EBF2", "#FFE0B2", "#D7CCC8"
    };

    public NoteAdapter(OnNoteClick click, OnNoteDelete delete, OnNotePin pin) {
        super(DIFF);
        this.clickListener  = click;
        this.deleteListener = delete;
        this.pinListener    = pin;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Note note = getItem(pos);
        h.tvTitle.setText(note.isPinned ? "📌 " + note.title : note.title);
        h.tvContent.setText(note.content);
        h.tvDate.setText(DateUtils.formatShort(note.updatedAt));

        // Assign a consistent color per note based on id
        String color = CARD_COLORS[note.id % CARD_COLORS.length];
        try { h.itemView.setBackgroundColor(Color.parseColor(color)); }
        catch (Exception ignored) {}

        h.itemView.setOnClickListener(v -> clickListener.onClick(note));
        h.btnDelete.setOnClickListener(v -> deleteListener.onDelete(note));
        h.btnPin.setOnClickListener(v -> pinListener.onPin(note));
        h.btnPin.setImageResource(note.isPinned ? R.drawable.ic_pin_filled : R.drawable.ic_pin);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView    tvTitle, tvContent, tvDate;
        ImageButton btnDelete, btnPin;
        VH(View v) {
            super(v);
            tvTitle   = v.findViewById(R.id.tvNoteTitle);
            tvContent = v.findViewById(R.id.tvNoteContent);
            tvDate    = v.findViewById(R.id.tvNoteDate);
            btnDelete = v.findViewById(R.id.btnNoteDelete);
            btnPin    = v.findViewById(R.id.btnNotePin);
        }
    }

    private static final DiffUtil.ItemCallback<Note> DIFF = new DiffUtil.ItemCallback<Note>() {
        @Override public boolean areItemsTheSame(@NonNull Note a, @NonNull Note b) {
            return a.id == b.id;
        }
        @Override public boolean areContentsTheSame(@NonNull Note a, @NonNull Note b) {
            return a.title.equals(b.title) && a.content.equals(b.content)
                    && a.isPinned == b.isPinned;
        }
    };
}
