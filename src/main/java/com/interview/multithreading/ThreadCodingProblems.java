package com.interview.multithreading;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

import static com.interview.util.Printer.*;

/**
 * Multithreading coding questions:
 *  1. Print odd/even numbers alternately with two threads (wait/notify)
 *  2. Print sequence 1..N using three threads in round robin (T1:1, T2:2, T3:3, T1:4 ...)
 *  3. Print "ping pong" alternately using Semaphores
 *  4. Thread-safe counter / why i++ fails (see SynchronizationDemo)
 */
public class ThreadCodingProblems {

    // ---------- 1. Odd / Even ----------
    static class OddEvenPrinter {
        private int number = 1;
        private final int max;

        OddEvenPrinter(int max) { this.max = max; }

        synchronized void print(boolean printEven) {
            while (number <= max) {
                while ((number % 2 == 0) != printEven && number <= max) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (number <= max) {
                    System.out.print(Thread.currentThread().getName() + ":" + number + " ");
                    number++;
                    notifyAll();
                }
            }
        }
    }

    // ---------- 2. Round robin with N threads ----------
    static class SequencePrinter {
        private final int threads, max;
        private final AtomicInteger current = new AtomicInteger(1);
        private final Object lock = new Object();

        SequencePrinter(int threads, int max) { this.threads = threads; this.max = max; }

        void run(int threadIndex) {             // threadIndex 0..threads-1
            synchronized (lock) {
                while (current.get() <= max) {
                    if ((current.get() - 1) % threads == threadIndex) {
                        System.out.print("T" + (threadIndex + 1) + ":" + current.getAndIncrement() + " ");
                        lock.notifyAll();
                    } else {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
                lock.notifyAll();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        title("Multithreading Coding Problems");

        section("1. Print odd and even numbers alternately using two threads");
        OddEvenPrinter oe = new OddEvenPrinter(10);
        Thread odd = new Thread(() -> oe.print(false), "Odd");
        Thread even = new Thread(() -> oe.print(true), "Even");
        System.out.print("  ");
        odd.start();
        even.start();
        odd.join();
        even.join();
        System.out.println();

        section("2. Print 1..12 with three threads in sequence");
        SequencePrinter sp = new SequencePrinter(3, 12);
        Thread[] ts = new Thread[3];
        System.out.print("  ");
        for (int i = 0; i < 3; i++) {
            int idx = i;
            ts[i] = new Thread(() -> sp.run(idx));
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        System.out.println();

        section("3. Ping-pong with two Semaphores");
        Semaphore pingTurn = new Semaphore(1), pongTurn = new Semaphore(0);
        StringBuilder out = new StringBuilder();
        Thread ping = new Thread(() -> {
            for (int i = 0; i < 4; i++) {
                pingTurn.acquireUninterruptibly();
                out.append("ping ");
                pongTurn.release();
            }
        });
        Thread pong = new Thread(() -> {
            for (int i = 0; i < 4; i++) {
                pongTurn.acquireUninterruptibly();
                out.append("pong ");
                pingTurn.release();
            }
        });
        ping.start();
        pong.start();
        ping.join();
        pong.join();
        line(out.toString().trim());

        section("Interview tips for these problems");
        qa("Key ideas?",
                "Shared state guarded by ONE lock, wait() in a while loop on the turn condition, notifyAll() after\n"
                        + "changing state, and a termination condition so threads exit (no hang).\n"
                        + "Alternatives: Semaphores per turn, ReentrantLock + Conditions, or SynchronousQueue.");
    }
}
