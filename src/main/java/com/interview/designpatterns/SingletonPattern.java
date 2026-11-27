package com.interview.designpatterns;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.interview.util.Printer.*;

/**
 * Singleton - all common implementations, and how reflection / serialization / cloning break it.
 */
public class SingletonPattern {

    // 1. Eager initialisation - thread-safe, created even if never used
    static final class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();
        private EagerSingleton() { }
        static EagerSingleton getInstance() { return INSTANCE; }
    }

    // 2. Lazy - NOT thread-safe
    static final class LazySingleton {
        private static LazySingleton instance;
        private LazySingleton() { sleep(1); }     // slow constructor makes the race visible
        static LazySingleton getInstance() {
            if (instance == null) instance = new LazySingleton();
            return instance;
        }
    }

    // 3. Synchronized method - thread-safe but locks on every call
    static final class SynchronizedSingleton {
        private static SynchronizedSingleton instance;
        private SynchronizedSingleton() { }
        static synchronized SynchronizedSingleton getInstance() {
            if (instance == null) instance = new SynchronizedSingleton();
            return instance;
        }
    }

    // 4. Double-checked locking - volatile is REQUIRED
    static final class DclSingleton implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        private static volatile DclSingleton instance;
        private static boolean created;

        private DclSingleton() {
            if (created) throw new IllegalStateException("Use getInstance() - reflection blocked");
            created = true;
        }

        static DclSingleton getInstance() {
            if (instance == null) {                         // 1st check, no lock
                synchronized (DclSingleton.class) {
                    if (instance == null) {                 // 2nd check, with lock
                        instance = new DclSingleton();
                    }
                }
            }
            return instance;
        }

        @Serial
        private Object readResolve() { return getInstance(); }   // protects against serialization

        @Override
        protected Object clone() throws CloneNotSupportedException { throw new CloneNotSupportedException(); }
    }

    // 5. Bill Pugh / holder idiom - lazy, thread-safe, no synchronization (class loading guarantees)
    static final class HolderSingleton {
        private HolderSingleton() { }
        private static final class Holder { static final HolderSingleton INSTANCE = new HolderSingleton(); }
        static HolderSingleton getInstance() { return Holder.INSTANCE; }
    }

    // 6. Enum - Effective Java's recommendation: reflection- and serialization-safe
    enum EnumSingleton {
        INSTANCE;
        private int counter;
        int next() { return ++counter; }
    }

    // a naive serializable singleton without readResolve - breaks on deserialization
    static final class NaiveSerializable implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        static final NaiveSerializable INSTANCE = new NaiveSerializable();
        private NaiveSerializable() { }
    }

    public static void main(String[] args) throws Exception {
        title("Singleton Pattern");

        section("Implementations");
        show("eager same instance", EagerSingleton.getInstance() == EagerSingleton.getInstance());
        show("synchronized same instance", SynchronizedSingleton.getInstance() == SynchronizedSingleton.getInstance());
        show("DCL same instance", DclSingleton.getInstance() == DclSingleton.getInstance());
        show("holder same instance", HolderSingleton.getInstance() == HolderSingleton.getInstance());
        show("enum counter", EnumSingleton.INSTANCE.next() + ", " + EnumSingleton.INSTANCE.next());

        section("Lazy singleton is broken under concurrency");
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < 8; i++) pool.submit(() -> ids.add(System.identityHashCode(LazySingleton.getInstance())));
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        show("distinct instances created by 8 threads (should be 1)", ids.size());

        section("Breaking with reflection");
        Constructor<EagerSingleton> ctor = EagerSingleton.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        show("reflection created 2nd EagerSingleton", ctor.newInstance() != EagerSingleton.getInstance());
        try {
            Constructor<DclSingleton> c2 = DclSingleton.class.getDeclaredConstructor();
            c2.setAccessible(true);
            c2.newInstance();
        } catch (java.lang.reflect.InvocationTargetException e) {
            show("DCL guard in constructor", e.getCause().getMessage());
        }
        try {
            EnumSingleton.class.getDeclaredConstructors()[0].setAccessible(true);
            Constructor<?> ec = EnumSingleton.class.getDeclaredConstructors()[0];
            ec.newInstance("INSTANCE", 0);
        } catch (IllegalArgumentException e) {
            show("enum via reflection", "IllegalArgumentException: Cannot reflectively create enum objects");
        }

        section("Breaking with serialization");
        show("naive: deserialized == INSTANCE", deserialize(serialize(NaiveSerializable.INSTANCE)) == NaiveSerializable.INSTANCE);
        show("with readResolve: deserialized == instance", deserialize(serialize(DclSingleton.getInstance())) == DclSingleton.getInstance());
        show("enum: deserialized == INSTANCE", deserialize(serialize(EnumSingleton.INSTANCE)) == EnumSingleton.INSTANCE);

        section("Interview questions");
        qa("What is the Singleton pattern?",
                "Ensures a class has exactly one instance and a global access point (config, logger, cache, pools).");
        qa("Which implementation is best?",
                "Enum singleton (simple, thread-safe, reflection & serialization proof) or the holder idiom if you\n"
                        + "need lazy init / extend a class. In Spring, beans are singletons per container.");
        qa("Why is volatile needed in double-checked locking?",
                "'instance = new X()' is allocate -> init -> assign, which may be reordered to allocate -> assign -> init.\n"
                        + "Another thread could see a non-null but uninitialised object. volatile forbids that reordering.");
        qa("How can a singleton be broken and how do you prevent it?",
                "Reflection -> throw from constructor if instance exists (or use enum).\n"
                        + "Serialization -> implement readResolve() returning the instance.\n"
                        + "Cloning -> override clone() to throw. Multiple class loaders -> one instance per loader.");
        qa("Singleton vs static class?",
                "Singleton can implement interfaces, be passed around, lazily created, mocked and subclassed via\n"
                        + "interfaces; a static utility class can't. Static class has no state per instance.");
        qa("Drawbacks of singleton?",
                "Global state, hidden dependencies, hard to unit test, can become a concurrency bottleneck.");
    }

    static byte[] serialize(Object o) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) { out.writeObject(o); }
        return bos.toByteArray();
    }

    static Object deserialize(byte[] bytes) throws Exception {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) { return in.readObject(); }
    }
}
