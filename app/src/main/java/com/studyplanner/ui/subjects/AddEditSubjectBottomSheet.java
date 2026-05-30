package com.studyplanner.ui.subjects;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.studyplanner.R;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.databinding.BottomSheetAddSubjectBinding;

public class AddEditSubjectBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ID        = "id";
    private static final String ARG_NAME      = "name";
    private static final String ARG_COLOR     = "color";
    private static final String ARG_EMOJI     = "emoji";

    public static final String[] COLORS = {
        "#FF6B6B", "#FF8C42", "#FFD166", "#06D6A0",
        "#00B4D8", "#4361EE", "#A855F7", "#F472B6"
    };

    private BottomSheetAddSubjectBinding binding;
    private String selectedColor = COLORS[5]; // default blue
    private int editId = -1;

    public static AddEditSubjectBottomSheet newInstance(@Nullable Subject s) {
        AddEditSubjectBottomSheet f = new AddEditSubjectBottomSheet();
        Bundle args = new Bundle();
        if (s != null) {
            args.putInt(ARG_ID, s.id);
            args.putString(ARG_NAME, s.name);
            args.putString(ARG_COLOR, s.colorHex);
            args.putString(ARG_EMOJI, s.emoji);
        }
        f.setArguments(args);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = BottomSheetAddSubjectBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        SubjectsViewModel vm = new ViewModelProvider(requireParentFragment())
                .get(SubjectsViewModel.class);

        // Pre-fill if editing
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ID)) {
            editId = args.getInt(ARG_ID, -1);
            binding.etName.setText(args.getString(ARG_NAME));
            binding.etEmoji.setText(args.getString(ARG_EMOJI));
            selectedColor = args.getString(ARG_COLOR, COLORS[5]);
            binding.tvTitle.setText(R.string.edit_subject);
        }

        // Build color swatches programmatically
        int size = (int)(40 * getResources().getDisplayMetrics().density);
        int margin = (int)(8 * getResources().getDisplayMetrics().density);
        for (String hex : COLORS) {
            View circle = new View(getContext());
            android.widget.LinearLayout.LayoutParams lp =
                    new android.widget.LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, 0, margin, 0);
            circle.setLayoutParams(lp);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            try { gd.setColor(Color.parseColor(hex)); } catch (Exception e) { gd.setColor(0xFF6750A4); }
            circle.setBackground(gd);
            circle.setOnClickListener(x -> {
                selectedColor = hex;
                highlightSelected(hex);
            });
            binding.colorRow.addView(circle);
        }
        highlightSelected(selectedColor);

        binding.btnSave.setOnClickListener(x -> {
            String name  = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
            String emoji = binding.etEmoji.getText() != null ? binding.etEmoji.getText().toString().trim() : "📚";
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Please enter a subject name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (emoji.isEmpty()) emoji = "📚";

            Subject s = new Subject(name, selectedColor, emoji);
            if (editId != -1) { s.id = editId; vm.update(s); }
            else               { vm.insert(s); }
            dismiss();
        });

        binding.btnCancel.setOnClickListener(x -> dismiss());
    }

    private void highlightSelected(String hex) {
        if (binding == null) return;
        for (int i = 0; i < binding.colorRow.getChildCount(); i++) {
            View child = binding.colorRow.getChildAt(i);
            String childHex = COLORS[i];
            float alpha = childHex.equals(hex) ? 1f : 0.5f;
            child.setAlpha(alpha);
            child.setScaleX(childHex.equals(hex) ? 1.2f : 1f);
            child.setScaleY(childHex.equals(hex) ? 1.2f : 1f);
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
