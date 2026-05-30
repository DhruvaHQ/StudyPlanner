package com.studyplanner.ui.subjects;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.studyplanner.data.entity.Subject;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.TaskRepository;

import java.util.List;

public class SubjectsViewModel extends AndroidViewModel {

    private final SubjectRepository subjectRepo;
    private final TaskRepository    taskRepo;

    public final LiveData<List<Subject>> subjects;

    public SubjectsViewModel(@NonNull Application application) {
        super(application);
        subjectRepo = new SubjectRepository(application);
        taskRepo    = new TaskRepository(application);
        subjects    = subjectRepo.getAll();
    }

    public void insert(Subject s) { subjectRepo.insert(s); }
    public void update(Subject s) { subjectRepo.update(s); }
    public void delete(Subject s) { subjectRepo.delete(s); }

    public void getTaskCounts(int subjectId, TaskRepository.CountCallback cb) {
        taskRepo.getCounts(subjectId, counts -> cb.onResult(counts[0], counts[1]));
    }

    public interface CountCallback {
        void onResult(int total, int completed);
    }
}
