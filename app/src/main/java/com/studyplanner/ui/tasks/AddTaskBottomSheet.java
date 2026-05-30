package com.studyplanner.ui.tasks;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.Task;
import com.studyplanner.databinding.BottomSheetAddTaskBinding;
import com.studyplanner.util.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTaskBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetAddTaskBinding binding;
    private TasksViewModel vm;
    private List<Subject> subjectList = new ArrayList<>();
    private Long dueDateMillis = null;

    public static AddTaskBottomSheet newInstance() { return new AddTaskBottomSheet(); }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = BottomSheetAddTaskBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(requireParentFragment()).get(TasksViewModel.class);

        vm.subjects.observe(getViewLifecycleOwner(), subjects -> {
            subjectList = subjects != null ? subjects : new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (Subject s : subjectList) names.add(s.emoji + "  " + s.name);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerSubject.setAdapter(adapter);
        });

        // Due date picker
        binding.btnDueDate.setOnClickListener(x -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (dp, y, m, d) -> {
                c.set(y, m, d, 0, 0, 0); c.set(Calendar.MILLISECOND, 0);
                dueDateMillis = c.getTimeInMillis();
                binding.tvDueDate.setText(DateUtils.formatDateShort(dueDateMillis));
                binding.tvDueDate.setVisibility(View.VISIBLE);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        binding.btnSave.setOnClickListener(x -> save());
        binding.btnCancel.setOnClickListener(x -> dismiss());
    }

    private void save() {
        String title = binding.etTitle.getText() != null
                ? binding.etTitle.getText().toString().trim() : "";
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a task title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (subjectList.isEmpty()) {
            Toast.makeText(getContext(), "Please add a subject first", Toast.LENGTH_SHORT).show();
            return;
        }
        int subjectPos = binding.spinnerSubject.getSelectedItemPosition();
        int subjectId  = subjectList.get(subjectPos < 0 ? 0 : subjectPos).id;

        int priority = Task.PRIORITY_MEDIUM;
        int selId = binding.chipGroupPriority.getCheckedChipId();
        if (selId == binding.chipLow.getId()) priority = Task.PRIORITY_LOW;
        else if (selId == binding.chipHigh.getId()) priority = Task.PRIORITY_HIGH;

        Task t = new Task(title, subjectId, priority);
        t.dueDateMillis = dueDateMillis;
        vm.insert(t);
        dismiss();
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
