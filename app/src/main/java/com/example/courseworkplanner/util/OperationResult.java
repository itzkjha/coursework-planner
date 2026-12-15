package com.example.courseworkplanner.util;

/** One LiveData per operation: PENDING until the actual database work finishes. */
public final class OperationResult<T> {
    public enum Status { PENDING, SUCCESS, ERROR }
    public enum Error { NONE, VALIDATION, NOT_FOUND, COURSE_IN_USE, DATABASE }
    public final Status status;
    public final T value;
    public final Error error;
    public final String message;
    private OperationResult(Status status, T value, Error error, String message) {
        this.status = status;
        this.value = value;
        this.error = error;
        this.message = message;
    }
    public static <T> OperationResult<T> pending() {
        return new OperationResult<>(Status.PENDING, null, Error.NONE, "Working");
    }
    public static <T> OperationResult<T> success(T value) {
        return new OperationResult<>(Status.SUCCESS, value, Error.NONE, "Saved");
    }
    public static <T> OperationResult<T> failure(Error error, String message) {
        return new OperationResult<>(Status.ERROR, null, error, message);
    }
}
