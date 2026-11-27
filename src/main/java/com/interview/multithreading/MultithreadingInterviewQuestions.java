package com.interview.multithreading;

import static com.interview.util.Printer.*;

/**
 * Multithreading / concurrency theory questions (with pointers to demo classes).
 */
public class MultithreadingInterviewQuestions {

    public static void main(String[] args) {
        title("Multithreading - Theory Interview Questions");

        qa("Process vs Thread?",
                "Process: independent program with its own memory space. Thread: lightweight unit of execution\n"
                        + "inside a process; threads share heap but each has its own stack and program counter.");
        qa("What is context switching?", "The CPU saving one thread's state and restoring another's - costly overhead.");
        qa("Concurrency vs parallelism?",
                "Concurrency: dealing with many tasks at once (interleaving). Parallelism: executing at the same instant\n"
                        + "on multiple cores.");
        qa("What is thread-safety? How do you achieve it?",
                "Correct behaviour under concurrent access. Use immutability, confinement (local vars/ThreadLocal),\n"
                        + "synchronization/locks, atomic variables, concurrent collections, stateless design.");
        qa("What is the happens-before relationship?",
                "A guarantee that memory writes by one action are visible to another: unlock -> lock of same monitor,\n"
                        + "volatile write -> read, thread start, thread join, executor submit -> task run.");
        qa("What is a monitor?",
                "Every object has an intrinsic lock + wait set. synchronized acquires the monitor; wait/notify use its wait set.");
        qa("Why is Thread.stop() deprecated?",
                "It releases all locks abruptly, leaving objects in inconsistent state. Use interruption / a volatile flag.");
        qa("What is an UncaughtExceptionHandler?",
                "Callback invoked when a thread dies from an uncaught exception; set per thread or default for all.");
        Thread t = new Thread(() -> { throw new IllegalStateException("boom"); });
        t.setUncaughtExceptionHandler((th, ex) -> line("handler caught: " + ex.getMessage()));
        t.start();
        try { t.join(); } catch (InterruptedException ignored) { }

        qa("What is a thread dump and how to take one?",
                "Snapshot of all threads' stack traces and lock states: jstack <pid>, jcmd <pid> Thread.print, kill -3.");
        qa("What is starvation and how to avoid it?",
                "A thread never gets resources: use fair locks, avoid long lock holding, avoid priority reliance.");
        qa("What is the difference between Callable/Future and CompletableFuture?",
                "See java8/CompletableFutureDemo - CompletableFuture is non-blocking and composable.");
        qa("What are virtual threads?",
                "Java 21 lightweight threads managed by the JVM, mounted on a few carrier threads. Millions possible;\n"
                        + "ideal for blocking I/O. See modernjava/VirtualThreadsDemo.");
        qa("Where to read more in this project?",
                "ThreadBasics, SynchronizationDemo, VolatileAndAtomic, ProducerConsumer, ExecutorServiceDemo,\n"
                        + "LocksDemo, DeadlockDemo, ConcurrencyUtilities, ThreadLocalAndForkJoin, ThreadCodingProblems,\n"
                        + "collections/ConcurrentCollectionsDemo.");
    }
}
