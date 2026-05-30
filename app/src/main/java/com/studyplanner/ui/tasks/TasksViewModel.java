package com.studyplanner.ui.tasks;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.Task;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.TaskRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TasksViewModel extends AndroidViewModel {

    private final TaskRepository    taskRepo;
    private final SubjectRepository subjectRepo;

    /** -1 = all subjects */
    public final MutableLiveData<Integer> selectedSubjectId = new MutableLiveData<>(-1);

    public final LiveData<List<Task>> tasks;

    public final LiveData<List<Subject>> subjects;
    public final MutableLiveData<Map<Integer, Subject>> subjectMap = new MutableLiveData<>(new HashMap<>());

    public TasksViewModel(@NonNull Application application) {
        super(application);
        taskRepo    = new TaskRepository(application);
        subjectRepo = new SubjectRepository(application);

        tasks = Transformations.switchMap(selectedSubjectId, id -> {
            if (id == null || id == -1) return taskRepo.getAll();
            return taskRepo.getBySubject(id);
        });

        subjects    = subjectRepo.getAll();
        subjects.observeForever(list -> {
            Map<Integer, Subject> map = new HashMap<>();
            if (list != null) for (Subject s : list) map.put(s.id, s);
            subjectMap.setValue(map);
        });
    }

    public void filterBySubject(int subjectId) { selectedSubjectId.setValue(subjectId); }
    public void showAll()                       { selectedSubjectId.setValue(-1); }

    public void insert(Task t)              { taskRepo.insert(t); }
    public void update(Task t)              { taskRepo.update(t); }
    public void delete(Task t)              { taskRepo.delete(t); }
    public void setCompleted(int id, boolean done) { taskRepo.setCompleted(id, done); }
}
