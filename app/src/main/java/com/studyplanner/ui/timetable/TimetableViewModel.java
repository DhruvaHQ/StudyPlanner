package com.studyplanner.ui.timetable;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.repository.TimetableRepository;

import java.util.List;

public class TimetableViewModel extends AndroidViewModel {

    private final TimetableRepository repo;

    public final LiveData<List<TimetableEntry>> entries;

    /** Emits total sessions generated after an import completes. -1 = idle, 0+ = done. */
    public final MutableLiveData<Integer> generationResult = new MutableLiveData<>(-1);

    /** True while generation is running. */
    public final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public TimetableViewModel(@NonNull Application application) {
        super(application);
        repo    = new TimetableRepository(application);
        entries = repo.getAll();
    }

    public void importEntries(List<TimetableEntry> list) {
        isLoading.postValue(true);
        repo.importAndGenerate(list, count -> {
            isLoading.postValue(false);
            generationResult.postValue(count);
        });
    }

    /** Add a single manually-entered exam and generate its study plan. */
    public void addExamAndGenerate(TimetableEntry entry, java.util.function.Consumer<Integer> onDone) {
        isLoading.postValue(true);
        java.util.List<TimetableEntry> single = new java.util.ArrayList<>();
        single.add(entry);
        repo.importAndGenerate(single, count -> {
            isLoading.postValue(false);
            generationResult.postValue(count);
            if (onDone != null) onDone.accept(count);
        });
    }

    public void deleteEntry(TimetableEntry entry) {
        repo.deleteEntry(entry);
    }

    public void clearAll() {
        repo.deleteAll();
    }
}
