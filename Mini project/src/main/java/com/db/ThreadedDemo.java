package com.db;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadedDemo {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Starting Multi-threaded Demo ---");
        InMemoryDatabase<String> db = new InMemoryDatabase<>();
        db.start();

        ExecutorService executor = Executors.newFixedThreadPool(5);

        // Concurrent PUTs
        System.out.println("Performing concurrent PUT operations...");
        for (int i = 0; i < 10; i++) {
            final int key = i;
            executor.submit(() -> {
                db.put(key, "Val-" + key, 2000); // 2 seconds TTL
                System.out.println("Thread " + Thread.currentThread().getId() + " PUT key " + key);
            });
        }

        // Concurrent GETs
        System.out.println("Performing concurrent GET operations...");
        for (int i = 0; i < 5; i++) {
            final int key = i;
            executor.submit(() -> {
                String val = db.get(key);
                System.out.println("Thread " + Thread.currentThread().getId() + " GET key " + key + ": " + val);
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nWaiting for TTL to expire (3 seconds)...");
        Thread.sleep(3000);

        System.out.println("Checking keys after TTL expiry...");
        for (int i = 0; i < 10; i++) {
            String val = db.get(i);
            System.out.println("GET key " + i + ": " + val);
        }

        db.stop();
        System.out.println("--- Demo Completed ---");
    }
}
