package com.studyplanner.ui.schedule;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import com.studyplanner.R;
import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.databinding.BottomSheetAddSessionBinding;
import com.studyplanner.util.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddEditSessionBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ID = "id";

    private BottomSheetAddSessionBinding binding;
    private ScheduleViewModel vm;

    private List<Subject> subjectList = new ArrayList<>();
    private long selectedDate;
    private int  startHour, startMinute;
    private int  editId = -1;

    public static AddEditSessionBottomSheet newInstance(@Nullable StudySession s) {
        AddEditSessionBottomSheet f = new AddEditSessionBottomSheet();
        if (s != null) {
            Bundle args = new Bundle();
            args.putInt(ARG_ID, s.id);
            f.setArguments(args);
        }
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = BottomSheetAddSessionBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(requireParentFragment()).get(ScheduleViewModel.class);

        // Defaults: use selected date from VM, current time
        selectedDate = vm.selectedDate.getValue() != null
                ? vm.selectedDate.getValue() : DateUtils.todayMidnight();
        Calendar now = Calendar.getInstance();
        startHour   = now.get(Calendar.HOUR_OF_DAY);
        startMinute = now.get(Calendar.MINUTE);

        binding.tvDate.setText(DateUtils.formatDateShort(selectedDate));
        binding.tvTime.setText(DateUtils.formatTime(startHour, startMinute));

        // Subject spinner
        vm.subjects.observe(getViewLifecycleOwner(), subjects -> {
            subjectList = subjects != null ? subjects : new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (Subject s : subjectList) names.add(s.emoji + "  " + s.name);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerSubject.setAdapter(adapter);
        });

        // Date picker
        binding.btnDate.setOnClickListener(x -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selectedDate);
            new DatePickerDialog(requireContext(), (dp, y, m, d) -> {
                c.set(y, m, d, 0, 0, 0); c.set(Calendar.MILLISECOND, 0);
                selectedDate = c.getTimeInMillis();
                binding.tvDate.setText(DateUtils.formatDateShort(selectedDate));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Time picker
        binding.btnTime.setOnClickListener(x ->
                new TimePickerDialog(requireContext(), (tp, h, min) -> {
                    startHour = h; startMinute = min;
                    binding.tvTime.setText(DateUtils.formatTime(h, min));
                }, startHour, startMinute, true).show());

        binding.btnSave.setOnClickListener(x -> save());
        binding.btnCancel.setOnClickListener(x -> dismiss());
    }

    private void save() {
        String title = binding.etTitle.getText() != null
                ? binding.etTitle.getText().toString().trim() : "";
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (subjectList.isEmpty()) {
            Toast.makeText(getContext(), "Please add a subject first", Toast.LENGTH_SHORT).show();
            return;
        }
        int subjectPos  = binding.spinnerSubject.getSelectedItemPosition();
        int subjectId   = subjectList.get(subjectPos < 0 ? 0 : subjectPos).id;
        int duration    = (int) binding.sliderDuration.getValue();

        StudySession s = new StudySession(title, subjectId, selectedDate, startHour, startMinute, duration);
        s.reminderEnabled = binding.switchReminder.isChecked();

        if (editId != -1) { s.id = editId; vm.update(s); }
        else               vm.insert(s);
        dismiss();
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
