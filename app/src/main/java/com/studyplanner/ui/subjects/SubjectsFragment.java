package com.studyplanner.ui.subjects;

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
import com.studyplanner.databinding.FragmentSubjectsBinding;

public class SubjectsFragment extends Fragment {

    private FragmentSubjectsBinding binding;
    private SubjectsViewModel vm;
    private SubjectAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentSubjectsBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(SubjectsViewModel.class);

        adapter = new SubjectAdapter(new SubjectAdapter.Listener() {
            @Override public void onEdit(com.studyplanner.data.entity.Subject s) {
                AddEditSubjectBottomSheet.newInstance(s).show(
                        getChildFragmentManager(), "edit_subject");
            }
            @Override public void onDelete(com.studyplanner.data.entity.Subject s) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.delete)
                        .setMessage("Delete \"" + s.name + "\"?")
                        .setPositiveButton(R.string.delete, (d, w) -> vm.delete(s))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        binding.rvSubjects.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSubjects.setAdapter(adapter);

        vm.subjects.observe(getViewLifecycleOwner(), subjects -> {
            adapter.submitList(subjects);
            boolean empty = subjects == null || subjects.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.fab.setOnClickListener(x ->
                AddEditSubjectBottomSheet.newInstance(null).show(
                        getChildFragmentManager(), "add_subject"));
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
