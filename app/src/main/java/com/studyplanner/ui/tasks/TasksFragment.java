package com.studyplanner.ui.tasks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.studyplanner.R;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.databinding.FragmentTasksBinding;

import java.util.List;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding binding;
    private TasksViewModel vm;
    private TaskAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentTasksBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(TasksViewModel.class);

        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override public void onToggle(com.studyplanner.data.entity.Task task, boolean checked) {
                vm.setCompleted(task.id, checked);
            }
            @Override public void onDelete(com.studyplanner.data.entity.Task task) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.delete)
                        .setMessage("Delete \"" + task.title + "\"?")
                        .setPositiveButton(R.string.delete, (d, w) -> vm.delete(task))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        binding.rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTasks.setAdapter(adapter);

        vm.tasks.observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);
            boolean empty = tasks == null || tasks.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        vm.subjectMap.observe(getViewLifecycleOwner(), map -> adapter.updateSubjectMap(map));

        // Build subject filter chips
        vm.subjects.observe(getViewLifecycleOwner(), this::buildFilterChips);

        binding.fab.setOnClickListener(x ->
                AddTaskBottomSheet.newInstance().show(getChildFragmentManager(), "add_task"));
    }

    private void buildFilterChips(List<Subject> subjects) {
        binding.chipGroup.removeAllViews();

        // "All" chip
        Chip all = new Chip(requireContext());
        all.setText(R.string.all_subjects);
        all.setCheckable(true);
        all.setChecked(true);
        all.setOnClickListener(x -> vm.showAll());
        binding.chipGroup.addView(all);

        if (subjects == null) return;
        for (Subject s : subjects) {
            Chip chip = new Chip(requireContext());
            chip.setText(s.emoji + " " + s.name);
            chip.setCheckable(true);
            chip.setOnClickListener(x -> {
                all.setChecked(false);
                vm.filterBySubject(s.id);
            });
            binding.chipGroup.addView(chip);
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
