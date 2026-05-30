package com.studyplanner.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.studyplanner.data.entity.Subject;

import java.util.List;

@Dao
public interface SubjectDao {

    @Query("SELECT * FROM subjects ORDER BY name ASC")
    LiveData<List<Subject>> getAll();

    @Query("SELECT * FROM subjects WHERE id = :id")
    Subject getById(int id);          // run on background thread

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Subject subject);

    @Update
    void update(Subject subject);

    @Delete
    void delete(Subject subject);

    @Query("SELECT COUNT(*) FROM subjects")
    int count();
}
