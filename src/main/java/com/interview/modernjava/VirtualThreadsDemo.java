package com.interview.modernjava;

import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.interview.util.Printer.*;

/**
 * Topic: virtual threads (Java 21, Project Loom).
 *
 * The project compiles on Java 17, where virtual threads don't exist. So this demo:
 *  - always runs the platform-thread baseline,
 *  - and, if it is RUNNING on Java 21+, calls Executors.newVirtualThreadPerTaskExecutor() via reflection.
 *
 * Java 21 code (for reference):
 * <pre>
 *   Thread.ofVirtual().name("v1").start(() -> ...);
 *   Thread.startVirtualThread(() -> ...);
 *   try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
 *       IntStream.range(0, 10_000).forEach(i -> ex.submit(() -> { Thread.sleep(100); return i; }));
 *   }
 * </pre>
 */
public class VirtualThreadsDemo {

    public static void main(String[] args) throws Exception {
        title("Virtual Threads (Java 21)");
        int javaVersion = Runtime.version().feature();
        show("running on Java", javaVersion);

        section("Baseline: fixed platform pool of 20 threads, 200 tasks x 100ms sleep");
        ExecutorService pool = Executors.newFixedThreadPool(20);
        show("time", timeTasks(pool, 200) + " ms (200 / 20 threads * 100ms = ~1000ms)");

        section("Virtual threads: 10,000 tasks x 100ms sleep");
        if (javaVersion >= 21) {
            Method factory = Executors.class.getMethod("newVirtualThreadPerTaskExecutor");
            ExecutorService virtual = (ExecutorService) factory.invoke(null);
            show("time", timeTasks(virtual, 10_000) + " ms (a pool of 100 platform threads would need ~10s)");
        } else {
            line("Skipped: virtual threads need Java 21+ at runtime. On Java 21 this runs 10,000 blocking");
            line("tasks in a few hundred ms, because each blocked virtual thread unmounts from its carrier thread.");
        }

        section("Interview questions");
        qa("What are virtual threads?",
                "Lightweight threads (JEP 444, final in Java 21) scheduled by the JVM onto a small pool of carrier\n"
                        + "(platform) threads (a ForkJoinPool). They cost ~KBs, so you can have millions.");
        qa("How do they help?",
                "When a virtual thread blocks on I/O/sleep/locks, it is unmounted and the carrier runs another one.\n"
                        + "Lets simple blocking 'thread-per-request' code scale like async/reactive code.");
        qa("When NOT to use virtual threads?",
                "CPU-bound work (no benefit - limited by cores). Don't pool them (create one per task).\n"
                        + "Avoid heavy ThreadLocal use.");
        qa("What is pinning?",
                "A virtual thread can't unmount while inside a synchronized block or native call, blocking its carrier.\n"
                        + "Prefer ReentrantLock around blocking I/O (fixed for synchronized in Java 24).");
        qa("Platform vs virtual thread?",
                "Platform: 1:1 wrapper over OS thread, ~1MB stack, expensive, pooled.\n"
                        + "Virtual: M:N on carriers, stack on heap, cheap, created per task, always daemon.");
        qa("What is structured concurrency?",
                "Preview API (StructuredTaskScope) treating a group of related subtasks as one unit: if one fails,\n"
                        + "others are cancelled; scope waits for all - no thread leaks.");
    }

    static long timeTasks(ExecutorService executor, int tasks) throws InterruptedException {
        AtomicInteger done = new AtomicInteger();
        long start = System.currentTimeMillis();
        for (int i = 0; i < tasks; i++) {
            executor.submit(() -> {
                Thread.sleep(100);
                return done.incrementAndGet();
            });
        }
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        return System.currentTimeMillis() - start;
    }
}
