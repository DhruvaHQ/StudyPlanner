package com.studyplanner.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "tasks",
        foreignKeys = @ForeignKey(
                entity = Subject.class,
                parentColumns = "id",
                childColumns  = "subjectId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = @Index("subjectId")
)
public class Task {

    public static final int PRIORITY_LOW    = 1;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_HIGH   = 3;

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int subjectId;

    @NonNull
    public String title;

    public Long    dueDateMillis;  // nullable — null means no due date
    public boolean isCompleted;
    public int     priority;       // 1=Low  2=Medium  3=High
    public long    createdAt;

    public Task(@NonNull String title, int subjectId, int priority) {
        this.title      = title;
        this.subjectId  = subjectId;
        this.priority   = priority;
        this.isCompleted = false;
        this.createdAt  = System.currentTimeMillis();
    }
}
