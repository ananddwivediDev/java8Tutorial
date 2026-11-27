package com.interview.multithreading;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Exchanger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import static com.interview.util.Printer.*;

/**
 * Topic: synchronizers - CountDownLatch, CyclicBarrier, Semaphore, Phaser, Exchanger.
 */
public class ConcurrencyUtilities {

    public static void main(String[] args) throws Exception {
        title("Synchronizers: CountDownLatch, CyclicBarrier, Semaphore, Phaser, Exchanger");
        ExecutorService pool = Executors.newFixedThreadPool(4);

        section("CountDownLatch - main waits for 3 services to start");
        CountDownLatch latch = new CountDownLatch(3);
        for (String svc : new String[]{"DB", "Cache", "Auth"}) {
            pool.submit(() -> {
                sleep((long) (Math.random() * 100));
                line(svc + " ready");
                latch.countDown();
            });
        }
        latch.await(2, TimeUnit.SECONDS);
        line("all services up -> application started (latch count = " + latch.getCount() + ")");

        section("CyclicBarrier - 3 players wait for each other, twice (reusable)");
        CyclicBarrier barrier = new CyclicBarrier(3, () -> line(">>> all arrived, barrier action runs"));
        CountDownLatch done = new CountDownLatch(3);
        for (int i = 1; i <= 3; i++) {
            int id = i;
            pool.submit(() -> {
                try {
                    for (int round = 1; round <= 2; round++) {
                        sleep(id * 20L);
                        line("player " + id + " reached barrier, round " + round);
                        barrier.await();
                    }
                } catch (InterruptedException | BrokenBarrierException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        done.await(3, TimeUnit.SECONDS);

        section("Semaphore - only 2 of 4 threads can use the printer at once");
        Semaphore printers = new Semaphore(2);
        CountDownLatch printed = new CountDownLatch(4);
        for (int i = 1; i <= 4; i++) {
            int id = i;
            pool.submit(() -> {
                try {
                    printers.acquire();
                    try {
                        line("job " + id + " printing (free permits " + printers.availablePermits() + ")");
                        sleep(80);
                    } finally {
                        printers.release();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    printed.countDown();
                }
            });
        }
        printed.await(3, TimeUnit.SECONDS);

        section("Phaser - dynamic parties, multiple phases");
        Phaser phaser = new Phaser(1);       // register main
        for (int i = 1; i <= 2; i++) {
            phaser.register();
            int id = i;
            pool.submit(() -> {
                line("worker " + id + " phase " + phaser.getPhase());
                phaser.arriveAndAwaitAdvance();
                line("worker " + id + " phase " + phaser.getPhase());
                phaser.arriveAndDeregister();
            });
        }
        phaser.arriveAndAwaitAdvance();      // phase 0 -> 1
        phaser.arriveAndDeregister();
        sleep(100);

        section("Exchanger - two threads swap data");
        Exchanger<String> exchanger = new Exchanger<>();
        pool.submit(() -> {
            try {
                line("A received: " + exchanger.exchange("data from A"));
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        line("B received: " + exchanger.exchange("data from B", 1, TimeUnit.SECONDS));
        sleep(50);

        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        section("Interview questions");
        qa("CountDownLatch vs CyclicBarrier?",
                "CountDownLatch: one or more threads wait until count reaches zero; countDown by any thread;\n"
                        + "NOT reusable. CyclicBarrier: a fixed number of threads wait for EACH OTHER; reusable (cyclic);\n"
                        + "optional barrier action; broken if a thread is interrupted/times out.");
        qa("What is a Semaphore? Use cases?",
                "Maintains N permits; acquire() blocks when none are free. Limits concurrent access:\n"
                        + "connection pools, rate limiting. Semaphore(1) acts like a (non-reentrant) mutex.");
        qa("What is Phaser?", "Flexible reusable barrier (Java 7) where parties can register/deregister dynamically per phase.");
        qa("Real-world use of CountDownLatch?",
                "Wait for services to start, start N threads at the same time (latch of 1 as a starting gun),\n"
                        + "wait for parallel sub-tasks in tests.");
    }
}
