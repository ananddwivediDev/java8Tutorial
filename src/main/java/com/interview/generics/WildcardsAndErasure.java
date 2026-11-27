package com.interview.generics;

import java.util.ArrayList;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: wildcards (?, ? extends, ? super), PECS rule, invariance, type erasure, bridge methods.
 */
public class WildcardsAndErasure {

    // ? extends -> PRODUCER: we only READ from the list
    static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) total += n.doubleValue();
        // numbers.add(1);  -> compile error: can't add (except null) - actual type unknown
        return total;
    }

    // ? super -> CONSUMER: we only WRITE into the list
    static void fillIntegers(List<? super Integer> sink, int count) {
        for (int i = 1; i <= count; i++) sink.add(i);
        Object o = sink.get(0);   // reading only gives Object
        line("read back as Object: " + o);
    }

    // unbounded wildcard: only Object methods / size
    static int countAll(List<?> list) {
        return list.size();
    }

    // PECS in a real signature (like Collections.copy)
    static <T> void copy(List<? super T> dest, List<? extends T> src) {
        dest.addAll(src);
    }

    static class Animal { @Override public String toString() { return getClass().getSimpleName(); } }
    static class Dog extends Animal { }

    public static void main(String[] args) {
        title("Wildcards, PECS & Type Erasure");

        section("Generics are invariant");
        List<Integer> ints = new ArrayList<>(List.of(1, 2, 3));
        // List<Number> nums = ints;   -> compile error, otherwise nums.add(2.5) would corrupt ints
        List<? extends Number> readOnlyView = ints;   // OK with wildcard
        show("List<? extends Number> view", readOnlyView);

        section("? extends (producer)");
        show("sum(List<Integer>)", sum(ints));
        show("sum(List<Double>)", sum(List.of(1.5, 2.5)));

        section("? super (consumer)");
        List<Number> numberSink = new ArrayList<>();
        List<Object> objectSink = new ArrayList<>();
        fillIntegers(numberSink, 3);
        fillIntegers(objectSink, 2);
        show("List<Number> filled", numberSink);
        show("List<Object> filled", objectSink);

        section("PECS copy");
        List<Animal> animals = new ArrayList<>();
        copy(animals, List.of(new Dog(), new Dog()));
        show("copied dogs into List<Animal>", animals);
        show("countAll(List<?>)", countAll(List.of("a", 1, 2.0)));

        section("Type erasure");
        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();
        show("same runtime class?", strings.getClass() == integers.getClass());
        show("runtime class", strings.getClass().getName());
        // if (strings instanceof List<String>) -> not allowed (before Java 16 patterns); use List<?>
        show("strings instanceof List<?>", strings instanceof List<?>);

        section("Interview questions");
        qa("What is the PECS principle?",
                "Producer Extends, Consumer Super. Read from a <? extends T> source, write into a <? super T> sink.\n"
                        + "Example: Collections.copy(List<? super T> dest, List<? extends T> src).");
        qa("Difference between List<?>, List<Object> and raw List?",
                "List<Object>: can hold anything, but List<String> is NOT assignable to it.\n"
                        + "List<?>: list of some unknown type; any List assignable; can't add (except null).\n"
                        + "Raw List: no type checking at all (legacy), unchecked warnings.");
        qa("What is type erasure?",
                "Generic type info is removed at compile time: T becomes its bound (Object or the bound),\n"
                        + "casts are inserted, and bridge methods keep polymorphism working. So List<String> and\n"
                        + "List<Integer> share one runtime class and you can't do new T(), T.class, or instanceof T.");
        qa("Why can't we overload foo(List<String>) and foo(List<Integer>)?",
                "Both erase to foo(List) -> same signature -> compile error 'name clash'.");
        qa("Why is List<Integer> not a subtype of List<Number>?",
                "Generics are invariant for type safety. Arrays are covariant and therefore can throw ArrayStoreException.");
        qa("What is a bridge method?",
                "A synthetic method the compiler generates so an overriding method with a generic/erased signature\n"
                        + "still overrides correctly (e.g. compareTo(Object) calling compareTo(String)).");
    }
}
