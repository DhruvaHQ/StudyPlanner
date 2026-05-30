package com.studyplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.studyplanner.data.dao.TaskDao;
import com.studyplanner.data.db.AppDatabase;
import com.studyplanner.data.entity.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class TaskRepository {

    private final TaskDao      dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TaskRepository(Application app) {
        dao = AppDatabase.getInstance(app).taskDao();
    }

    public LiveData<List<Task>> getAll()               { return dao.getAll(); }
    public LiveData<List<Task>> getBySubject(int id)   { return dao.getBySubject(id); }
    public LiveData<List<Task>> getUpcoming()          { return dao.getUpcoming(); }

    public void getCounts(int subjectId, Consumer<int[]> cb) {
        executor.execute(() -> {
            int total     = dao.getTotalCount(subjectId);
            int completed = dao.getCompletedCount(subjectId);
            cb.accept(new int[]{total, completed});
        });
    }

    public void insert(Task t)                         { executor.execute(() -> dao.insert(t)); }
    public void update(Task t)                         { executor.execute(() -> dao.update(t)); }
    public void delete(Task t)                         { executor.execute(() -> dao.delete(t)); }
    public void setCompleted(int id, boolean done)     { executor.execute(() -> dao.setCompleted(id, done)); }

    public interface CountCallback { void onResult(int total, int completed); }
}
