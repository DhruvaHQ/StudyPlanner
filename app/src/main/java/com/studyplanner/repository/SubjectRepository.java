package com.studyplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.studyplanner.data.dao.SubjectDao;
import com.studyplanner.data.db.AppDatabase;
import com.studyplanner.data.entity.Subject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class SubjectRepository {

    private final SubjectDao     dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public SubjectRepository(Application app) {
        dao = AppDatabase.getInstance(app).subjectDao();
    }

    public LiveData<List<Subject>> getAll() { return dao.getAll(); }

    public void insert(Subject s)  { executor.execute(() -> dao.insert(s)); }
    public void update(Subject s)  { executor.execute(() -> dao.update(s)); }
    public void delete(Subject s)  { executor.execute(() -> dao.delete(s)); }

    /** Fetch by id on a bg thread; result delivered via callback on bg thread. */
    public void getById(int id, Consumer<Subject> callback) {
        executor.execute(() -> callback.accept(dao.getById(id)));
    }
}
