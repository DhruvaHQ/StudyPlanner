package com.studyplanner.ui.notes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.studyplanner.data.entity.Note;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.repository.NoteRepository;
import com.studyplanner.repository.SubjectRepository;

import java.util.List;

public class NotesViewModel extends AndroidViewModel {

    private final NoteRepository    noteRepo;
    private final SubjectRepository subjectRepo;

    public final LiveData<List<Subject>> subjects;
    public LiveData<List<Note>> notes;

    public NotesViewModel(@NonNull Application application) {
        super(application);
        noteRepo    = new NoteRepository(application);
        subjectRepo = new SubjectRepository(application);
        subjects    = subjectRepo.getAll();
        notes       = noteRepo.getAll();
    }

    public void loadAll()                    { notes = noteRepo.getAll(); }
    public void loadBySubject(int subjectId) { notes = noteRepo.getBySubject(subjectId); }

    public void addNote(String title, String content, int subjectId) {
        noteRepo.insert(new Note(title, content, subjectId));
    }
    public void updateNote(Note n) { noteRepo.update(n); }
    public void deleteNote(Note n) { noteRepo.delete(n); }
    public void togglePin(Note n)  {
        n.isPinned = !n.isPinned;
        noteRepo.update(n);
    }
}
