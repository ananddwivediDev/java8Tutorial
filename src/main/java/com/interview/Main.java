package com.interview;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Entry point. Every topic class also has its own main() and can be run on its own.
 *
 * <pre>
 *   java ... com.interview.Main                -> interactive menu
 *   java ... com.interview.Main list           -> list topics and classes
 *   java ... com.interview.Main java8          -> run every class of a topic
 *   java ... com.interview.Main StreamBasics   -> run a single class (simple or full name)
 *   java ... com.interview.Main all            -> run everything
 * </pre>
 */
public final class Main {

    record Topic(String title, List<Class<?>> classes) { }

    private static final Map<String, Topic> TOPICS = new LinkedHashMap<>();

    static {
        add("basics", "Core Java Basics",
                com.interview.basics.DataTypesAndVariables.class,
                com.interview.basics.OperatorsAndControlFlow.class,
                com.interview.basics.StringDemo.class,
                com.interview.basics.ArraysDemo.class,
                com.interview.basics.WrapperClassesAndAutoboxing.class,
                com.interview.basics.BasicsInterviewQuestions.class);
        add("oop", "Object Oriented Programming",
                com.interview.oop.ClassesAndObjects.class,
                com.interview.oop.InheritanceDemo.class,
                com.interview.oop.PolymorphismDemo.class,
                com.interview.oop.AbstractionDemo.class,
                com.interview.oop.EncapsulationAndImmutability.class,
                com.interview.oop.StaticAndFinalDemo.class,
                com.interview.oop.InnerClassesDemo.class,
                com.interview.oop.EqualsAndHashCodeDemo.class,
                com.interview.oop.ObjectClassAndCloning.class,
                com.interview.oop.EnumDemo.class,
                com.interview.oop.OopInterviewQuestions.class);
        add("exceptions", "Exception Handling",
                com.interview.exceptions.ExceptionBasics.class,
                com.interview.exceptions.CustomExceptions.class,
                com.interview.exceptions.TryWithResourcesDemo.class,
                com.interview.exceptions.FinallyTrickyQuestions.class);
        add("collections", "Collections Framework",
                com.interview.collections.ListDemo.class,
                com.interview.collections.SetDemo.class,
                com.interview.collections.MapDemo.class,
                com.interview.collections.HashMapInternals.class,
                com.interview.collections.ComparableVsComparator.class,
                com.interview.collections.IteratorFailFastFailSafe.class,
                com.interview.collections.QueueAndDequeDemo.class,
                com.interview.collections.ConcurrentCollectionsDemo.class,
                com.interview.collections.CollectionsInterviewQuestions.class);
        add("generics", "Generics",
                com.interview.generics.GenericsDemo.class,
                com.interview.generics.WildcardsAndErasure.class);
        add("java8", "Java 8 Features",
                com.interview.java8.LambdaExpressions.class,
                com.interview.java8.FunctionalInterfacesDemo.class,
                com.interview.java8.MethodReferencesDemo.class,
                com.interview.java8.DefaultAndStaticMethods.class,
                com.interview.java8.StreamBasics.class,
                com.interview.java8.StreamCollectorsDemo.class,
                com.interview.java8.StreamAdvanced.class,
                com.interview.java8.OptionalDemo.class,
                com.interview.java8.DateTimeApiDemo.class,
                com.interview.java8.CompletableFutureDemo.class,
                com.interview.java8.StreamCodingQuestions.class,
                com.interview.java8.Java8InterviewQuestions.class);
        add("multithreading", "Multithreading & Concurrency",
                com.interview.multithreading.ThreadBasics.class,
                com.interview.multithreading.SynchronizationDemo.class,
                com.interview.multithreading.VolatileAndAtomic.class,
                com.interview.multithreading.ProducerConsumer.class,
                com.interview.multithreading.ExecutorServiceDemo.class,
                com.interview.multithreading.LocksDemo.class,
                com.interview.multithreading.DeadlockDemo.class,
                com.interview.multithreading.ConcurrencyUtilities.class,
                com.interview.multithreading.ThreadLocalAndForkJoin.class,
                com.interview.multithreading.ThreadCodingProblems.class,
                com.interview.multithreading.MultithreadingInterviewQuestions.class);
        add("modernjava", "Java 9 - 21 Features",
                com.interview.modernjava.Java9To17Features.class,
                com.interview.modernjava.RecordsDemo.class,
                com.interview.modernjava.SealedClassesDemo.class,
                com.interview.modernjava.PatternMatchingDemo.class,
                com.interview.modernjava.VirtualThreadsDemo.class,
                com.interview.modernjava.SequencedCollectionsDemo.class,
                com.interview.modernjava.ModulesDemo.class);
        add("designpatterns", "Design Patterns",
                com.interview.designpatterns.SingletonPattern.class,
                com.interview.designpatterns.CreationalPatterns.class,
                com.interview.designpatterns.StructuralPatterns.class,
                com.interview.designpatterns.BehavioralPatterns.class);
        add("jvm", "JVM, Memory & Garbage Collection",
                com.interview.jvm.JvmMemoryDemo.class,
                com.interview.jvm.GarbageCollectionDemo.class,
                com.interview.jvm.ClassLoadingDemo.class);
        add("io", "I/O, NIO & Serialization",
                com.interview.io.FileIoAndNio.class,
                com.interview.io.SerializationDemo.class);
        add("reflection", "Reflection & Annotations",
                com.interview.reflection.ReflectionDemo.class,
                com.interview.reflection.AnnotationsDemo.class);
        add("coding", "Coding Problems (DSA)",
                com.interview.coding.StringProblems.class,
                com.interview.coding.ArrayProblems.class,
                com.interview.coding.NumberProblems.class,
                com.interview.coding.SortingAndSearching.class,
                com.interview.coding.DataStructureProblems.class);
    }

