package com.example.courseworkplanner.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** A course owns zero or more assignments. IDs remain stable when edited. */
@Entity(tableName = "courses")
public class Course {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull public String code = "";
    @NonNull public String name = "";
}
