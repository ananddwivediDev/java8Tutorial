package com.interview.multithreading;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.LongStream;

import static com.interview.util.Printer.*;

/**
 * Topic: ThreadLocal (per-thread state, memory leak in pools) and Fork/Join framework (divide and conquer).
 */
public class ThreadLocalAndForkJoin {

    // SimpleDateFormat is not thread-safe -> give each thread its own copy
    private static final ThreadLocal<SimpleDateFormat> FORMATTER =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    // typical use: request context / user id per request thread
    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    /** Sum of a range using fork/join. */
    static class SumTask extends RecursiveTask<Long> {
        private static final int THRESHOLD = 10_000;
        private final long from, to;

        SumTask(long from, long to) { this.from = from; this.to = to; }

        @Override
        protected Long compute() {
            if (to - from <= THRESHOLD) {                 // small enough: compute directly
                long sum = 0;
                for (long i = from; i <= to; i++) sum += i;
                return sum;
            }
            long mid = (from + to) / 2;
            SumTask left = new SumTask(from, mid);
            SumTask right = new SumTask(mid + 1, to);
            left.fork();                                  // run left asynchronously
            long rightResult = right.compute();           // compute right in this thread
            return left.join() + rightResult;             // wait for left
        }
    }

    public static void main(String[] args) throws InterruptedException {
        title("ThreadLocal & Fork/Join");

        section("ThreadLocal - each thread sees its own value");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (String user : new String[]{"asha", "ravi", "kiran"}) {
            pool.submit(() -> {
                CURRENT_USER.set(user);
                try {
                    sleep(30);
                    line(Thread.currentThread().getName() + " -> user=" + CURRENT_USER.get()
                            + ", date=" + FORMATTER.get().format(new Date(0)));
                } finally {
                    CURRENT_USER.remove();                // IMPORTANT in thread pools
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        show("main thread's value", CURRENT_USER.get());

        section("InheritableThreadLocal - child threads inherit the value");
        InheritableThreadLocal<String> traceId = new InheritableThreadLocal<>();
        traceId.set("trace-123");
        Thread child = new Thread(() -> line("child sees traceId = " + traceId.get()));
        child.start();
        child.join();

        section("Fork/Join: sum 1..10,000,000");
        ForkJoinPool fj = ForkJoinPool.commonPool();
        long result = fj.invoke(new SumTask(1, 10_000_000));
        show("fork/join sum", result);
        show("formula n(n+1)/2", 10_000_000L * 10_000_001L / 2);
        show("parallel stream (also uses ForkJoinPool)", LongStream.rangeClosed(1, 10_000_000).parallel().sum());

        section("Interview questions");
        qa("What is ThreadLocal?",
                "Provides a separate copy of a variable for each thread (stored in the Thread's ThreadLocalMap).\n"
                        + "Used for non-thread-safe objects (SimpleDateFormat), user/transaction context (Spring, MDC logging).");
        qa("Why can ThreadLocal cause memory leaks?",
                "Pool threads live forever, so values set and never removed stay reachable (and leak to the next task).\n"
                        + "Always call remove() in finally. Keys are weak references but values are strong.");
        qa("What is the Fork/Join framework?",
                "Java 7 framework for divide-and-conquer parallelism: RecursiveTask (returns value) / RecursiveAction\n"
                        + "(no value), fork() to split, join() to combine, executed by ForkJoinPool.");
        qa("What is work stealing?",
                "Each worker has its own deque; idle workers steal tasks from the tail of busy workers' deques,\n"
                        + "keeping all cores busy with little contention.");
        qa("ThreadLocal with virtual threads?",
                "Works, but millions of virtual threads x per-thread copies can waste memory; Java 21 previews\n"
                        + "ScopedValue as a lighter immutable alternative.");
    }
}
