package com.interview.multithreading;

import static com.interview.util.Printer.*;

/**
 * Topic: race condition, synchronized method/block/static, object vs class lock, reentrancy.
 */
public class SynchronizationDemo {

    static class Counter {
        private int unsafeCount = 0;
        private int syncCount = 0;
        private int blockCount = 0;
        private static int staticCount = 0;
        private final Object lock = new Object();

        void unsafeIncrement() { unsafeCount++; }            // read-modify-write: NOT atomic

        synchronized void syncIncrement() { syncCount++; }   // lock = this

        void blockIncrement() {
            // ... non-critical code can run in parallel here ...
            synchronized (lock) {                             // lock = private object (preferred)
                blockCount++;
            }
        }

        static synchronized void staticIncrement() { staticCount++; }   // lock = Counter.class
    }

    static class Reentrant {
        synchronized void outer() {
            line("outer() holds the lock, calling inner()");
            inner();                                          // same thread re-acquires: no deadlock
        }

        synchronized void inner() { line("inner() re-entered the same lock"); }
    }

    public static void main(String[] args) throws InterruptedException {
        title("Synchronization");

        section("Race condition vs synchronized (4 threads x 50,000 increments)");
        Counter c = new Counter();
        Thread[] threads = new Thread[4];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 50_000; j++) {
                    c.unsafeIncrement();
                    c.syncIncrement();
                    c.blockIncrement();
                    Counter.staticIncrement();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        show("expected", 200_000);
        show("unsafe count (lost updates)", c.unsafeCount);
        show("synchronized method", c.syncCount);
        show("synchronized block", c.blockCount);
        show("static synchronized", Counter.staticCount);

        section("Reentrancy");
        new Reentrant().outer();

        section("Interview questions");
        qa("What is a race condition?",
                "When the result depends on thread interleaving, e.g. count++ is read, add, write - two threads can\n"
                        + "read the same value and one update is lost.");
        qa("synchronized method vs synchronized block?",
                "Method locks 'this' (or Class for static) for the entire method.\n"
                        + "Block locks any chosen object for only the critical section - finer grained, better performance,\n"
                        + "and a private lock object can't be locked by outside code.");
        qa("Object level lock vs class level lock?",
                "Object lock (synchronized instance method / synchronized(this)): one per instance.\n"
                        + "Class lock (static synchronized / synchronized(X.class)): one per class; independent of object locks.");
        qa("Can two threads call two different synchronized methods of the same object simultaneously?",
                "No - both need the same object monitor. A static synchronized and an instance synchronized method CAN\n"
                        + "run concurrently (different locks).");
        qa("What is reentrancy?",
                "A thread holding a lock can acquire it again (counter increments). Prevents self-deadlock.");
        qa("What does synchronized guarantee?",
                "Mutual exclusion AND visibility (happens-before): changes made before releasing a lock are visible\n"
                        + "to the next thread acquiring it.");
        qa("Can we synchronize on a String literal or Integer?",
                "Bad idea: literals are interned/cached and shared JVM-wide, so unrelated code may lock the same object.");
        qa("Can a constructor be synchronized?", "No - compile error; the object isn't visible to other threads yet.");
    }
}
