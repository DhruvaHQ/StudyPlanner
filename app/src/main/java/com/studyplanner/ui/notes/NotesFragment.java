package com.studyplanner.ui.notes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.studyplanner.R;
import com.studyplanner.data.entity.Note;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.databinding.FragmentNotesBinding;

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment {

    private FragmentNotesBinding binding;
    private NotesViewModel vm;
    private NoteAdapter adapter;
    private final List<Subject> subjectList = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentNotesBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(NotesViewModel.class);

        adapter = new NoteAdapter(
                note -> showEditDialog(note),
                note -> {
                    vm.deleteNote(note);
                    Snackbar.make(binding.getRoot(), "Note deleted", Snackbar.LENGTH_SHORT).show();
                },
                note -> vm.togglePin(note)
        );

        binding.rvNotes.setLayoutManager(
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        binding.rvNotes.setAdapter(adapter);

        vm.subjects.observe(getViewLifecycleOwner(), subjects -> {
            subjectList.clear();
            if (subjects != null) subjectList.addAll(subjects);
            buildChips();
        });

        vm.notes.observe(getViewLifecycleOwner(), notes -> {
            adapter.submitList(notes);
            boolean empty = notes == null || notes.isEmpty();
            binding.tvNotesEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.fabAddNote.setOnClickListener(x -> showAddDialog());
    }

    private void buildChips() {
        binding.chipGroupNotes.removeAllViews();

        Chip all = new Chip(requireContext());
        all.setText("All");
        all.setCheckable(true);
        all.setChecked(true);
        all.setOnClickListener(v -> vm.loadAll());
        binding.chipGroupNotes.addView(all);

        for (Subject s : subjectList) {
            Chip chip = new Chip(requireContext());
            chip.setText(s.emoji + " " + s.name);
            chip.setCheckable(true);
            int sid = s.id;
            chip.setOnClickListener(v -> vm.loadBySubject(sid));
            binding.chipGroupNotes.addView(chip);
        }
    }

    private void showAddDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_note, null, false);
        android.widget.EditText etTitle   = dialogView.findViewById(R.id.etNoteTitle);
        android.widget.EditText etContent = dialogView.findViewById(R.id.etNoteContent);

        new AlertDialog.Builder(requireContext())
                .setTitle("✍ New Note")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    String title   = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    if (!title.isEmpty())
                        vm.addNote(title, content.isEmpty() ? "" : content, -1);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog(Note note) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_note, null, false);
        android.widget.EditText etTitle   = dialogView.findViewById(R.id.etNoteTitle);
        android.widget.EditText etContent = dialogView.findViewById(R.id.etNoteContent);
        etTitle.setText(note.title);
        etContent.setText(note.content);

        new AlertDialog.Builder(requireContext())
                .setTitle("✏ Edit Note")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    note.title     = etTitle.getText().toString().trim();
                    note.content   = etContent.getText().toString().trim();
                    note.updatedAt = System.currentTimeMillis();
                    vm.updateNote(note);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
