package com.interview.multithreading;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import static com.interview.util.Printer.*;

/**
 * Topic: creating a deadlock, detecting it with ThreadMXBean, and the two classic fixes
 * (lock ordering, tryLock with timeout). The demo breaks the deadlock so the program continues.
 */
public class DeadlockDemo {

    public static void main(String[] args) throws InterruptedException {
        title("Deadlock: create, detect, fix");

        section("1. Creating a deadlock (opposite lock order)");
        ReentrantLock lockA = new ReentrantLock();
        ReentrantLock lockB = new ReentrantLock();
        Thread t1 = new Thread(() -> lockBoth(lockA, lockB, "T1"), "T1");
        Thread t2 = new Thread(() -> lockBoth(lockB, lockA, "T2"), "T2");
        t1.start();
        t2.start();
        sleep(300);

        section("2. Detecting it with ThreadMXBean (like jstack would)");
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] ids = mx.findDeadlockedThreads();
        if (ids != null) {
            for (ThreadInfo info : mx.getThreadInfo(ids)) {
                line(info.getThreadName() + " is waiting for lock owned by " + info.getLockOwnerName());
            }
        } else {
            line("no deadlock detected (timing) - try running again");
        }
        t1.interrupt();          // lockInterruptibly lets us break out
        t2.interrupt();
        t1.join();
        t2.join();
        line("deadlocked threads interrupted and released");

        section("3a. Fix: always acquire locks in the same global order");
        Thread f1 = new Thread(() -> orderedLock(lockA, lockB, "F1"));
        Thread f2 = new Thread(() -> orderedLock(lockA, lockB, "F2"));   // same order as F1
        f1.start(); f2.start(); f1.join(); f2.join();

        section("3b. Fix: tryLock with timeout and back-off");
        Thread g1 = new Thread(() -> tryLockBoth(lockA, lockB, "G1"));
        Thread g2 = new Thread(() -> tryLockBoth(lockB, lockA, "G2"));
        g1.start(); g2.start(); g1.join(); g2.join();

        section("Interview questions");
        qa("What is a deadlock?",
                "Two or more threads wait forever for locks held by each other.");
        qa("What are the 4 Coffman conditions for deadlock?",
                "Mutual exclusion, hold and wait, no preemption, circular wait. Break any one to prevent it.");
        qa("How to prevent deadlocks?",
                "Consistent lock ordering (e.g. by account id), tryLock with timeout, lock fewer things / shorter time,\n"
                        + "avoid nested locks and calling alien methods while holding a lock, use higher-level concurrency utils.");
        qa("How to detect a deadlock in production?",
                "Thread dump: jstack <pid>, jcmd <pid> Thread.print, VisualVM/JMC - shows 'Found one Java-level deadlock'.\n"
                        + "Programmatically: ThreadMXBean.findDeadlockedThreads().");
        qa("Deadlock vs livelock vs starvation?",
                "Deadlock: blocked forever. Livelock: threads keep reacting to each other and make no progress\n"
                        + "(both politely back off forever). Starvation: a thread never gets CPU/lock (e.g. unfair locks, priorities).");
    }

    static void lockBoth(ReentrantLock first, ReentrantLock second, String name) {
        try {
            first.lockInterruptibly();
            try {
                sleep(100);                       // make the deadlock certain
                second.lockInterruptibly();
                second.unlock();
            } finally {
                first.unlock();
            }
        } catch (InterruptedException e) {
            // interrupted while waiting - exit
        }
    }

    static void orderedLock(ReentrantLock a, ReentrantLock b, String name) {
        a.lock();
        try {
            b.lock();
            try { line(name + " got both locks in global order"); } finally { b.unlock(); }
        } finally {
            a.unlock();
        }
    }

    static void tryLockBoth(ReentrantLock first, ReentrantLock second, String name) {
        for (int attempt = 1; attempt <= 10; attempt++) {
            try {
                if (first.tryLock(50, TimeUnit.MILLISECONDS)) {
                    try {
                        if (second.tryLock(50, TimeUnit.MILLISECONDS)) {
                            try {
                                line(name + " got both locks on attempt " + attempt);
                                return;
                            } finally { second.unlock(); }
                        }
                    } finally { first.unlock(); }
                }
                Thread.sleep((long) (Math.random() * 50));   // random back-off avoids livelock
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        line(name + " gave up");
    }
}
