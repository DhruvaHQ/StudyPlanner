package com.studyplanner.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.card.MaterialCardView;
import com.studyplanner.R;
import com.studyplanner.data.entity.Task;
import com.studyplanner.databinding.FragmentHomeBinding;
import com.studyplanner.util.DateUtils;

import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel vm;
    private TodaySessionAdapter sessionAdapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup vg, @Nullable Bundle b) {
        binding = FragmentHomeBinding.inflate(inf, vg, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle b) {
        super.onViewCreated(v, b);
        vm = new ViewModelProvider(this).get(HomeViewModel.class);

        // ── Greeting ──────────────────────────────────────────────────────
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = hour < 12 ? "Good morning"
                        : hour < 18 ? "Good afternoon"
                        : "Good evening";
        binding.tvGreeting.setText(greeting + " 👋");
        binding.tvDate.setText(DateUtils.formatDateLong(System.currentTimeMillis()));

        // ── Today sessions list ───────────────────────────────────────────
        sessionAdapter = new TodaySessionAdapter();
        binding.rvTodaySessions.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTodaySessions.setAdapter(sessionAdapter);

        vm.todaySessions.observe(getViewLifecycleOwner(), sessions -> {
            sessionAdapter.submitList(sessions);
            boolean empty = sessions == null || sessions.isEmpty();
            binding.tvEmptyToday.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvTodaySessions.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        vm.subjectMap.observe(getViewLifecycleOwner(), map -> sessionAdapter.updateSubjectMap(map));

        // ── Sessions left today counter ───────────────────────────────────
        vm.sessionsLeftToday.observe(getViewLifecycleOwner(), left -> {
            if (left == null || left == 0) {
                binding.tvSessionsLeft.setText("");
            } else {
                binding.tvSessionsLeft.setText(left + " left");
            }
        });

        // ── Weekly progress bars ──────────────────────────────────────────
        vm.weeklyMinutes.observe(getViewLifecycleOwner(), this::updateWeeklyBars);

        // ── Feature 1: Daily Study Goal ───────────────────────────────────
        // Observe today's minutes
        vm.todayMinutes.observe(getViewLifecycleOwner(), mins -> updateGoalCard(
                mins != null ? mins : 0,
                vm.dailyGoalMins.getValue() != null ? vm.dailyGoalMins.getValue() : 120));

        // Observe goal changes (e.g. after user edits)
        vm.dailyGoalMins.observe(getViewLifecycleOwner(), goalMins -> updateGoalCard(
                vm.todayMinutes.getValue() != null ? vm.todayMinutes.getValue() : 0,
                goalMins != null ? goalMins : 120));

        // Tap pencil to edit goal
        binding.btnEditGoal.setOnClickListener(x -> showGoalDialog());

        // ── Feature 2: Exam Countdown ─────────────────────────────────────
        vm.examCountdowns.observe(getViewLifecycleOwner(), countdowns -> {
            binding.sectionExamCountdown.setVisibility(
                    countdowns != null && !countdowns.isEmpty() ? View.VISIBLE : View.GONE);

            binding.containerExamCountdowns.removeAllViews();
            if (countdowns != null) {
                for (String text : countdowns) {
                    MaterialCardView card = buildExamCard(text);
                    binding.containerExamCountdowns.addView(card);
                }
            }
        });

        // ── Feature 3: Overdue Tasks Alert ───────────────────────────────
        vm.overdueTasks.observe(getViewLifecycleOwner(), overdue -> {
            boolean hasOverdue = overdue != null && !overdue.isEmpty();
            binding.cardOverdue.setVisibility(hasOverdue ? View.VISIBLE : View.GONE);
            if (hasOverdue) {
                int count = overdue.size();
                binding.tvOverdueTitle.setText(count + " overdue task" + (count > 1 ? "s!" : "!"));
                // List first overdue task name
                String firstName = overdue.get(0).title;
                String sub = count > 1
                        ? "\"" + firstName + "\" and " + (count - 1) + " more"
                        : "\"" + firstName + "\" — tap to complete";
                binding.tvOverdueSubtitle.setText(sub);
            }
        });

        // Tap overdue card → navigate to Tasks
        binding.cardOverdue.setOnClickListener(x ->
                Navigation.findNavController(requireView())
                        .navigate(R.id.tasksFragment));

        // ── Feature 4: Smart Insight ──────────────────────────────────────
        vm.insightText.observe(getViewLifecycleOwner(), text ->
                binding.tvInsight.setText(text != null && !text.isEmpty()
                        ? text
                        : "📚 Start studying to see your weekly comparison!"));

        // ── Streak + Tasks Done ───────────────────────────────────────────
        vm.studyStreak.observe(getViewLifecycleOwner(), streak ->
                binding.tvStreakCount.setText(String.valueOf(streak != null ? streak : 0)));

        vm.completedTasksCount.observe(getViewLifecycleOwner(), done ->
                binding.tvTasksDoneCount.setText(String.valueOf(done != null ? done : 0)));

        // ── Quote of the Day ──────────────────────────────────────────────
        String[][] quotes = {
            {"The secret of getting ahead is getting started.", "Mark Twain"},
            {"It always seems impossible until it's done.", "Nelson Mandela"},
            {"Don't watch the clock; do what it does. Keep going.", "Sam Levenson"},
            {"Success is the sum of small efforts, repeated day in and day out.", "Robert Collier"},
            {"You don't have to be great to start, but you have to start to be great.", "Zig Ziglar"},
            {"Education is the most powerful weapon you can use to change the world.", "Nelson Mandela"},
            {"The expert in anything was once a beginner.", "Helen Hayes"},
            {"Believe you can and you're halfway there.", "Theodore Roosevelt"},
            {"Hard work beats talent when talent doesn't work hard.", "Tim Notke"},
            {"The beautiful thing about learning is nobody can take it away from you.", "B.B. King"},
        };
        int dayIdx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.length;
        binding.tvQuote.setText("\u201C" + quotes[dayIdx][0] + "\u201D");
        binding.tvQuoteAuthor.setText("— " + quotes[dayIdx][1]);
    }

    // ─── Helper: update the goal progress card ────────────────────────────
    private void updateGoalCard(int studiedMins, int goalMins) {
        if (binding == null) return;

        int h = studiedMins / 60, m = studiedMins % 60;
        binding.tvGoalProgress.setText(h + "h " + m + "m studied today");
        binding.tvGoalTarget.setText("Goal: " + (goalMins / 60) + "h");

        int pct = goalMins > 0 ? Math.min(100, (studiedMins * 100) / goalMins) : 0;
        binding.progressGoal.setProgress(pct, true);

        int remaining = goalMins - studiedMins;
        if (studiedMins == 0) {
            binding.tvGoalStatus.setText("No sessions logged yet — start studying!");
        } else if (remaining <= 0) {
            binding.tvGoalStatus.setText("🎉 Daily goal reached! Amazing work!");
        } else {
            int rh = remaining / 60, rm = remaining % 60;
            String left = rh > 0 ? rh + "h " + rm + "m left" : rm + " min left";
            binding.tvGoalStatus.setText(pct + "% done — " + left + " to reach your goal");
        }
    }

    // ─── Helper: show goal-editing dialog ────────────────────────────────
    private void showGoalDialog() {
        String[] options = {"1 hour", "2 hours", "3 hours", "4 hours", "5 hours", "6 hours"};
        int current = vm.dailyGoalMins.getValue() != null ? vm.dailyGoalMins.getValue() / 60 : 2;
        int selected = Math.max(0, Math.min(current - 1, options.length - 1));

        new AlertDialog.Builder(requireContext())
                .setTitle("🎯 Set Daily Study Goal")
                .setSingleChoiceItems(options, selected, null)
                .setPositiveButton("Set Goal", (dialog, which) -> {
                    android.app.AlertDialog d = (android.app.AlertDialog) dialog;
                    int checkedPos = d.getListView().getCheckedItemPosition();
                    int hours = checkedPos + 1;
                    vm.setDailyGoalHours(hours);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── Helper: build one exam countdown card ────────────────────────────
    private MaterialCardView buildExamCard(String text) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = (int) (8 * getResources().getDisplayMetrics().density);
        card.setLayoutParams(cardLp);
        card.setRadius(12 * getResources().getDisplayMetrics().density);

        // Color based on urgency keyword
        int bgColor;
        if (text.contains("TODAY") || text.contains("tomorrow") || text.contains("2 days") || text.contains("3 days")) {
            bgColor = 0xFFFFEBEE; // red tint
            card.setStrokeColor(0xFFEF9A9A);
            card.setStrokeWidth((int)(1.5f * getResources().getDisplayMetrics().density));
        } else if (text.contains("4 days") || text.contains("5 days") || text.contains("6 days") || text.contains("7 days")) {
            bgColor = 0xFFFFF8E1; // amber tint
        } else {
            bgColor = 0xFFF1F8E9; // green tint
        }
        card.setCardBackgroundColor(bgColor);

        TextView tv = new TextView(requireContext());
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tv.setLayoutParams(tvLp);
        tv.setText(text);
        tv.setTextSize(14f);
        tv.setPadding(
                (int)(14 * getResources().getDisplayMetrics().density),
                (int)(12 * getResources().getDisplayMetrics().density),
                (int)(14 * getResources().getDisplayMetrics().density),
                (int)(12 * getResources().getDisplayMetrics().density)
        );
        card.addView(tv);
        return card;
    }

    // ─── Weekly bars ─────────────────────────────────────────────────────
    private void updateWeeklyBars(int[] mins) {
        if (mins == null || binding == null) return;
        int max = 1;
        for (int m : mins) if (m > max) max = m;

        int[] barIds   = { R.id.bar0, R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4, R.id.bar5, R.id.bar6 };
        int[] labelIds = { R.id.label0, R.id.label1, R.id.label2, R.id.label3, R.id.label4, R.id.label5, R.id.label6 };
        int MAX_DP = 80;
        float density = getResources().getDisplayMetrics().density;

        for (int i = 0; i < 7; i++) {
            View bar   = binding.getRoot().findViewById(barIds[i]);
            TextView lbl = binding.getRoot().findViewById(labelIds[i]);
            if (bar == null) continue;
            int px = (int) (MAX_DP * ((float) mins[i] / max) * density);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) bar.getLayoutParams();
            lp.height = Math.max(px, (int)(4 * density));
            bar.setLayoutParams(lp);
            if (lbl != null) lbl.setText(mins[i] > 0 ? (mins[i] / 60) + "h" : "");
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
