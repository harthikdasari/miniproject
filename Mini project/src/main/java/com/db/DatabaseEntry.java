package com.db;

public class DatabaseEntry<T> {
    private final T value;
    private final long expiryTime; // -1 means no expiry

    public DatabaseEntry(T value, long ttlMillis) {
        this.value = value;
        if (ttlMillis > 0) {
            this.expiryTime = System.currentTimeMillis() + ttlMillis;
        } else {
            this.expiryTime = -1;
        }
    }

    public T getValue() {
        return value;
    }

    public boolean isExpired() {
        if (expiryTime == -1) {
            return false;
        }
        return System.currentTimeMillis() > expiryTime;
    }

    public long getExpiryTime() {
        return expiryTime;
    }
}
