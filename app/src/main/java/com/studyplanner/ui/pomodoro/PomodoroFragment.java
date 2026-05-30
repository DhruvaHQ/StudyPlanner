package com.studyplanner.ui.pomodoro;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.studyplanner.R;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.databinding.FragmentPomodoroBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PomodoroFragment extends Fragment {

    private static final int DEFAULT_WORK_MINS    = 25;
    private static final int DEFAULT_BREAK_MINS   = 5;
    private static final int DEFAULT_LONG_BREAK   = 15;
    private static final int SESSIONS_BEFORE_LONG = 4;

    private FragmentPomodoroBinding binding;
    private PomodoroViewModel vm;
    private CountDownTimer timer;

    private boolean isRunning   = false;
    private boolean isWorkPhase = true;
    private int     sessionCount = 0;
    private long    remainingMs  = 0;
    private int     workMins     = DEFAULT_WORK_MINS;
    private int     breakMins    = DEFAULT_BREAK_MINS;
    private int     totalSessionsToday = 0;
    private final List<Subject> subjectList = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentPomodoroBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(PomodoroViewModel.class);

        vm.subjects.observe(getViewLifecycleOwner(), subjects -> {
            subjectList.clear();
            if (subjects != null) subjectList.addAll(subjects);
            List<String> names = new ArrayList<>();
            names.add("No subject");
            for (Subject s : subjectList) names.add(s.emoji + " " + s.name);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, names);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerSubject.setAdapter(adapter);
        });

        vm.todayPomodoroCount.observe(getViewLifecycleOwner(), cnt -> {
            totalSessionsToday = cnt != null ? cnt : 0;
            binding.tvTodayCount.setText(totalSessionsToday + " 🍅 today");
        });

        binding.sliderWork.addOnChangeListener((slider, val, fromUser) -> {
            workMins = (int) val;
            binding.tvWorkDuration.setText(workMins + " min work");
            if (!isRunning && isWorkPhase) resetTimer();
        });

        binding.sliderBreak.addOnChangeListener((slider, val, fromUser) -> {
            breakMins = (int) val;
            binding.tvBreakDuration.setText(breakMins + " min break");
            if (!isRunning && !isWorkPhase) resetTimer();
        });

        binding.btnStartPause.setOnClickListener(view -> {
            if (isRunning) pauseTimer();
            else           startTimer();
        });

        binding.btnReset.setOnClickListener(view -> {
            cancelTimer();
            isWorkPhase  = true;
            sessionCount = 0;
            updatePhaseUI();
            resetTimer();
            updateSessionDots();
        });

        binding.btnSkip.setOnClickListener(view -> {
            cancelTimer();
            advancePhase();
        });

        workMins  = DEFAULT_WORK_MINS;
        breakMins = DEFAULT_BREAK_MINS;
        binding.sliderWork.setValue(workMins);
        binding.sliderBreak.setValue(breakMins);
        resetTimer();
        updatePhaseUI();
        updateSessionDots();
    }

    private void startTimer() {
        long millis = remainingMs > 0 ? remainingMs : (isWorkPhase ? workMins : breakMins) * 60_000L;
        timer = new CountDownTimer(millis, 1000) {
            @Override public void onTick(long left) {
                remainingMs = left;
                updateTimerDisplay(left);
                updateProgress(left, isWorkPhase ? workMins * 60_000L : breakMins * 60_000L);
            }
            @Override public void onFinish() {
                remainingMs = 0;
                isRunning   = false;
                onPhaseComplete();
            }
        }.start();
        isRunning = true;
        binding.btnStartPause.setText("Pause");
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        binding.btnStartPause.setText("Resume");
    }

    private void cancelTimer() {
        if (timer != null) timer.cancel();
        isRunning   = false;
        remainingMs = 0;
    }

    private void resetTimer() {
        remainingMs = 0;
        long totalMs = (isWorkPhase ? workMins : breakMins) * 60_000L;
        updateTimerDisplay(totalMs);
        updateProgress(totalMs, totalMs);
        binding.btnStartPause.setText("Start");
    }

    private void onPhaseComplete() {
        if (isWorkPhase) {
            sessionCount++;
            totalSessionsToday++;
            binding.tvTodayCount.setText(totalSessionsToday + " 🍅 today");
            vm.recordPomodoroSession(workMins, getSelectedSubjectId());
            Snackbar.make(requireView(), "Work session done! 🎉 Take a break.", Snackbar.LENGTH_LONG).show();
        } else {
            Snackbar.make(requireView(), "Break over — time to focus! 💪", Snackbar.LENGTH_LONG).show();
        }
        advancePhase();
    }

    private void advancePhase() {
        isWorkPhase = !isWorkPhase;
        if (!isWorkPhase && sessionCount % SESSIONS_BEFORE_LONG == 0 && sessionCount > 0) {
            breakMins = DEFAULT_LONG_BREAK;
            binding.sliderBreak.setValue(breakMins);
        } else if (!isWorkPhase) {
            breakMins = DEFAULT_BREAK_MINS;
        }
        updatePhaseUI();
        updateSessionDots();
        resetTimer();
    }

    private void updatePhaseUI() {
        if (isWorkPhase) {
            binding.tvPhase.setText("Focus Time 🍅");
            binding.tvPhaseSub.setText("Stay focused — no distractions!");
            binding.cardTimer.setCardBackgroundColor(0xFFE53935);
        } else {
            binding.tvPhase.setText("Break Time ☕");
            binding.tvPhaseSub.setText("Relax — you earned it.");
            binding.cardTimer.setCardBackgroundColor(0xFF2E7D32);
        }
    }

    private void updateTimerDisplay(long ms) {
        long minutes = ms / 60_000;
        long seconds = (ms % 60_000) / 1000;
        binding.tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    private void updateProgress(long remaining, long total) {
        int progress = (int) ((1f - (float) remaining / total) * 100);
        binding.progressRing.setProgress(progress);
    }

    private void updateSessionDots() {
        StringBuilder sb = new StringBuilder();
        int filled = sessionCount % SESSIONS_BEFORE_LONG;
        for (int i = 0; i < SESSIONS_BEFORE_LONG; i++) sb.append(i < filled ? "🔴 " : "⚪ ");
        binding.tvSessionDots.setText(sb.toString().trim());
    }

    private int getSelectedSubjectId() {
        int pos = binding.spinnerSubject.getSelectedItemPosition();
        if (pos <= 0 || pos - 1 >= subjectList.size()) return -1;
        return subjectList.get(pos - 1).id;
    }

    @Override public void onDestroyView() {
        cancelTimer();
        super.onDestroyView();
        binding = null;
    }
}
