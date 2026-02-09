# Project Design & Reflection Questions

This document addresses the conceptual questions posed during each phase of the project development.

## Phase 1 — Command Parser
**Q: Why separate parsing from execution?**
**A:** This separation follows the **Single Responsibility Principle**. The parser is only concerned with input validation and converting text to structural data (`Command`). The database is only concerned with data management. This makes the code easier to test, maintain, and extend (e.g., adding a new command only requires a parser update, not a database refactor).

**Q: What exceptions should be thrown for invalid commands?**
**A:** `InvalidCommandException` for malformed syntax, `InvalidTTLException` for bad TTL values, and potentially `UnknownCommandException` if the verb isn't recognized.

## Phase 2 — Basic In-Memory DB
**Q: Why is HashMap enough initially?**
**A:** In a single-threaded environment, `HashMap` provides O(1) average time complexity for basic operations without the overhead of synchronization.

**Q: Why key type should not be generic here?**
**A:** The project objective specifically mandated **Integer keys**. Forcing a specific type simplifies indexing and avoids the complexity of ensuring `equals()` and `hashCode()` are correctly implemented for any arbitrary generic key type.

## Phase 3 — TTL Support
**Q: Why store expiry as epoch time?**
**A:** Epoch time (milliseconds since 1970) allows for absolute comparisons (`currentTime > expiryTime`). It is much faster and more reliable than calculating offsets relative to a start time or storing durations.

**Q: What happens if system clock changes?**
**A:** If the clock is moved forward, entries might expire prematurely. If moved backward, they might persist longer than intended. Modern systems use NTP to keep clocks stable, but for critical applications, a monotonic clock (`System.nanoTime()`) or a logical clock might be preferred to avoid "jumps."

## Phase 4 — Lazy Expiration on GET
**Q: Why lazy expiration is simpler?**
**A:** It avoids the need for a separate polling thread or complicated timers for every single entry. It ensures that the user never sees expired data without constant background processing.

**Q: What memory issue can occur?**
**A:** If many entries are added with TTL but are **never accessed**, they will sit in memory indefinitely (a "silent memory leak"). This is why a background cleanup thread (Phase 8) is necessary.

## Phase 5 & 6 — Concurrency
**Q: What race conditions did you observe?**
**A:** Lost updates (two threads `PUT` the same key simultaneously) and inconsistent reads (one thread reading while another is halfway through an update).

**Q: Why is HashMap unsafe here?**
**A:** `HashMap` is not thread-safe. Concurrent modifications can lead to corrupted internal state (like infinite loops in bucket linked lists or `null` values where they shouldn't be).

**Q: What object is being locked?**
**A:** In this implementation, the `ConcurrentHashMap` handles internal locking. For `start()` and `stop()`, the database instance itself (`this`) is locked.

**Q: Can GET block PUT?**
**A:** With `ConcurrentHashMap`, `GET` typically does not block `PUT` at a global level; they can happen on different segments or buckets simultaneously.

**Q: What is the performance tradeoff?**
**A:** Coarse-grained synchronization (`synchronized` methods) is simple but kills performance under high load. Fine-grained locking (like in `ConcurrentHashMap`) allows high throughput but is more complex to implement manually.

## Phase 7 — Database Lifecycle
**Q: Why is volatile enough here?**
**A:** `volatile` ensures that the `running` flag state is immediately visible to all threads. Since `running` is only toggled in `synchronized` blocks, we don't need further atomicity for the boolean itself.

**Q: What breaks without volatile?**
**A:** Threads might cache the `running = true` value locally and continue performing operations even after another thread has set it to `false` (the "visibility problem").

## Phase 8 — Background Cleanup
**Q: Why iteration + modification is dangerous?**
**A:** Modifying a standard collection while iterating over it with a for-each loop throws `ConcurrentModificationException`.

**Q: How did you avoid ConcurrentModificationException?**
**A:** By using `ConcurrentHashMap.entrySet().removeIf(...)` or an `Iterator`, which are designed to handle concurrent removals safely.
