package com.studyplanner.ui.schedule;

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

import com.studyplanner.R;
import com.studyplanner.databinding.FragmentScheduleBinding;
import com.studyplanner.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class ScheduleFragment extends Fragment {

    private FragmentScheduleBinding binding;
    private ScheduleViewModel vm;
    private SessionAdapter sessionAdapter;
    private DateChipAdapter dateChipAdapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentScheduleBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(ScheduleViewModel.class);

        // Build 14-day date list (7 past + today + 6 future)
        List<Long> dates = new ArrayList<>();
        for (int i = -7; i <= 7; i++) dates.add(DateUtils.midnightOffset(i));

        long today = DateUtils.todayMidnight();
        dateChipAdapter = new DateChipAdapter(dates, today, date -> vm.selectDate(date));
        binding.rvDates.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvDates.setAdapter(dateChipAdapter);
        // Scroll to today (index 7)
        binding.rvDates.scrollToPosition(7);

        // Sessions
        sessionAdapter = new SessionAdapter(new SessionAdapter.Listener() {
            @Override public void onEdit(com.studyplanner.data.entity.StudySession s) {
                AddEditSessionBottomSheet.newInstance(s).show(getChildFragmentManager(), "edit_session");
            }
            @Override public void onDelete(com.studyplanner.data.entity.StudySession s) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.delete)
                        .setMessage("Delete session \"" + s.title + "\"?")
                        .setPositiveButton(R.string.delete, (d, w) -> vm.delete(s))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
            @Override public void onToggleComplete(com.studyplanner.data.entity.StudySession s) {
                vm.setCompleted(s.id, !s.isCompleted);
            }
        });
        binding.rvSessions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSessions.setAdapter(sessionAdapter);

        vm.sessions.observe(getViewLifecycleOwner(), sessions -> {
            sessionAdapter.submitList(sessions);
            boolean empty = sessions == null || sessions.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        vm.subjectMap.observe(getViewLifecycleOwner(), map -> sessionAdapter.updateSubjectMap(map));

        // Show selected date label
        vm.selectedDate.observe(getViewLifecycleOwner(), date -> {
            binding.tvSelectedDate.setText(DateUtils.formatDateShort(date));
            dateChipAdapter.setSelected(date);
        });

        binding.fab.setOnClickListener(x ->
                AddEditSessionBottomSheet.newInstance(null).show(
                        getChildFragmentManager(), "add_session"));
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
