package com.studyplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.studyplanner.data.dao.SessionDao;
import com.studyplanner.data.db.AppDatabase;
import com.studyplanner.data.entity.StudySession;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class SessionRepository {

    private final SessionDao     dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public SessionRepository(Application app) {
        dao = AppDatabase.getInstance(app).sessionDao();
    }

    public LiveData<List<StudySession>> getByDate(long dateMillis) {
        return dao.getByDate(dateMillis);
    }

    public LiveData<List<StudySession>> getAll() { return dao.getAll(); }

    public LiveData<List<StudySession>> getInRange(long start, long end) {
        return dao.getInRange(start, end);
    }

    public void getInRangeSync(long start, long end, Consumer<List<StudySession>> cb) {
        executor.execute(() -> cb.accept(dao.getInRangeSync(start, end)));
    }

    public void insert(StudySession s, Consumer<Long> idCallback) {
        executor.execute(() -> {
            long id = dao.insert(s);
            if (idCallback != null) idCallback.accept(id);
        });
    }

    public void update(StudySession s)              { executor.execute(() -> dao.update(s)); }
    public void delete(StudySession s)              { executor.execute(() -> dao.delete(s)); }
    public void setCompleted(int id, boolean done)  { executor.execute(() -> dao.setCompleted(id, done)); }
}
