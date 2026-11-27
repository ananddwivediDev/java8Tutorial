package com.interview.multithreading;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import static com.interview.util.Printer.*;

/**
 * Topic: creating threads (Thread, Runnable, Callable, lambda), start vs run, thread states,
 * join, sleep, daemon threads, priority, interrupt.
 */
public class ThreadBasics {

    static class MyThread extends Thread {
        MyThread(String name) { super(name); }

        @Override
        public void run() { line("1. extends Thread -> running in " + getName()); }
    }

    static class MyRunnable implements Runnable {
        @Override
        public void run() { line("2. implements Runnable -> " + Thread.currentThread().getName()); }
    }

    public static void main(String[] args) throws Exception {
        title("Thread Basics");

        section("Ways to create a thread");
        Thread t1 = new MyThread("thread-A");
        Thread t2 = new Thread(new MyRunnable(), "thread-B");
        Thread t3 = new Thread(() -> line("3. lambda Runnable -> " + Thread.currentThread().getName()), "thread-C");
        Callable<Integer> task = () -> 6 * 7;
        FutureTask<Integer> future = new FutureTask<>(task);
        Thread t4 = new Thread(future, "thread-D");
        // 5. ExecutorService (see ExecutorServiceDemo); Java 21 also adds Thread.ofPlatform()/ofVirtual() builders
        for (Thread t : new Thread[]{t1, t2, t3, t4}) {
            t.start();
            t.join();                       // wait so output stays ordered
        }
        show("4. Callable via FutureTask result", future.get());

        section("start() vs run()");
        Thread r = new Thread(() -> line("executing in: " + Thread.currentThread().getName()), "worker");
        r.run();                            // plain method call on CURRENT thread
        r.start();                          // new thread
        r.join();
        try {
            r.start();                      // a thread can be started only once
        } catch (IllegalThreadStateException e) {
            show("start() twice", "IllegalThreadStateException");
        }

        section("Thread states");
        Object lock = new Object();
        Thread stateThread = new Thread(() -> {
            synchronized (lock) {
                try {
                    lock.wait(200);         // TIMED_WAITING
                } catch (InterruptedException ignored) { }
            }
        });
        show("after new", stateThread.getState());
        stateThread.start();
        sleep(50);
        show("while waiting", stateThread.getState());
        stateThread.join();
        show("after finish", stateThread.getState());
        line("All states: NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED");

        section("Blocked state");
        Thread holder = new Thread(() -> { synchronized (lock) { sleep(200); } });
        Thread blocked = new Thread(() -> { synchronized (lock) { } });
        holder.start();
        sleep(30);
        blocked.start();
        sleep(30);
        show("thread waiting for monitor", blocked.getState());
        holder.join();
        blocked.join();

        section("Interrupting a sleeping thread");
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                line("sleeper interrupted! interrupted flag now = " + Thread.currentThread().isInterrupted());
            }
        });
        sleeper.start();
        sleep(50);
        sleeper.interrupt();
        sleeper.join();

        section("Daemon threads");
        Thread daemon = new Thread(() -> { while (true) sleep(1000); });
        daemon.setDaemon(true);              // must be set before start()
        daemon.start();
        show("isDaemon", daemon.isDaemon() + " (JVM won't wait for it)");
        show("main thread priority", Thread.currentThread().getPriority() + " (1..10, default 5)");

        section("Interview questions");
        qa("Ways to create a thread?",
                "Extend Thread, implement Runnable, implement Callable (with FutureTask/ExecutorService),\n"
                        + "lambda, ExecutorService, CompletableFuture, Thread.ofPlatform()/ofVirtual() builders (Java 21).");
        qa("Thread vs Runnable - which is better?",
                "Runnable: class can still extend another class, separates task from thread, works with executors.\n"
                        + "Extending Thread wastes the single inheritance slot.");
        qa("Runnable vs Callable?", "Runnable.run() returns void, can't throw checked. Callable.call() returns a value and can throw.");
        qa("start() vs run()?", "start() creates a new thread which then calls run(). Calling run() directly runs on the current thread.");
        qa("Can we start a thread twice?", "No - IllegalThreadStateException.");
        qa("What is join()?", "Makes the current thread wait until the target thread dies (optionally with timeout).");
        qa("sleep() vs wait()?",
                "sleep: Thread static method, keeps locks, no need for synchronized.\n"
                        + "wait: Object method, RELEASES the monitor, must be in synchronized, woken by notify/notifyAll.");
        qa("What is a daemon thread?",
                "Background service thread (e.g. GC). The JVM exits when only daemon threads remain.");
        qa("How does interrupt() work?",
                "Sets the thread's interrupt flag. Blocking calls (sleep, wait, join) throw InterruptedException\n"
                        + "and clear the flag. Code should check isInterrupted() or restore the flag after catching.");
        qa("What is yield()?", "A hint to the scheduler that the current thread is willing to give up the CPU.");
    }
}
