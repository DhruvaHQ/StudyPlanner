package com.studyplanner.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One row in the uploaded timetable.
 * Each entry represents a subject that needs to be studied before its exam date.
 */
@Entity(tableName = "timetable_entries")
public class TimetableEntry {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String subjectName;   // e.g. "Mathematics"

    @NonNull
    public String colorHex;      // e.g. "#FF6B6B"

    @NonNull
    public String emoji;         // e.g. "📐"

    /** Epoch-millis of the exam date (midnight). */
    public long examDateMillis;

    /** How many hours per day should be allocated for this subject. */
    public int dailyHours;

    /** Total sessions that were auto-generated for this entry. */
    public int generatedSessionCount;

    public long createdAt;

    public TimetableEntry(@NonNull String subjectName, @NonNull String colorHex,
                          @NonNull String emoji, long examDateMillis, int dailyHours) {
        this.subjectName          = subjectName;
        this.colorHex             = colorHex;
        this.emoji                = emoji;
        this.examDateMillis       = examDateMillis;
        this.dailyHours           = dailyHours;
        this.generatedSessionCount = 0;
        this.createdAt            = System.currentTimeMillis();
    }
}
