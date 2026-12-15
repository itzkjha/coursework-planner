package com.example.courseworkplanner.data;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.courseworkplanner.model.Course;
import java.util.List;

@Dao
public interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY code COLLATE NOCASE, id")
    LiveData<List<Course>> observeAll();
    @Query("SELECT * FROM courses WHERE id = :id")
    Course getById(long id);
    @Query("SELECT * FROM courses WHERE id = :id")
    LiveData<Course> observeById(long id);
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Course course);
    @Update
    int update(Course course);
    @Query("SELECT COUNT(*) FROM assignments WHERE courseId = :courseId")
    int countAssignments(long courseId);
    // One conditional SQL statement is atomic, including across connections.
    @Query("DELETE FROM courses WHERE id = :id AND NOT EXISTS "
            + "(SELECT 1 FROM assignments WHERE courseId = :id)")
    int deleteUnused(long id);
}
