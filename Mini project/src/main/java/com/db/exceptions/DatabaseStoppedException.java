package com.db.exceptions;

public class DatabaseStoppedException extends DatabaseException {
    public DatabaseStoppedException(String message) {
        super("Database is currently stopped: " + message);
    }
}
