package com.studyplanner.ui.pomodoro;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyplanner.data.entity.Subject;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.util.DateUtils;

import java.util.List;

public class PomodoroViewModel extends AndroidViewModel {

    private static final String PREFS     = "pomodoro_prefs";
    private static final String KEY_TODAY = "pom_date";
    private static final String KEY_COUNT = "pom_count";

    private final SubjectRepository subjectRepo;
    private final SharedPreferences prefs;

    public final LiveData<List<Subject>> subjects;
    public final MutableLiveData<Integer> todayPomodoroCount = new MutableLiveData<>(0);

    public PomodoroViewModel(@NonNull Application application) {
        super(application);
        subjectRepo = new SubjectRepository(application);
        subjects    = subjectRepo.getAll();
        prefs       = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        loadTodayCount();
    }

    private void loadTodayCount() {
        long today     = DateUtils.todayMidnight();
        long savedDate = prefs.getLong(KEY_TODAY, 0L);
        if (savedDate != today) {
            prefs.edit().putLong(KEY_TODAY, today).putInt(KEY_COUNT, 0).apply();
            todayPomodoroCount.setValue(0);
        } else {
            todayPomodoroCount.setValue(prefs.getInt(KEY_COUNT, 0));
        }
    }

    public void recordPomodoroSession(int durationMins, int subjectId) {
        int newCount = prefs.getInt(KEY_COUNT, 0) + 1;
        prefs.edit().putInt(KEY_COUNT, newCount).apply();
        todayPomodoroCount.postValue(newCount);
    }
}
