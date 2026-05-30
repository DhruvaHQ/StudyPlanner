package com.studyplanner.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.studyplanner.data.dao.NoteDao;
import com.studyplanner.data.dao.SessionDao;
import com.studyplanner.data.dao.SubjectDao;
import com.studyplanner.data.dao.TaskDao;
import com.studyplanner.data.dao.TimetableDao;
import com.studyplanner.data.entity.Note;
import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.Task;
import com.studyplanner.data.entity.TimetableEntry;

@Database(
        entities = {Subject.class, StudySession.class, Task.class,
                    TimetableEntry.class, Note.class},
        version  = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract SubjectDao   subjectDao();
    public abstract SessionDao   sessionDao();
    public abstract TaskDao      taskDao();
    public abstract TimetableDao timetableDao();
    public abstract NoteDao      noteDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "studyplanner.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
