package com.interview.java8;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.interview.util.Printer.*;

/**
 * Topic: CompletableFuture - async pipelines, thenApply/thenCompose/thenCombine, allOf/anyOf,
 * exception handling, custom executor, timeouts (Java 9).
 */
public class CompletableFutureDemo {

    static String fetchUser(int id) {
        sleep(100);
        return "User" + id;
    }

    static double fetchBalance(String user) {
        sleep(100);
        return user.length() * 1000.0;
    }

    public static void main(String[] args) throws Exception {
        title("CompletableFuture (Java 8)");
        ExecutorService pool = Executors.newFixedThreadPool(4);

        section("supplyAsync + thenApply + thenAccept");
        CompletableFuture<Void> pipeline = CompletableFuture
                .supplyAsync(() -> fetchUser(1), pool)
                .thenApply(String::toUpperCase)
                .thenAccept(u -> line("got " + u + " on " + Thread.currentThread().getName()));
        pipeline.join();

        section("thenCompose (flatMap: dependent async calls)");
        double balance = CompletableFuture.supplyAsync(() -> fetchUser(2), pool)
                .thenCompose(user -> CompletableFuture.supplyAsync(() -> fetchBalance(user), pool))
                .get(2, TimeUnit.SECONDS);
        show("balance", balance);

        section("thenCombine (two independent calls in parallel)");
        long start = System.currentTimeMillis();
        CompletableFuture<String> userF = CompletableFuture.supplyAsync(() -> fetchUser(3), pool);
        CompletableFuture<Double> rateF = CompletableFuture.supplyAsync(() -> { sleep(100); return 7.5; }, pool);
        String combined = userF.thenCombine(rateF, (u, r) -> u + " rate " + r).join();
        show("combined", combined);
        show("took ~100ms not 200ms", (System.currentTimeMillis() - start) + "ms");

        section("allOf / anyOf");
        List<CompletableFuture<String>> futures = List.of(1, 2, 3).stream()
                .map(i -> CompletableFuture.supplyAsync(() -> fetchUser(i), pool)).toList();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        show("allOf results", futures.stream().map(CompletableFuture::join).toList());
        Object fastest = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(() -> { sleep(300); return "slow"; }, pool),
                CompletableFuture.supplyAsync(() -> { sleep(50); return "fast"; }, pool)).join();
        show("anyOf", fastest);

        section("Exception handling: exceptionally, handle, whenComplete");
        String recovered = CompletableFuture.supplyAsync(() -> {
                    if (true) throw new IllegalStateException("service down");
                    return "ok";
                }, pool)
                .exceptionally(ex -> "fallback (" + ex.getCause().getMessage() + ")")
                .join();
        show("exceptionally", recovered);
        String handled = CompletableFuture.supplyAsync(() -> 10 / 0, pool)
                .handle((result, ex) -> ex != null ? "handled " + ex.getCause().getClass().getSimpleName() : "r=" + result)
                .join();
        show("handle", handled);
        CompletableFuture.supplyAsync(() -> "done", pool)
                .whenComplete((r, ex) -> line("whenComplete saw: " + r))
                .join();

        section("Timeouts (Java 9)");
        String timed = CompletableFuture.supplyAsync(() -> { sleep(500); return "too slow"; }, pool)
                .completeOnTimeout("timeout default", 100, TimeUnit.MILLISECONDS)
                .join();
        show("completeOnTimeout", timed);

        section("Manually completed future");
        CompletableFuture<String> manual = new CompletableFuture<>();
        pool.submit(() -> manual.complete("completed by another thread"));
        show("manual", manual.get(1, TimeUnit.SECONDS));

        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        section("Interview questions");
        qa("Future vs CompletableFuture?",
                "Future: only blocking get(), no chaining, no combining, no exception callbacks, can't complete manually.\n"
                        + "CompletableFuture: non-blocking callbacks (thenApply...), compose/combine, allOf/anyOf,\n"
                        + "exceptionally/handle, manual complete(), timeouts.");
        qa("thenApply vs thenCompose?",
                "thenApply: T -> R (like map). thenCompose: T -> CompletableFuture<R> (like flatMap) to avoid nesting.");
        qa("thenApply vs thenApplyAsync?",
                "thenApply runs in the thread completing the previous stage (or caller). Async variant submits to an\n"
                        + "executor (common pool by default or the one you pass).");
        qa("Which thread pool is used by default?",
                "ForkJoinPool.commonPool(). For blocking I/O pass a dedicated executor.");
        qa("join() vs get()?",
                "get() throws checked ExecutionException/InterruptedException. join() throws unchecked CompletionException.");
        qa("exceptionally vs handle vs whenComplete?",
                "exceptionally: only on failure, returns a recovery value. handle: always, can transform result or error.\n"
                        + "whenComplete: always, side effect only, doesn't change the result.");
    }
}
