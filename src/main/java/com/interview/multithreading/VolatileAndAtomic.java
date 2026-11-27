package com.interview.multithreading;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.interview.util.Printer.*;

/**
 * Topic: visibility problem, volatile, happens-before, why volatile isn't atomic, Atomic* and CAS.
 */
public class VolatileAndAtomic {

    private static volatile boolean running = true;   // without volatile the loop may never stop
    private static volatile int volatileCount = 0;
    private static final AtomicInteger atomicCount = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        title("volatile & Atomic Variables");

        section("volatile for a stop flag (visibility)");
        Thread worker = new Thread(() -> {
            long spins = 0;
            while (running) spins++;
            line("worker saw running=false and stopped");
        });
        worker.start();
        sleep(50);
        running = false;
        worker.join(1000);
        show("worker alive?", worker.isAlive());

        section("volatile is NOT atomic (4 threads x 20,000 count++)");
        Thread[] ts = new Thread[4];
        for (int i = 0; i < ts.length; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < 20_000; j++) {
                    volatileCount++;                 // still read-modify-write race
                    atomicCount.incrementAndGet();   // atomic CAS loop
                }
            });
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        show("expected", 80_000);
        show("volatile int", volatileCount);
        show("AtomicInteger", atomicCount.get());

        section("Atomic API");
        AtomicInteger ai = new AtomicInteger(10);
        show("getAndIncrement", ai.getAndIncrement() + " -> " + ai.get());
        show("addAndGet(5)", ai.addAndGet(5));
        show("compareAndSet(16, 100)", ai.compareAndSet(16, 100) + " -> " + ai.get());
        show("compareAndSet(16, 200) (fails)", ai.compareAndSet(16, 200) + " -> " + ai.get());
        show("updateAndGet(x*2)", ai.updateAndGet(x -> x * 2));
        show("accumulateAndGet(3, max)", ai.accumulateAndGet(3, Math::max));
        AtomicReference<String> ref = new AtomicReference<>("v1");
        ref.compareAndSet("v1", "v2");
        show("AtomicReference", ref.get());

        section("Interview questions");
        qa("What is the volatile keyword?",
                "Reads/writes go to main memory (no stale per-thread cached value), and it prevents instruction\n"
                        + "reordering around it (happens-before: a write to volatile happens-before every later read).");
        qa("Is volatile enough to make count++ thread-safe?",
                "No. It gives visibility, not atomicity. Use AtomicInteger, LongAdder or synchronized.");
        qa("volatile vs synchronized?",
                "volatile: variable only, no locking, visibility + ordering, no atomic compound ops.\n"
                        + "synchronized: block/method, mutual exclusion + visibility, can block threads.");
        qa("What is CAS (Compare-And-Swap)?",
                "A CPU instruction that updates a value only if it still equals the expected value. Atomic classes\n"
                        + "retry in a loop until success: lock-free, non-blocking.");
        qa("What is the ABA problem?",
                "A value changes A->B->A; CAS thinks nothing changed. Solved with AtomicStampedReference (version stamp).");
        qa("Why is volatile needed in double-checked locking singleton?",
                "Without it, another thread may see a non-null reference to a partially constructed object\n"
                        + "due to reordering of allocation and constructor (see designpatterns/SingletonPattern).");
        qa("What is the Java Memory Model?",
                "Spec (JSR-133) defining how threads interact through memory: visibility, ordering and happens-before\n"
                        + "rules (monitor unlock -> lock, volatile write -> read, Thread.start, Thread.join, final fields).");
    }
}
