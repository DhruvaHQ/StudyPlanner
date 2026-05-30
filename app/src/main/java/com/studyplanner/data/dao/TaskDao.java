package com.studyplanner.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.studyplanner.data.entity.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority DESC, dueDateMillis ASC")
    LiveData<List<Task>> getAll();

    @Query("SELECT * FROM tasks WHERE subjectId = :subjectId ORDER BY isCompleted ASC, priority DESC, dueDateMillis ASC")
    LiveData<List<Task>> getBySubject(int subjectId);

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY dueDateMillis ASC LIMIT 8")
    LiveData<List<Task>> getUpcoming();

    @Query("SELECT COUNT(*) FROM tasks WHERE subjectId = :subjectId")
    int getTotalCount(int subjectId);       // background thread only

    @Query("SELECT COUNT(*) FROM tasks WHERE subjectId = :subjectId AND isCompleted = 1")
    int getCompletedCount(int subjectId);   // background thread only

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :id")
    void setCompleted(int id, boolean completed);
}
