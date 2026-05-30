package com.studyplanner.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.studyplanner.data.dao.SessionDao;
import com.studyplanner.data.dao.SubjectDao;
import com.studyplanner.data.dao.TimetableDao;
import com.studyplanner.data.db.AppDatabase;
import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.util.PlannerEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class TimetableRepository {

    private final TimetableDao    timetableDao;
    private final SubjectDao      subjectDao;
    private final SessionDao      sessionDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TimetableRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        timetableDao   = db.timetableDao();
        subjectDao     = db.subjectDao();
        sessionDao     = db.sessionDao();
    }

    public LiveData<List<TimetableEntry>> getAll() {
        return timetableDao.getAll();
    }

    public void deleteEntry(TimetableEntry entry) {
        executor.execute(() -> timetableDao.delete(entry));
    }

    public void deleteAll() {
        executor.execute(timetableDao::deleteAll);
    }

    /**
     * Insert all timetable entries, auto-create Subject rows if needed,
     * then generate and insert StudySessions via PlannerEngine.
     * Calls {@code onDone} with the total session count on the bg thread.
     */
    public void importAndGenerate(List<TimetableEntry> entries, Consumer<Integer> onDone) {
        executor.execute(() -> {
            // 1. Insert timetable entries & create subjects
            List<Integer> subjectIds = new ArrayList<>();
            for (TimetableEntry entry : entries) {
                long entryId = timetableDao.insert(entry);
                entry.id = (int) entryId;

                // Create a matching Subject if it doesn't exist by name
                Subject subject = new Subject(
                        entry.subjectName,
                        entry.colorHex,
                        entry.emoji
                );
                long subjId = subjectDao.insert(subject);
                subjectIds.add((int) subjId);
            }

            // 2. Run planner
            List<StudySession> sessions = PlannerEngine.generate(entries, subjectIds);

            // 3. Bulk insert sessions
            for (StudySession s : sessions) {
                sessionDao.insert(s);
            }

            // 4. Update session count per entry
            for (TimetableEntry entry : entries) {
                timetableDao.updateSessionCount(entry.id, entry.generatedSessionCount);
            }

            if (onDone != null) onDone.accept(sessions.size());
        });
    }
}
