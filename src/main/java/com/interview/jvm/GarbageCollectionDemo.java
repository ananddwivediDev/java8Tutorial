package com.interview.jvm;

import java.lang.ref.PhantomReference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import static com.interview.util.Printer.*;

/**
 * Topic: GC basics, eligibility for GC, reference types (strong, soft, weak, phantom), GC algorithms.
 * Note: System.gc() is only a hint, so outputs about collection may vary between runs/JVMs.
 */
public class GarbageCollectionDemo {

    static class Heavy {
        final byte[] data = new byte[1024 * 1024];   // 1 MB
        final String name;
        Heavy(String name) { this.name = name; }
    }

    public static void main(String[] args) throws InterruptedException {
        title("Garbage Collection & Reference Types");

        section("Ways an object becomes eligible for GC");
        Heavy a = new Heavy("a");
        a = null;                                 // 1. nullify reference
        Heavy b = new Heavy("b");
        b = new Heavy("b2");                      // 2. reassign reference
        createAndForget();                        // 3. object created inside a method (out of scope)
        Object[] island1 = new Object[1];
        Object[] island2 = new Object[]{island1};
        island1[0] = island2;                     // island1 <-> island2 reference each other
        island1 = null;
        island2 = null;
        line("4. island of isolation: objects referencing only each other are still collectable");
        line("objects above are now unreachable from GC roots");

        section("Reference types");
        WeakReference<Heavy> weak = new WeakReference<>(new Heavy("weak"));
        SoftReference<Heavy> soft = new SoftReference<>(new Heavy("soft"));
        ReferenceQueue<Heavy> queue = new ReferenceQueue<>();
        PhantomReference<Heavy> phantom = new PhantomReference<>(new Heavy("phantom"), queue);
        show("weak.get() before GC", weak.get() != null);
        show("soft.get() before GC", soft.get() != null);
        show("phantom.get() is ALWAYS null", phantom.get());
        System.gc();
        Thread.sleep(100);
        show("weak.get() after GC (usually cleared)", weak.get() == null ? "null - collected" : "still alive");
        show("soft.get() after GC (kept until memory is low)", soft.get() == null ? "null" : "still alive");
        show("phantom enqueued after GC", queue.poll() != null ? "yes" : "not yet");

        section("WeakHashMap - entries vanish when key is unreachable");
        Map<Object, String> cache = new WeakHashMap<>();
        Object key = new Object();
        cache.put(key, "metadata");
        show("size with strong key", cache.size());
        key = null;
        System.gc();
        Thread.sleep(100);
        show("size after key dropped + GC (usually 0)", cache.size());

        section("Interview questions");
        qa("What is garbage collection?",
                "Automatic reclamation of heap memory used by objects that are no longer reachable from GC roots.");
        qa("What are GC roots?",
                "Local variables on thread stacks, active threads, static fields, JNI references, monitors held.");
        qa("How does generational GC work?",
                "Most objects die young (weak generational hypothesis). New objects go to Eden; Minor GC copies\n"
                        + "survivors between Survivor spaces (S0/S1), ageing them; after ~15 cycles (MaxTenuringThreshold)\n"
                        + "they are promoted to Old gen. Major/Full GC cleans Old gen (more expensive).");
        qa("What are the GC phases (mark-sweep-compact)?",
                "Mark reachable objects from roots, Sweep unreachable ones, Compact to remove fragmentation.");
        qa("Name the garbage collectors.",
                "Serial (single thread), Parallel (throughput), CMS (deprecated/removed in 14),\n"
                        + "G1 (default since Java 9, region based, pause-time goal), ZGC & Shenandoah (sub-millisecond pauses,\n"
                        + "concurrent compaction; generational ZGC in Java 21), Epsilon (no-op).");
        qa("Strong vs Soft vs Weak vs Phantom references?",
                "Strong: normal, never collected while reachable.\n"
                        + "Soft: collected only when memory is low - memory-sensitive caches.\n"
                        + "Weak: collected at next GC - WeakHashMap, canonicalising maps, listeners.\n"
                        + "Phantom: get() is always null; enqueued after collection - cleanup (Cleaner) instead of finalize().");
        qa("Can we force garbage collection?",
                "No. System.gc() / Runtime.gc() is only a request; the JVM may ignore it (-XX:+DisableExplicitGC).");
        qa("What is stop-the-world?", "A pause where all application threads are halted so the GC can work safely.");
        qa("Why is finalize() deprecated?",
                "Unpredictable timing, performance cost, can resurrect objects, may never run. Use try-with-resources\n"
                        + "or java.lang.ref.Cleaner.");
    }

    static void createAndForget() {
        Heavy local = new Heavy("local");
        local.name.length();
    }
}
