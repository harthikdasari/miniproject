# Command-Driven In-Memory Database

A generic, thread-safe, in-memory database implemented in Java, supporting TTL (Time-To-Live) and command-based interaction.

## Features
- **Generic Data Storage**: Stores values of any type (String used in CLI).
- **TTL Support**: Optional expiration for entries.
- **Thread-Safety**: Uses `ConcurrentHashMap` for concurrent data access.
- **Lifecycle Control**: `START` and `STOP` commands to control DB availability.
- **Background Cleanup**: Dedicated thread to remove expired entries periodically.
- **Lazy Expiration**: Expired entries are also checked and removed during `GET` operations.

## OOP Design
- **Command Pattern**: Encapsulates user input into `Command` objects.
- **Parser-Execution Separation**: `CommandParser` validates and tokenizes input, decoupled from the `InMemoryDatabase` logic.
- **Entry Model**: `DatabaseEntry` stores value and calculates expiry time.

## Concurrency Strategy
- **`ConcurrentHashMap`**: Chosen for high scalability and thread-safety without coarse-grained locking on the entire map.
- **`volatile` usage**: The `running` flag is marked `volatile` to ensure visibility across threads when the database is started or stopped.
- **`synchronized` usage**: Used on `start()` and `stop()` methods to prevent race conditions during lifecycle transitions.

## Commands
- `PUT <key> <value> [<ttlMillis>]`
- `GET <key>`
- `DELETE <key>`
- `START`
- `STOP`
- `EXIT`

## How to Run

### Compile
```bash
javac -d bin src/main/java/com/db/*.java src/main/java/com/db/enums/*.java src/main/java/com/db/exceptions/*.java
```

### Run CLI
```bash
java -cp bin com.db.Main
```

### Run Multi-threaded Demo
```bash
java -cp bin com.db.ThreadedDemo
```

## Sample Input
```
START
PUT 1 Hello
PUT 2 World 5000
GET 1
GET 2
STOP
PUT 3 Denied
START
GET 1
```
