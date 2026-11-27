package com.interview.multithreading;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.StampedLock;

import static com.interview.util.Printer.*;

/**
 * Topic: ReentrantLock (tryLock, fairness, lockInterruptibly), Condition, ReadWriteLock, StampedLock.
 */
public class LocksDemo {

    static class Account {
        private final Lock lock = new ReentrantLock(true);   // fair lock: FIFO order
        private int balance = 100;

        boolean withdraw(int amount) {
            lock.lock();
            try {                                             // ALWAYS unlock in finally
                if (balance >= amount) {
                    balance -= amount;
                    return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }
    }

    static class Cache {
        private final Map<String, String> map = new HashMap<>();
        private final ReadWriteLock rw = new ReentrantReadWriteLock();

        String get(String k) {
            rw.readLock().lock();                             // many readers at once
            try { return map.get(k); } finally { rw.readLock().unlock(); }
        }

        void put(String k, String v) {
            rw.writeLock().lock();                            // exclusive
            try { map.put(k, v); } finally { rw.writeLock().unlock(); }
        }
    }

    static class Point {
        private double x, y;
        private final StampedLock sl = new StampedLock();

        void move(double dx, double dy) {
            long stamp = sl.writeLock();
            try { x += dx; y += dy; } finally { sl.unlockWrite(stamp); }
        }

        double distanceFromOrigin() {
            long stamp = sl.tryOptimisticRead();              // no locking at all
            double cx = x, cy = y;
            if (!sl.validate(stamp)) {                        // a write happened - fall back to read lock
                stamp = sl.readLock();
                try { cx = x; cy = y; } finally { sl.unlockRead(stamp); }
            }
            return Math.sqrt(cx * cx + cy * cy);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        title("Locks (java.util.concurrent.locks)");

        section("ReentrantLock basic usage");
        Account acc = new Account();
        show("withdraw 60", acc.withdraw(60));
        show("withdraw 60 again", acc.withdraw(60));

        section("tryLock with timeout (avoid waiting forever)");
        ReentrantLock lock = new ReentrantLock();
        Thread holder = new Thread(() -> {
            lock.lock();
            try { sleep(300); } finally { lock.unlock(); }
        });
        holder.start();
        sleep(50);
        boolean got = lock.tryLock(100, TimeUnit.MILLISECONDS);
        show("tryLock(100ms) while another thread holds it", got);
        show("isLocked / hold count", lock.isLocked() + " / " + lock.getHoldCount());
        if (got) lock.unlock();
        holder.join();

        section("Condition (await / signal) - multiple wait-sets per lock");
        ReentrantLock l = new ReentrantLock();
        Condition ready = l.newCondition();
        boolean[] flag = {false};
        Thread waiter = new Thread(() -> {
            l.lock();
            try {
                while (!flag[0]) ready.await();
                line("waiter woke up after signal");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally { l.unlock(); }
        });
        waiter.start();
        sleep(50);
        l.lock();
        try { flag[0] = true; ready.signal(); } finally { l.unlock(); }
        waiter.join();

        section("ReadWriteLock");
        Cache cache = new Cache();
        cache.put("lang", "Java");
        show("cache.get(lang)", cache.get("lang"));

        section("StampedLock optimistic read (Java 8)");
        Point p = new Point();
        p.move(3, 4);
        show("distance", p.distanceFromOrigin());

        section("Interview questions");
        qa("synchronized vs ReentrantLock?",
                "ReentrantLock adds: tryLock (with timeout), lockInterruptibly, fairness option, multiple Conditions,\n"
                        + "query methods (isLocked, getQueueLength). But must be unlocked manually in finally.\n"
                        + "synchronized is simpler, auto-released, and JVM-optimised. Both are reentrant.");
        qa("What is a fair lock?",
                "Grants the lock to the longest-waiting thread (FIFO). Prevents starvation but lowers throughput.");
        qa("What is ReadWriteLock good for?",
                "Read-heavy data: many concurrent readers OR one writer. Write lock can be downgraded to read lock.");
        qa("What is StampedLock?",
                "Java 8 lock with optimistic reads (no locking, validate later). Not reentrant, no Conditions.");
        qa("Condition vs wait/notify?",
                "Condition is the Lock equivalent: await/signal/signalAll, and one lock can have several conditions\n"
                        + "(notFull, notEmpty) so you can wake exactly the right group of threads.");
    }
}
