package com.interview.jvm;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;

import static com.interview.util.Printer.*;

/**
 * Topic: JVM architecture and runtime memory areas (heap, stack, metaspace), inspected live with MXBeans.
 */
public class JvmMemoryDemo {

    static int depth = 0;

    static void recurse() {
        depth++;
        recurse();
    }

    public static void main(String[] args) {
        title("JVM Architecture & Memory Areas");

        section("JVM architecture");
        line("ClassLoader subsystem -> loading, linking (verify, prepare, resolve), initialisation");
        line("Runtime data areas    -> Heap, Method Area/Metaspace, Java Stacks, PC registers, Native method stacks");
        line("Execution engine      -> Interpreter, JIT compiler (C1/C2), Garbage Collector");
        line("JNI + native libraries");

        section("Heap statistics (Runtime)");
        Runtime rt = Runtime.getRuntime();
        long mb = 1024 * 1024;
        show("available processors", rt.availableProcessors());
        show("max heap (-Xmx)", rt.maxMemory() / mb + " MB");
        show("total heap committed", rt.totalMemory() / mb + " MB");
        show("free heap", rt.freeMemory() / mb + " MB");

        section("Memory pools (MemoryPoolMXBean)");
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            MemoryUsage u = pool.getUsage();
            line(String.format("%-35s %-15s used=%5d KB", pool.getName(), pool.getType(), u.getUsed() / 1024));
        }

        section("Garbage collectors in use");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            line(gc.getName() + " (collections so far: " + gc.getCollectionCount() + ")");
        }

        section("Stack: each thread has its own; deep recursion -> StackOverflowError");
        try {
            recurse();
        } catch (StackOverflowError e) {
            show("recursion depth reached before overflow", depth + " frames (tune with -Xss)");
        }

        section("Interview questions");
        qa("Explain JVM memory areas.",
                "Heap: all objects & arrays, shared, GC-managed (Young: Eden + 2 Survivors, Old/Tenured).\n"
                        + "Stack: per thread; frames with local variables, operand stack, references - LIFO, no GC.\n"
                        + "Metaspace (Java 8+, native memory): class metadata, method bytecode, runtime constant pool.\n"
                        + "PC register: per thread, current instruction. Native method stack: for JNI code.\n"
                        + "Code cache: JIT-compiled native code.");
        qa("Stack vs Heap?",
                "Stack: thread-private, stores primitives/references of method calls, fast, small, auto-freed,\n"
                        + "StackOverflowError. Heap: shared, stores objects, GC-managed, larger, OutOfMemoryError.");
        qa("What are the important JVM flags?",
                "-Xms/-Xmx initial/max heap, -Xss thread stack size, -XX:MaxMetaspaceSize,\n"
                        + "-XX:+UseG1GC / UseZGC / UseParallelGC, -XX:+HeapDumpOnOutOfMemoryError, -Xlog:gc.");
        qa("What are the types of OutOfMemoryError?",
                "Java heap space; GC overhead limit exceeded; Metaspace; unable to create native thread;\n"
                        + "Requested array size exceeds VM limit; Direct buffer memory.");
        qa("How do you analyse a memory leak?",
                "Take heap dumps (jmap -dump / jcmd GC.heap_dump / HeapDumpOnOutOfMemoryError), analyse with\n"
                        + "Eclipse MAT / VisualVM for dominators, monitor with jstat/JFR. Common causes: static collections,\n"
                        + "unclosed resources, listeners not removed, ThreadLocals in pools, bad equals/hashCode in maps.");
        qa("What is the JIT compiler?",
                "Compiles hot bytecode to native code at runtime with optimisations like inlining, escape analysis,\n"
                        + "loop unrolling, dead code elimination.");
        qa("What is escape analysis?",
                "JIT determines an object doesn't escape a method/thread, so it can be scalar-replaced (no heap\n"
                        + "allocation) and its locks elided.");
    }
}
