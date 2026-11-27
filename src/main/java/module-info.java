/**
 * Java Interview Tutorial module.
 * Run: java --module-path out --module com.interview/com.interview.Main
 */
module com.interview {
    requires java.management;      // ThreadMXBean / MemoryMXBean used in DeadlockDemo and JvmMemoryDemo

    exports com.interview;
    exports com.interview.util;
    exports com.interview.basics;
    exports com.interview.oop;
    exports com.interview.exceptions;
    exports com.interview.collections;
    exports com.interview.generics;
    exports com.interview.java8;
    exports com.interview.multithreading;
    exports com.interview.modernjava;
    exports com.interview.designpatterns;
    exports com.interview.jvm;
    exports com.interview.io;
    exports com.interview.reflection;
    exports com.interview.coding;
}
