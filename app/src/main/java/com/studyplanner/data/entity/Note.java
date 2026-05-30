package com.studyplanner.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "notes",
        foreignKeys = @ForeignKey(
                entity  = Subject.class,
                parentColumns = "id",
                childColumns  = "subjectId",
                onDelete      = ForeignKey.CASCADE
        ),
        indices = @Index("subjectId")
)
public class Note {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int subjectId;

    @NonNull
    public String title;

    @NonNull
    public String content;

    public long createdAt;
    public long updatedAt;
    public boolean isPinned;

    public Note(@NonNull String title, @NonNull String content, int subjectId) {
        this.title     = title;
        this.content   = content;
        this.subjectId = subjectId;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isPinned  = false;
    }
}