    private Main() { }

    private static void add(String key, String title, Class<?>... classes) {
        TOPICS.put(key, new Topic(title, List.of(classes)));
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            interactive();
            return;
        }
        String arg = args[0].trim();
        switch (arg.toLowerCase()) {
            case "list", "help", "-h", "--help" -> printMenu();
            case "all" -> {
                List<String> failed = new ArrayList<>();
                for (Topic t : TOPICS.values()) failed.addAll(runTopic(t));
                summary(failed);
            }
            default -> {
                Topic topic = TOPICS.get(arg.toLowerCase());
                if (topic != null) {
                    summary(runTopic(topic));
                } else if (findClass(arg) != null) {
                    runClass(findClass(arg));
                } else {
                    System.out.println("Unknown topic or class: " + arg);
                    printMenu();
                }
            }
        }
    }

    private static void interactive() throws Exception {
        List<String> keys = new ArrayList<>(TOPICS.keySet());
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("========== Java Interview Tutorial ==========");
            for (int i = 0; i < keys.size(); i++) {
                Topic t = TOPICS.get(keys.get(i));
                System.out.printf("  %2d. %-16s %s (%d classes)%n", i + 1, keys.get(i), t.title(), t.classes().size());
            }
            System.out.println("   A. run ALL      L. list classes      Q. quit");
            System.out.println("  (or type a topic key / class name, e.g. 'java8' or 'HashMapInternals')");
            System.out.print("> ");
            if (!in.hasNextLine()) return;              // no console input (e.g. IDE run without stdin)
            String choice = in.nextLine().trim();
            if (choice.isEmpty()) continue;
            if (choice.equalsIgnoreCase("q")) return;
            if (choice.equalsIgnoreCase("a")) { main(new String[]{"all"}); continue; }
            if (choice.equalsIgnoreCase("l")) { printMenu(); continue; }
            if (choice.matches("\\d+")) {
                int n = Integer.parseInt(choice);
                if (n >= 1 && n <= keys.size()) { summary(runTopic(TOPICS.get(keys.get(n - 1)))); continue; }
            }
            main(new String[]{choice});
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Topics (pass the key, a class name, or 'all'):");
        TOPICS.forEach((key, t) -> {
            System.out.println("  " + key + " - " + t.title());
            for (Class<?> c : t.classes()) System.out.println("      " + c.getSimpleName());
        });
    }

    private static Class<?> findClass(String name) {
        for (Topic t : TOPICS.values()) {
            for (Class<?> c : t.classes()) {
                if (c.getSimpleName().equalsIgnoreCase(name) || c.getName().equals(name)) return c;
            }
        }
        return null;
    }

    private static List<String> runTopic(Topic topic) {
        System.out.println();
        System.out.println("#".repeat(70));
        System.out.println("#  TOPIC: " + topic.title());
        System.out.println("#".repeat(70));
        List<String> failed = new ArrayList<>();
        for (Class<?> c : topic.classes()) {
            try {
                runClass(c);
            } catch (Throwable e) {
                Throwable cause = e instanceof InvocationTargetException ite ? ite.getCause() : e;
                System.out.println("!! " + c.getSimpleName() + " failed: " + cause);
                failed.add(c.getSimpleName());
            }
        }
        return failed;
    }

    private static void runClass(Class<?> c) throws Exception {
        Method main = c.getMethod("main", String[].class);
        main.invoke(null, (Object) new String[0]);
    }

    private static void summary(List<String> failed) {
        System.out.println();
        System.out.println(failed.isEmpty() ? "All demos finished successfully." : "Failed demos: " + failed);
    }
}
