package com.studyplanner.ui.schedule;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.repository.SessionRepository;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.util.DateUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleViewModel extends AndroidViewModel {

    private final SessionRepository sessionRepo;
    private final SubjectRepository subjectRepo;

    public final MutableLiveData<Long> selectedDate = new MutableLiveData<>(DateUtils.todayMidnight());

    public final LiveData<List<StudySession>> sessions;

    public final LiveData<List<Subject>> subjects;
    public final MutableLiveData<Map<Integer, Subject>> subjectMap = new MutableLiveData<>(new HashMap<>());

    public ScheduleViewModel(@NonNull Application application) {
        super(application);
        sessionRepo = new SessionRepository(application);
        subjectRepo = new SubjectRepository(application);

        sessions = Transformations.switchMap(selectedDate, date -> sessionRepo.getByDate(date));

        subjects    = subjectRepo.getAll();
        subjects.observeForever(list -> {
            Map<Integer, Subject> map = new HashMap<>();
            if (list != null) for (Subject s : list) map.put(s.id, s);
            subjectMap.setValue(map);
        });
    }

    public void selectDate(long midnightMillis) { selectedDate.setValue(midnightMillis); }

    public void insert(StudySession s) { sessionRepo.insert(s, null); }
    public void update(StudySession s) { sessionRepo.update(s); }
    public void delete(StudySession s) { sessionRepo.delete(s); }
    public void setCompleted(int id, boolean done) { sessionRepo.setCompleted(id, done); }
}
