package com.db;

import com.db.enums.CommandType;
import com.db.exceptions.InvalidCommandException;
import com.db.exceptions.InvalidTTLException;

public class CommandParser {

    public static Command parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidCommandException("Input command cannot be empty.");
        }

        String[] tokens = input.trim().split("\\s+");
        String commandName = tokens[0].toUpperCase();

        try {
            CommandType type = CommandType.valueOf(commandName);
            switch (type) {
                case PUT:
                    return parsePut(tokens);
                case GET:
                case DELETE:
                    return parseKeyOnly(type, tokens);
                case START:
                case STOP:
                case EXIT:
                    return parseNoArgs(type, tokens);
                default:
                    throw new InvalidCommandException("Unsupported command: " + commandName);
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Unknown command: " + commandName);
        }
    }

    private static Command parsePut(String[] tokens) {
        if (tokens.length < 3 || tokens.length > 4) {
            throw new InvalidCommandException("PUT command syntax: PUT <key> <value> [<ttlMillis>]");
        }

        Integer key = parseKey(tokens[1]);
        String value = tokens[2];
        Long ttl = -1L;

        if (tokens.length == 4) {
            try {
                ttl = Long.parseLong(tokens[3]);
                if (ttl <= 0) {
                    throw new InvalidTTLException("TTL must be positive: " + ttl);
                }
            } catch (NumberFormatException e) {
                throw new InvalidTTLException("Invalid TTL format: " + tokens[3]);
            }
        }

        return new Command(CommandType.PUT, key, value, ttl);
    }

    private static Command parseKeyOnly(CommandType type, String[] tokens) {
        if (tokens.length != 2) {
            throw new InvalidCommandException(type + " command syntax: " + type + " <key>");
        }
        Integer key = parseKey(tokens[1]);
        return new Command(type, key, null, -1L);
    }

    private static Command parseNoArgs(CommandType type, String[] tokens) {
        if (tokens.length != 1) {
            throw new InvalidCommandException(type + " command takes no arguments.");
        }
        return new Command(type, null, null, -1L);
    }

    private static Integer parseKey(String token) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Key must be an integer: " + token);
        }
    }
}
