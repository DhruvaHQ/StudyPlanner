package com.studyplanner.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects")
public class Subject {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String name;

    @NonNull
    public String colorHex;   // e.g. "#FF6B6B"

    @NonNull
    public String emoji;      // e.g. "📚"

    public long createdAt;

    public Subject(@NonNull String name, @NonNull String colorHex, @NonNull String emoji) {
        this.name      = name;
        this.colorHex  = colorHex;
        this.emoji     = emoji;
        this.createdAt = System.currentTimeMillis();
    }
}
