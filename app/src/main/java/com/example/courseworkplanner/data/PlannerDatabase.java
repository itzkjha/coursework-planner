package com.example.courseworkplanner.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.courseworkplanner.model.Assignment;
import com.example.courseworkplanner.model.Course;

@Database(entities = {Course.class, Assignment.class}, version = 1, exportSchema = true)
public abstract class PlannerDatabase extends RoomDatabase {
    public static final String FILE_NAME = "coursework_planner.db";
    private static volatile PlannerDatabase instance;
    public abstract CourseDao courseDao();
    public abstract AssignmentDao assignmentDao();

    public static PlannerDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (PlannerDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            PlannerDatabase.class, FILE_NAME).build();
                }
            }
        }
        return instance;
    }
}
