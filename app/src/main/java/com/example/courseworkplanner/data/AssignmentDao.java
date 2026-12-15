package com.example.courseworkplanner.data;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.courseworkplanner.model.*;
import java.util.List;

@Dao
public interface AssignmentDao {
    String JOIN = "SELECT a.*, c.code AS courseCode, c.name AS courseName "
            + "FROM assignments a JOIN courses c ON c.id = a.courseId ";
    String ACTIVE_ORDER = " ORDER BY a.dueEpochDay, a.priority DESC, a.id";
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Assignment assignment);
    @Update
    int update(Assignment assignment);
    @Query("DELETE FROM assignments WHERE id = :id")
    int delete(long id);
    @Query("SELECT * FROM assignments WHERE id = :id")
    Assignment getById(long id);
    @Query("SELECT * FROM assignments WHERE id = :id")
    LiveData<Assignment> observeById(long id);
    @Query(JOIN + "ORDER BY a.completed, "
            + "CASE WHEN a.completed = 0 THEN a.dueEpochDay END, "
            + "CASE WHEN a.completed = 0 THEN a.priority END DESC, "
            + "CASE WHEN a.completed = 1 THEN a.updatedAt END DESC, a.id")
    LiveData<List<AssignmentListItem>> observeAll();
    @Query(JOIN + "WHERE a.completed = 0 AND a.dueEpochDay >= :today" + ACTIVE_ORDER)
    LiveData<List<AssignmentListItem>> observeUpcoming(long today);
    @Query(JOIN + "WHERE a.completed = 0 AND a.dueEpochDay < :today" + ACTIVE_ORDER)
    LiveData<List<AssignmentListItem>> observeOverdue(long today);
    @Query(JOIN + "WHERE a.completed = 1 ORDER BY a.updatedAt DESC, a.id")
    LiveData<List<AssignmentListItem>> observeCompleted();
    @Query("UPDATE assignments SET completed = :completed, updatedAt = :updatedAt WHERE id = :id")
    int setCompleted(long id, boolean completed, long updatedAt);
    @Query("SELECT COUNT(*) AS total, "
            + "COALESCE(SUM(CASE WHEN completed = 0 AND dueEpochDay >= :today THEN 1 ELSE 0 END), 0) AS upcoming, "
            + "COALESCE(SUM(CASE WHEN completed = 0 AND dueEpochDay < :today THEN 1 ELSE 0 END), 0) AS overdue, "
            + "COALESCE(SUM(CASE WHEN completed = 1 THEN 1 ELSE 0 END), 0) AS completed FROM assignments")
    LiveData<DashboardCounts> observeCounts(long today);
}
