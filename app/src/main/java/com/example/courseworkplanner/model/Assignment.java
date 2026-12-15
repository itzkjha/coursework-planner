package com.example.courseworkplanner.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** dueEpochDay is LocalDate.toEpochDay(), never a midnight timestamp. */
@Entity(tableName = "assignments", foreignKeys = @ForeignKey(
        entity = Course.class, parentColumns = "id", childColumns = "courseId",
        onDelete = ForeignKey.RESTRICT), indices = @Index("courseId"))
public class Assignment {
    public static final int LOW = 0, MEDIUM = 1, HIGH = 2;
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long courseId;
    @NonNull public String title = "";
    public String notes;
    public long dueEpochDay;
    public int priority = MEDIUM;
    public boolean completed;
    public long createdAt;
    public long updatedAt;
}
