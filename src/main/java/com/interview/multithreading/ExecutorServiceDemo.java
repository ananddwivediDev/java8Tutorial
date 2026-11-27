package com.interview.multithreading;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import static com.interview.util.Printer.*;

/**
 * Topic: Executor framework, thread pool types, Future, invokeAll/invokeAny, scheduling,
 * ThreadPoolExecutor parameters, rejection policies, graceful shutdown.
 */
public class ExecutorServiceDemo {

    public static void main(String[] args) throws Exception {
        title("Executor Framework & Thread Pools");

        section("Fixed thread pool + submit(Callable) -> Future");
        ExecutorService fixed = Executors.newFixedThreadPool(3);
        Future<Integer> f = fixed.submit(() -> {
            sleep(100);
            return 42;
        });
        show("isDone (immediately)", f.isDone());
        show("get()", f.get());
        Future<?> slow = fixed.submit(() -> sleep(2_000));
        try {
            slow.get(100, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            show("get(timeout)", "TimeoutException -> cancel: " + slow.cancel(true));
        }
        Future<Integer> failing = fixed.submit(() -> 1 / 0);
        try {
            failing.get();
        } catch (ExecutionException e) {
            show("exception inside task", "ExecutionException caused by " + e.getCause().getClass().getSimpleName());
        }

        section("invokeAll / invokeAny");
        List<Callable<String>> jobs = List.of(
                () -> { sleep(150); return "job-A"; },
                () -> { sleep(50); return "job-B"; },
                () -> { sleep(100); return "job-C"; });
        StringBuilder sb = new StringBuilder();
        for (Future<String> r : fixed.invokeAll(jobs)) sb.append(r.get()).append(' ');
        show("invokeAll (all, in submission order)", sb.toString().trim());
        show("invokeAny (fastest successful)", fixed.invokeAny(jobs));
        shutdownGracefully(fixed);

        section("ScheduledExecutorService");
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        AtomicInteger ticks = new AtomicInteger();
        ScheduledFuture<?> ticker = scheduler.scheduleAtFixedRate(
                () -> line("tick " + ticks.incrementAndGet()), 0, 50, TimeUnit.MILLISECONDS);
        ScheduledFuture<String> delayed = scheduler.schedule(() -> "ran after 120ms delay", 120, TimeUnit.MILLISECONDS);
        show("delayed", delayed.get());
        ticker.cancel(false);
        shutdownGracefully(scheduler);

        section("Custom ThreadPoolExecutor + rejection policy");
        ThreadPoolExecutor custom = new ThreadPoolExecutor(
                1,                                   // corePoolSize
                2,                                   // maximumPoolSize
                30, TimeUnit.SECONDS,                // keepAliveTime for extra threads
                new ArrayBlockingQueue<>(1),         // work queue (bounded!)
                r -> new Thread(r, "custom-worker"), // ThreadFactory
                new ThreadPoolExecutor.AbortPolicy());   // rejection handler
        int rejected = 0;
        for (int i = 0; i < 5; i++) {
            try {
                custom.execute(() -> sleep(200));
            } catch (RejectedExecutionException e) {
                rejected++;
            }
        }
        show("submitted 5, capacity = 2 threads + 1 queue slot -> rejected", rejected);
        show("pool size / queue size", custom.getPoolSize() + " / " + custom.getQueue().size());
        shutdownGracefully(custom);

        section("Other pool types");
        line("newCachedThreadPool()      - unbounded threads, 60s idle timeout: short bursty tasks");
        line("newSingleThreadExecutor()  - one thread, tasks run sequentially in order");
        line("newWorkStealingPool()      - ForkJoinPool with work stealing");
        line("newVirtualThreadPerTaskExecutor() - Java 21, one virtual thread per task");
        ExecutorService single = Executors.newSingleThreadExecutor();
        single.submit(() -> line("single thread executor ran a task"));
        shutdownGracefully(single);   // Java 19+ ExecutorService is AutoCloseable (try-with-resources)

        section("Interview questions");
        qa("Why use a thread pool instead of new Thread()?",
                "Thread creation is expensive; pools reuse threads, bound concurrency (avoid OOM), queue work,\n"
                        + "and provide lifecycle management, Futures and scheduling.");
        qa("Explain ThreadPoolExecutor parameters and the order tasks are handled.",
                "1. If running threads < corePoolSize -> start a new thread.\n"
                        + "2. Else put in the workQueue.\n"
                        + "3. If queue is full and threads < maximumPoolSize -> start extra thread.\n"
                        + "4. Else reject via RejectedExecutionHandler. Extra threads die after keepAliveTime idle.");
        qa("What rejection policies exist?",
                "AbortPolicy (throw, default), CallerRunsPolicy (caller thread runs it - back pressure),\n"
                        + "DiscardPolicy (silently drop), DiscardOldestPolicy (drop oldest queued, retry).");
        qa("submit() vs execute()?",
                "execute(Runnable) returns void and exceptions go to the UncaughtExceptionHandler.\n"
                        + "submit() returns a Future; exceptions are captured and rethrown from get() as ExecutionException.");
        qa("shutdown() vs shutdownNow()?",
                "shutdown: no new tasks, finishes queued ones. shutdownNow: interrupts running tasks and returns\n"
                        + "the queued ones. Follow with awaitTermination().");
        qa("Why can Executors.newFixedThreadPool be dangerous in production?",
                "It uses an unbounded LinkedBlockingQueue - tasks can pile up until OutOfMemoryError.\n"
                        + "newCachedThreadPool can create unbounded threads. Prefer explicit ThreadPoolExecutor.");
        qa("How do you size a thread pool?",
                "CPU bound: ~number of cores (+1). I/O bound: cores * (1 + wait time / compute time). Measure!");
        qa("scheduleAtFixedRate vs scheduleWithFixedDelay?",
                "FixedRate: start times are period apart. FixedDelay: delay measured from end of previous run.");
    }

    static void shutdownGracefully(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(3, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
    }
}
