package com.interview.multithreading;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static com.interview.util.Printer.*;

/**
 * Producer-Consumer: (1) wait/notify implementation, (2) BlockingQueue implementation.
 * Asked in nearly every multithreading interview.
 */
public class ProducerConsumer {

    /** Bounded buffer using wait/notifyAll. */
    static class BoundedBuffer {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int capacity;

        BoundedBuffer(int capacity) { this.capacity = capacity; }

        synchronized void put(int value) throws InterruptedException {
            while (queue.size() == capacity) {   // ALWAYS wait in a loop (spurious wake-ups)
                wait();
            }
            queue.add(value);
            line("produced " + value + "  size=" + queue.size());
            notifyAll();
        }

        synchronized int take() throws InterruptedException {
            while (queue.isEmpty()) {
                wait();
            }
            int v = queue.poll();
            line("consumed " + v + "  size=" + queue.size());
            notifyAll();
            return v;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        title("Producer-Consumer");

        section("1. wait() / notifyAll()");
        BoundedBuffer buffer = new BoundedBuffer(2);
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) buffer.put(i);
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) { buffer.take(); Thread.sleep(20); }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        section("2. BlockingQueue (the production way)");
        BlockingQueue<String> q = new ArrayBlockingQueue<>(2);
        final String POISON = "DONE";
        Thread p = new Thread(() -> {
            try {
                for (String item : new String[]{"order-1", "order-2", "order-3", POISON}) {
                    q.put(item);                        // blocks when full
                    line("put  " + item);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        Thread c = new Thread(() -> {
            try {
                while (true) {
                    String item = q.take();              // blocks when empty
                    if (item.equals(POISON)) break;      // poison pill shuts consumer down
                    line("take " + item);
                    Thread.sleep(20);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        p.start();
        c.start();
        p.join();
        c.join();

        section("Interview questions");
        qa("Why must wait() be called inside a while loop?",
                "Spurious wake-ups can happen, and another thread may have consumed the condition between notify\n"
                        + "and re-acquiring the lock. Always re-check the condition.");
        qa("Why must wait/notify be called from synchronized code?",
                "The thread must own the object's monitor, otherwise IllegalMonitorStateException. It also prevents\n"
                        + "the lost-wakeup race between checking the condition and waiting.");
        qa("notify() vs notifyAll()?",
                "notify wakes ONE arbitrary waiting thread; notifyAll wakes all. With multiple condition types\n"
                        + "(full/empty) notify can wake the wrong thread and stall: prefer notifyAll or Condition objects.");
        qa("BlockingQueue implementations and differences?",
                "ArrayBlockingQueue: bounded array, one lock. LinkedBlockingQueue: optionally bounded, two locks (put/take).\n"
                        + "PriorityBlockingQueue: unbounded, priority order. SynchronousQueue: zero capacity hand-off.\n"
                        + "DelayQueue: elements available after a delay.");
        qa("put/take vs offer/poll on BlockingQueue?",
                "put/take block. offer/poll return immediately (false/null) or wait with a timeout.");
    }
}
