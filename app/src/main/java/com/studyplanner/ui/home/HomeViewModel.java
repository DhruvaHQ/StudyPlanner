package com.studyplanner.ui.home;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.Task;
import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.repository.SessionRepository;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.TaskRepository;
import com.studyplanner.repository.TimetableRepository;
import com.studyplanner.util.DateUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HomeViewModel extends AndroidViewModel {

    private static final String PREFS         = "home_prefs";
    private static final String KEY_GOAL_MINS = "daily_goal_mins";  // daily goal in minutes

    private final SessionRepository   sessionRepo;
    private final SubjectRepository   subjectRepo;
    private final TaskRepository      taskRepo;
    private final TimetableRepository timetableRepo;
    private final SharedPreferences   prefs;

    private final long today = DateUtils.todayMidnight();

    // ─── Existing LiveData ────────────────────────────────────────────────
    public final LiveData<List<StudySession>> todaySessions;
    public final LiveData<List<Subject>>      subjects;
    public final LiveData<List<Task>>         upcomingTasks;
    public final LiveData<List<TimetableEntry>> timetableEntries;

    public final MutableLiveData<int[]>                weeklyMinutes    = new MutableLiveData<>(new int[7]);
    public final MutableLiveData<Map<Integer, Subject>> subjectMap       = new MutableLiveData<>(new HashMap<>());
    public final MutableLiveData<Integer>               studyStreak      = new MutableLiveData<>(0);
    public final MutableLiveData<Integer>               completedTasksCount = new MutableLiveData<>(0);

    // ─── New Feature LiveData ─────────────────────────────────────────────

    /** Minutes studied today (computed from todaySessions) */
    public final MutableLiveData<Integer> todayMinutes = new MutableLiveData<>(0);

    /** User's daily goal in minutes (default 120 = 2h) */
    public final MutableLiveData<Integer> dailyGoalMins = new MutableLiveData<>(120);

    /** "Smart Insight" text shown on home, e.g. "40% more than last week" */
    public final MutableLiveData<String> insightText = new MutableLiveData<>("");

    /** Upcoming exam countdown items: list of string like "Math exam in 3 days 🔥" */
    public final MutableLiveData<List<String>> examCountdowns = new MutableLiveData<>(new ArrayList<>());

    /** Overdue tasks (past due date, not completed) */
    public final MutableLiveData<List<Task>> overdueTasks = new MutableLiveData<>(new ArrayList<>());

    /** Count of sessions left today (not completed) */
    public final MutableLiveData<Integer> sessionsLeftToday = new MutableLiveData<>(0);

    public HomeViewModel(@NonNull Application application) {
        super(application);
        sessionRepo   = new SessionRepository(application);
        subjectRepo   = new SubjectRepository(application);
        taskRepo      = new TaskRepository(application);
        timetableRepo = new TimetableRepository(application);
        prefs         = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        todaySessions    = sessionRepo.getByDate(today);
        subjects         = subjectRepo.getAll();
        upcomingTasks    = taskRepo.getAll();
        timetableEntries = timetableRepo.getAll();

        // Sync subject map
        subjects.observeForever(list -> {
            Map<Integer, Subject> map = new HashMap<>();
            if (list != null) for (Subject s : list) map.put(s.id, s);
            subjectMap.setValue(map);
        });

        // Compute today's minutes + sessions left whenever sessions change
        todaySessions.observeForever(sessions -> {
            int mins = 0, left = 0;
            if (sessions != null) {
                for (StudySession s : sessions) {
                    mins += s.durationMinutes;
                    if (!s.isCompleted) left++;
                }
            }
            todayMinutes.setValue(mins);
            sessionsLeftToday.setValue(left);
        });

        // Overdue tasks
        upcomingTasks.observeForever(tasks -> {
            List<Task> overdue = new ArrayList<>();
            long now = System.currentTimeMillis();
            if (tasks != null) {
                for (Task t : tasks) {
                    if (!t.isCompleted && t.dueDateMillis != null && t.dueDateMillis < now) {
                        overdue.add(t);
                    }
                }
            }
            overdueTasks.setValue(overdue);

            int done = 0;
            if (tasks != null) for (Task t : tasks) if (t.isCompleted) done++;
            completedTasksCount.setValue(done);
        });

        // Exam countdowns from timetable
        timetableEntries.observeForever(entries -> {
            List<String> countdowns = new ArrayList<>();
            if (entries != null) {
                long now = System.currentTimeMillis();
                for (TimetableEntry e : entries) {
                    long diffMs = e.examDateMillis - now;
                    if (diffMs > 0) {
                        int days = (int) (diffMs / 86_400_000L);
                        String urgency;
                        if (days == 0)       urgency = "TODAY! 🚨";
                        else if (days == 1)  urgency = "tomorrow ⚠";
                        else if (days <= 3)  urgency = "in " + days + " days 🔥";
                        else if (days <= 7)  urgency = "in " + days + " days 📅";
                        else                 urgency = "in " + days + " days";
                        countdowns.add(e.emoji + " " + e.subjectName + " exam — " + urgency);
                    }
                }
            }
            // Sort: soonest first (already sorted by exam date in DB query)
            examCountdowns.setValue(countdowns);
        });

        // Load async data
        loadWeeklyMinutes();
        loadStreak();
        loadDailyGoal();
    }

    // ── Daily goal ────────────────────────────────────────────────────────
    private void loadDailyGoal() {
        int goal = prefs.getInt(KEY_GOAL_MINS, 120);
        dailyGoalMins.setValue(goal);
    }

    /** Persist the user's daily goal (in minutes) */
    public void setDailyGoalHours(int hours) {
        int mins = hours * 60;
        prefs.edit().putInt(KEY_GOAL_MINS, mins).apply();
        dailyGoalMins.setValue(mins);
    }

    // ── Weekly bars ───────────────────────────────────────────────────────
    private void loadWeeklyMinutes() {
        long weekStart    = DateUtils.midnightOffset(-6);
        long prevWeekStart = DateUtils.midnightOffset(-13);

        sessionRepo.getInRangeSync(prevWeekStart, today + 86_399_999L, sessions -> {
            int[] thisMins = new int[7];
            int thisWeekTotal = 0, prevWeekTotal = 0;

            if (sessions != null) {
                for (StudySession s : sessions) {
                    long offset7  = (s.dateMillis - weekStart) / 86_400_000L;
                    long offset14 = (s.dateMillis - prevWeekStart) / 86_400_000L;
                    if (offset7 >= 0 && offset7 < 7) {
                        thisMins[(int) offset7] += s.durationMinutes;
                        thisWeekTotal += s.durationMinutes;
                    } else if (offset14 >= 0 && offset14 < 7) {
                        prevWeekTotal += s.durationMinutes;
                    }
                }
            }
            weeklyMinutes.postValue(thisMins);

            // Build insight text
            String insight;
            if (thisWeekTotal == 0 && prevWeekTotal == 0) {
                insight = "📚 Start studying to see your weekly comparison!";
            } else if (prevWeekTotal == 0) {
                insight = "🚀 " + (thisWeekTotal / 60) + "h studied this week — great start!";
            } else {
                int diff = ((thisWeekTotal - prevWeekTotal) * 100) / prevWeekTotal;
                if (diff > 0) insight = "📈 You've studied " + diff + "% more than last week — keep it up!";
                else if (diff < 0) insight = "📉 " + Math.abs(diff) + "% less than last week — push harder!";
                else insight = "↔ Same study time as last week — try to beat it!";
            }
            insightText.postValue(insight);
        });
    }

    // ── Streak ────────────────────────────────────────────────────────────
    private void loadStreak() {
        long start = DateUtils.midnightOffset(-89);
        sessionRepo.getInRangeSync(start, today + 86_399_999L, sessions -> {
            Set<Long> daysWithStudy = new HashSet<>();
            if (sessions != null) {
                for (StudySession s : sessions) daysWithStudy.add(s.dateMillis);
            }
            int streak = 0;
            long check = today;
            while (daysWithStudy.contains(check)) { streak++; check -= 86_400_000L; }
            studyStreak.postValue(streak);
        });
    }

    public void refreshAll() {
        loadWeeklyMinutes();
        loadStreak();
    }
}
