package com.interview.java8;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.interview.util.Printer.*;

/**
 * Topic: 4 kinds of method references.
 */
public class MethodReferencesDemo {

    record Person(String name, int age) {
        static int compareByAge(Person a, Person b) { return Integer.compare(a.age, b.age); }
        boolean isAdult() { return age >= 18; }
    }

    static class Formatter {
        private final String prefix;
        Formatter(String prefix) { this.prefix = prefix; }
        String format(String s) { return prefix + s; }
    }

    public static void main(String[] args) {
        title("Method References (Java 8)");

        List<Person> people = new ArrayList<>(List.of(
                new Person("Ravi", 30), new Person("Asha", 15), new Person("Kiran", 22)));

        section("1. Static method reference      ClassName::staticMethod");
        people.sort(Person::compareByAge);              // (a, b) -> Person.compareByAge(a, b)
        show("sorted by age", people);
        Function<String, Integer> parse = Integer::parseInt;
        show("Integer::parseInt", parse.apply("123") + 1);

        section("2. Instance method of a particular object   obj::method");
        Formatter fmt = new Formatter(">> ");
        Function<String, String> f = fmt::format;       // s -> fmt.format(s)
        show("fmt::format", f.apply("hello"));
        StringBuilder out = new StringBuilder();
        List.of("a", "b").forEach(out::append);
        show("out::append", out);

        section("3. Instance method of an arbitrary object of a type   ClassName::instanceMethod");
        Function<String, String> upper = String::toUpperCase;           // s -> s.toUpperCase()
        BiFunction<String, String, Boolean> eq = String::equalsIgnoreCase;   // (a, b) -> a.equalsIgnoreCase(b)
        show("String::toUpperCase", upper.apply("java"));
        show("String::equalsIgnoreCase", eq.apply("JAVA", "java"));
        show("adults (Person::isAdult)", people.stream().filter(Person::isAdult).map(Person::name)
                .collect(Collectors.toList()));

        section("4. Constructor reference   ClassName::new");
        Supplier<List<String>> listMaker = ArrayList::new;
        BiFunction<String, Integer, Person> personMaker = Person::new;
        IntFunction<int[]> arrayMaker = int[]::new;
        show("ArrayList::new", listMaker.get());
        show("Person::new", personMaker.apply("Meera", 28));
        show("int[]::new length", arrayMaker.apply(5).length);
        String[] arr = people.stream().map(Person::name).toArray(String[]::new);
        show("toArray(String[]::new)", String.join(",", arr));

        section("Interview questions");
        qa("What is a method reference?",
                "Shorthand for a lambda that only calls an existing method: String::length == s -> s.length().");
        qa("What are the 4 types of method references?",
                "1. Static: Integer::parseInt\n2. Bound instance: System.out::println, obj::method\n"
                        + "3. Unbound instance (arbitrary object): String::toUpperCase\n4. Constructor: ArrayList::new, int[]::new");
        qa("When can't you use a method reference?",
                "When the lambda does more than delegate (extra logic, different argument order, constants).");
        qa("System.out::println - which type is it?",
                "Bound instance method reference: System.out is evaluated once, when the reference is created.");
    }
}
