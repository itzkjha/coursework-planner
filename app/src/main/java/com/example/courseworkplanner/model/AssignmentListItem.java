package com.example.courseworkplanner.model;

import androidx.room.Embedded;

/** Projection aliases in AssignmentDao match these public fields exactly. */
public class AssignmentListItem {
    @Embedded public Assignment assignment;
    public String courseCode;
    public String courseName;
}
