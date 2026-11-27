package com.interview.collections;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

import static com.interview.util.Printer.*;

/**
 * Topic: ConcurrentHashMap vs synchronizedMap vs HashMap under concurrency, atomic compound ops.
 */
public class ConcurrentCollectionsDemo {

    public static void main(String[] args) throws InterruptedException {
        title("Concurrent Collections");

        section("Lost updates: HashMap vs ConcurrentHashMap (10 threads x 1000 increments)");
        Map<String, Integer> unsafe = new HashMap<>();
        Map<String, Integer> chm = new ConcurrentHashMap<>();
        Map<String, Integer> sync = Collections.synchronizedMap(new HashMap<>());
        runConcurrently(() -> {
            for (int i = 0; i < 1000; i++) {
                unsafe.merge("count", 1, Integer::sum);   // not atomic on HashMap
                chm.merge("count", 1, Integer::sum);      // atomic on ConcurrentHashMap
                synchronized (sync) {                     // compound op needs external lock
                    sync.put("count", sync.getOrDefault("count", 0) + 1);
                }
            }
        });
        show("HashMap (expected 10000, may be wrong or corrupted)", unsafe.get("count"));
        show("ConcurrentHashMap", chm.get("count"));
        show("synchronizedMap with external lock", sync.get("count"));

        section("Check-then-act race and the atomic fix");
        Map<String, Integer> visits = new ConcurrentHashMap<>();
        // WRONG: if (!map.containsKey(k)) map.put(k, 1); else map.put(k, map.get(k) + 1);
        // RIGHT:
        visits.merge("home", 1, Integer::sum);
        visits.compute("home", (k, v) -> v == null ? 1 : v + 1);
        show("visits", visits);

        section("LongAdder - high contention counter");
        LongAdder adder = new LongAdder();
        runConcurrently(() -> {
            for (int i = 0; i < 1000; i++) adder.increment();
        });
        show("LongAdder sum", adder.sum());

        section("Other concurrent collections");
        ConcurrentSkipListMap<Integer, String> skip = new ConcurrentSkipListMap<>(Map.of(3, "c", 1, "a", 2, "b"));
        show("ConcurrentSkipListMap (sorted, concurrent TreeMap)", skip);
        ConcurrentLinkedQueue<String> clq = new ConcurrentLinkedQueue<>();
        clq.offer("lock-free");
        show("ConcurrentLinkedQueue", clq);

        section("ConcurrentHashMap bulk ops (Java 8)");
        ConcurrentHashMap<String, Integer> scores = new ConcurrentHashMap<>(Map.of("a", 10, "b", 20, "c", 30));
        show("reduceValues(sum)", scores.reduceValues(1, Integer::sum));
        show("search(value > 15)", scores.search(1, (k, v) -> v > 15 ? k : null) != null);
        show("mappingCount", scores.mappingCount());

        section("Interview questions");
        qa("How does ConcurrentHashMap work internally?",
                "Java 7: Segment array (16 segments = 16 locks, ReentrantLock each).\n"
                        + "Java 8+: no segments; Node[] like HashMap. Empty bucket insert uses CAS; otherwise\n"
                        + "synchronized on the bucket's first node only. Reads are lock-free (volatile reads).\n"
                        + "Buckets treeify like HashMap. size() uses CounterCells (like LongAdder).");
        qa("ConcurrentHashMap vs Collections.synchronizedMap?",
                "synchronizedMap locks the whole map for every op and iteration needs manual synchronization.\n"
                        + "CHM locks per bucket, allows concurrent reads/writes, weakly consistent iterators,\n"
                        + "atomic compute/merge/putIfAbsent.");
        qa("Is ConcurrentHashMap fully thread-safe for compound operations?",
                "Individual methods are atomic, but get-then-put sequences are not. Use compute/merge/putIfAbsent.");
        qa("What is the concurrency level parameter?",
                "Java 7: number of segments. Java 8+: only a sizing hint kept for compatibility.");
        qa("AtomicLong vs LongAdder?",
                "LongAdder spreads updates over cells to reduce contention: much faster under heavy writes,\n"
                        + "but sum() is not an atomic snapshot. AtomicLong is better for low contention or CAS logic.");
    }

    static void runConcurrently(Runnable task) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        for (int i = 0; i < 10; i++) {
            pool.submit(() -> {
                try {
                    task.run();
                } catch (RuntimeException ignored) {
                    // HashMap may throw under races - that is the point of the demo
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);
    }
}
