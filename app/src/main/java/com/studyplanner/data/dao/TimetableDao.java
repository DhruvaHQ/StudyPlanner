package com.studyplanner.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.studyplanner.data.entity.TimetableEntry;

import java.util.List;

@Dao
public interface TimetableDao {

    @Query("SELECT * FROM timetable_entries ORDER BY examDateMillis ASC")
    LiveData<List<TimetableEntry>> getAll();

    @Query("SELECT * FROM timetable_entries ORDER BY examDateMillis ASC")
    List<TimetableEntry> getAllSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TimetableEntry entry);

    @Update
    void update(TimetableEntry entry);

    @Delete
    void delete(TimetableEntry entry);

    @Query("DELETE FROM timetable_entries")
    void deleteAll();

    @Query("UPDATE timetable_entries SET generatedSessionCount = :count WHERE id = :id")
    void updateSessionCount(int id, int count);
}
