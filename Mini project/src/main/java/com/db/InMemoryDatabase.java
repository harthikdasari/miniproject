package com.db;

import com.db.exceptions.DatabaseStoppedException;
import com.db.exceptions.KeyNotFoundException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class InMemoryDatabase<T> {
    private final Map<Integer, DatabaseEntry<T>> storage = new ConcurrentHashMap<>();
    private volatile boolean running = false;
    private final AtomicBoolean cleanupRunning = new AtomicBoolean(false);
    private ExecutorService cleanupExecutor;

    public synchronized void start() {
        if (running)
            return;
        running = true;
        startCleanupThread();
        System.out.println("Database STARTED");
    }

    public synchronized void stop() {
        if (!running)
            return;
        running = false;
        if (cleanupExecutor != null) {
            cleanupExecutor.shutdownNow();
        }
        System.out.println("Database STOPPED");
    }

    private void checkRunning() {
        if (!running) {
            throw new DatabaseStoppedException("Operation denied.");
        }
    }

    public void put(Integer key, T value, long ttlMillis) {
        checkRunning();
        storage.put(key, new DatabaseEntry<>(value, ttlMillis));
    }

    public T get(Integer key) {
        checkRunning();
        DatabaseEntry<T> entry = storage.get(key);

        if (entry != null && entry.isExpired()) {
            storage.remove(key); // Lazy expiration
            return null;
        }

        return (entry != null) ? entry.getValue() : null;
    }

    public void delete(Integer key) {
        checkRunning();
        if (storage.remove(key) == null) {
            throw new KeyNotFoundException(key);
        }
    }

    private void startCleanupThread() {
        cleanupExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "TTL-Cleanup-Thread");
            t.setDaemon(true);
            return t;
        });

        cleanupExecutor.submit(() -> {
            while (running) {
                try {
                    Thread.sleep(1000);
                    cleanupExpiredKeys();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    private void cleanupExpiredKeys() {
        storage.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    public boolean isRunning() {
        return running;
    }
}
