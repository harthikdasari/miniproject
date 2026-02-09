package com.db.exceptions;

public class KeyNotFoundException extends DatabaseException {
    public KeyNotFoundException(Integer key) {
        super("Key not found: " + key);
    }
}
