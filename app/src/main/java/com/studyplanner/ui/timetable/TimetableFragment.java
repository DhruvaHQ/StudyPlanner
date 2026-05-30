package com.studyplanner.ui.timetable;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.studyplanner.R;
import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.databinding.FragmentTimetableBinding;
import com.studyplanner.util.DateUtils;

import java.util.Calendar;

public class TimetableFragment extends Fragment {

    private FragmentTimetableBinding binding;
    private TimetableViewModel vm;
    private TimetableAdapter adapter;

    // Form state
    private long    selectedExamDateMs = 0;
    private int     selectedHours      = 2;
    private String  selectedEmoji      = "📐";

    // Subject color palette — assigned round-robin per exam added
    private static final String[] COLORS = {
        "#F44336", "#E91E63", "#9C27B0", "#3F51B5",
        "#2196F3", "#00BCD4", "#4CAF50", "#FF9800"
    };
    private int colorIndex = 0;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentTimetableBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(TimetableViewModel.class);

        // ── Exam list ──────────────────────────────────────────────────
        adapter = new TimetableAdapter(entry -> {
            vm.deleteEntry(entry);
            Snackbar.make(binding.getRoot(), entry.emoji + " " + entry.subjectName + " removed", Snackbar.LENGTH_SHORT).show();
        });
        binding.rvTimetable.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTimetable.setAdapter(adapter);

        vm.entries.observe(getViewLifecycleOwner(), entries -> {
            adapter.submitList(entries);
            boolean empty = entries == null || entries.isEmpty();
            binding.tvTimetableEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvTimetable.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.btnClearAll.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        // ── Emoji chip selection ───────────────────────────────────────
        binding.chipGroupEmoji.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) selectedEmoji = chip.getText().toString();
            }
        });

        // ── Hours stepper ──────────────────────────────────────────────
        binding.tvHours.setText(String.valueOf(selectedHours));
        binding.btnIncHours.setOnClickListener(x -> {
            if (selectedHours < 8) {
                selectedHours++;
                binding.tvHours.setText(String.valueOf(selectedHours));
            }
        });
        binding.btnDecHours.setOnClickListener(x -> {
            if (selectedHours > 1) {
                selectedHours--;
                binding.tvHours.setText(String.valueOf(selectedHours));
            }
        });

        // ── Date picker ────────────────────────────────────────────────
        binding.btnPickDate.setOnClickListener(x -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
                Calendar chosen = Calendar.getInstance();
                chosen.set(year, month, day, 0, 0, 0);
                chosen.set(Calendar.MILLISECOND, 0);
                selectedExamDateMs = chosen.getTimeInMillis();
                binding.btnPickDate.setText("📅  " + DateUtils.formatDateLong(selectedExamDateMs));
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH) + 1)
            .show();
        });

        // ── Add Exam button ────────────────────────────────────────────
        binding.btnAddExam.setOnClickListener(x -> submitExam());

        // ── Clear All ──────────────────────────────────────────────────
        binding.btnClearAll.setOnClickListener(x -> {
            vm.clearAll();
            Snackbar.make(binding.getRoot(), "All exams cleared", Snackbar.LENGTH_SHORT).show();
        });

        // ── Loading state ──────────────────────────────────────────────
        vm.isLoading.observe(getViewLifecycleOwner(), loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnAddExam.setEnabled(!loading);
            binding.btnAddExam.setText(loading ? "Generating plan…" : "✅  Add Exam & Generate Study Plan");
        });
    }

    private void submitExam() {
        String subject = binding.etSubjectName.getText() != null
                ? binding.etSubjectName.getText().toString().trim() : "";

        if (subject.isEmpty()) {
            binding.etSubjectName.setError("Enter a subject name");
            return;
        }
        if (selectedExamDateMs == 0 || selectedExamDateMs <= System.currentTimeMillis()) {
            Snackbar.make(binding.getRoot(), "Please pick a future exam date", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String color = COLORS[colorIndex % COLORS.length];
        colorIndex++;

        TimetableEntry entry = new TimetableEntry(
                subject, color, selectedEmoji, selectedExamDateMs, selectedHours);

        vm.addExamAndGenerate(entry, sessionCount -> {
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Snackbar.make(binding.getRoot(),
                        selectedEmoji + " " + subject + " added! " + sessionCount + " study sessions created ✅",
                        Snackbar.LENGTH_LONG).show();
                // Reset form
                binding.etSubjectName.setText("");
                binding.btnPickDate.setText("📅  Pick exam date");
                selectedExamDateMs = 0;
                selectedHours = 2;
                binding.tvHours.setText("2");
            });
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
