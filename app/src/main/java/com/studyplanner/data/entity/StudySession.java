package com.studyplanner.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "study_sessions",
        foreignKeys = @ForeignKey(
                entity = Subject.class,
                parentColumns = "id",
                childColumns  = "subjectId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = @Index("subjectId")
)
public class StudySession {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int    subjectId;

    @NonNull
    public String title;

    public long dateMillis;       // midnight of the session's date
    public int  startHour;
    public int  startMinute;
    public int  durationMinutes;
    public boolean isCompleted;
    public boolean reminderEnabled;
    public String  workerRequestId; // WorkManager UUID for cancellation

    public StudySession(@NonNull String title, int subjectId, long dateMillis,
                        int startHour, int startMinute, int durationMinutes) {
        this.title           = title;
        this.subjectId       = subjectId;
        this.dateMillis      = dateMillis;
        this.startHour       = startHour;
        this.startMinute     = startMinute;
        this.durationMinutes = durationMinutes;
        this.isCompleted     = false;
        this.reminderEnabled = true;
        this.workerRequestId = "";
    }
}
