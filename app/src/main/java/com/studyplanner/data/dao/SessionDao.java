package com.studyplanner.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.studyplanner.data.entity.StudySession;

import java.util.List;

@Dao
public interface SessionDao {

    @Query("SELECT * FROM study_sessions WHERE dateMillis = :dateMillis ORDER BY startHour ASC, startMinute ASC")
    LiveData<List<StudySession>> getByDate(long dateMillis);

    @Query("SELECT * FROM study_sessions ORDER BY dateMillis ASC, startHour ASC")
    LiveData<List<StudySession>> getAll();

    /* Used for weekly stats — must run on background thread */
    @Query("SELECT * FROM study_sessions WHERE dateMillis >= :start AND dateMillis <= :end")
    List<StudySession> getInRangeSync(long start, long end);

    @Query("SELECT * FROM study_sessions WHERE dateMillis >= :start AND dateMillis <= :end")
    LiveData<List<StudySession>> getInRange(long start, long end);

    @Query("SELECT * FROM study_sessions WHERE subjectId = :subjectId")
    LiveData<List<StudySession>> getBySubject(int subjectId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(StudySession session);

    @Update
    void update(StudySession session);

    @Delete
    void delete(StudySession session);

    @Query("UPDATE study_sessions SET isCompleted = :completed WHERE id = :id")
    void setCompleted(int id, boolean completed);
}
