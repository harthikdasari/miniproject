package com.db;

import com.db.exceptions.DatabaseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        InMemoryDatabase<String> db = new InMemoryDatabase<>();
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- Command-Driven In-Memory Database ---");
        System.out.println("Commands: PUT, GET, DELETE, START, STOP, EXIT");

        // Start by default or wait for START command?
        // Requirements mention START command, so I'll wait or auto-start?
        // I'll auto-start for convenience but keep START/STOP functional.
        db.start();

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine())
                break;
            String input = scanner.nextLine();

            try {
                Command cmd = CommandParser.parse(input);

                switch (cmd.getType()) {
                    case PUT:
                        db.put(cmd.getKey(), cmd.getRawValue(), cmd.getTtl());
                        System.out.println("OK");
                        break;
                    case GET:
                        String val = db.get(cmd.getKey());
                        System.out.println(val != null ? val : "NULL");
                        break;
                    case DELETE:
                        db.delete(cmd.getKey());
                        System.out.println("OK");
                        break;
                    case START:
                        db.start();
                        break;
                    case STOP:
                        db.stop();
                        break;
                    case EXIT:
                        db.stop();
                        System.out.println("Exiting...");
                        System.exit(0);
                        break;
                }
            } catch (DatabaseException e) {
                System.err.println("ERROR: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("CRITICAL ERROR: " + e.getMessage());
            }
        }
    }
}
