package com.studyplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.studyplanner.data.dao.NoteDao;
import com.studyplanner.data.db.AppDatabase;
import com.studyplanner.data.entity.Note;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private final NoteDao dao;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();

    public NoteRepository(Application app) {
        dao = AppDatabase.getInstance(app).noteDao();
    }

    public LiveData<List<Note>> getAll()                     { return dao.getAll(); }
    public LiveData<List<Note>> getBySubject(int subjectId)  { return dao.getBySubject(subjectId); }
    public void insert(Note n)                               { exec.execute(() -> dao.insert(n)); }
    public void update(Note n)                               { exec.execute(() -> dao.update(n)); }
    public void delete(Note n)                               { exec.execute(() -> dao.delete(n)); }
    public void setPinned(int id, boolean pinned)            { exec.execute(() -> dao.setPinned(id, pinned)); }
}
