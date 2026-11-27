package com.interview.java8;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

import static com.interview.util.Printer.*;

/**
 * Topic: java.util.function - Predicate, Function, Consumer, Supplier, Bi* variants, operators,
 * primitive specialisations, composition (and, or, negate, andThen, compose, identity).
 */
public class FunctionalInterfacesDemo {

    @FunctionalInterface
    interface TriFunction<A, B, C, R> {       // custom functional interface
        R apply(A a, B b, C c);
    }

    public static void main(String[] args) {
        title("Built-in Functional Interfaces");

        section("Predicate<T>  : T -> boolean   (test)");
        Predicate<Integer> isEven = n -> n % 2 == 0;
        Predicate<Integer> isPositive = n -> n > 0;
        show("isEven(4)", isEven.test(4));
        show("isEven.and(isPositive).test(-4)", isEven.and(isPositive).test(-4));
        show("isEven.or(isPositive).test(-4)", isEven.or(isPositive).test(-4));
        show("isEven.negate().test(4)", isEven.negate().test(4));
        show("Predicate.not(String::isBlank) (Java 11)", Predicate.not(String::isBlank).test("x"));
        show("Predicate.isEqual(\"a\")", Predicate.isEqual("a").test("a"));

        section("Function<T,R> : T -> R   (apply)");
        Function<String, Integer> length = String::length;
        Function<Integer, Integer> square = n -> n * n;
        show("length.apply(hello)", length.apply("hello"));
        show("length.andThen(square) (length first)", length.andThen(square).apply("hello"));
        Function<Integer, Integer> plusOne = n -> n + 1;
        show("square.compose(plusOne).apply(3) = (3+1)^2", square.compose(plusOne).apply(3));
        show("square.andThen(plusOne).apply(3) = 3^2+1", square.andThen(plusOne).apply(3));
        show("Function.identity()", Function.<String>identity().apply("same"));

        section("Consumer<T>  : T -> void   (accept)");
        StringBuilder log = new StringBuilder();
        Consumer<String> logIt = s -> log.append("[log ").append(s).append("]");
        Consumer<String> upperIt = s -> log.append("[").append(s.toUpperCase()).append("]");
        logIt.andThen(upperIt).accept("msg");
        show("andThen chain", log);

        section("Supplier<T>  : () -> T   (get)");
        Supplier<Double> random = new Random(7)::nextDouble;
        Supplier<List<String>> listFactory = java.util.ArrayList::new;
        show("random.get() > 0", random.get() > 0);
        show("listFactory.get()", listFactory.get());

        section("Bi variants");
        BiFunction<String, Integer, String> repeat = String::repeat;
        BiPredicate<String, Integer> longerThan = (s, n) -> s.length() > n;
        BiConsumer<String, Integer> printer = (k, v) -> line(k + " -> " + v);
        show("repeat(ab,3)", repeat.apply("ab", 3));
        show("longerThan(java,3)", longerThan.test("java", 3));
        printer.accept("key", 1);

        section("Operators: UnaryOperator<T>, BinaryOperator<T>");
        UnaryOperator<String> shout = s -> s + "!";
        BinaryOperator<Integer> max = BinaryOperator.maxBy(Integer::compare);
        show("shout(hi)", shout.apply("hi"));
        show("maxBy(3,9)", max.apply(3, 9));

        section("Primitive specialisations (avoid boxing)");
        IntPredicate odd = i -> i % 2 != 0;
        IntBinaryOperator mul = (a, b) -> a * b;
        ToIntFunction<String> len = String::length;
        show("IntPredicate odd(7)", odd.test(7));
        show("IntBinaryOperator mul(6,7)", mul.applyAsInt(6, 7));
        show("ToIntFunction len(stream)", len.applyAsInt("stream"));

        section("Custom functional interface");
        TriFunction<Integer, Integer, Integer, Integer> volume = (l, w, h) -> l * w * h;
        show("volume(2,3,4)", volume.apply(2, 3, 4));

        section("Interview questions");
        qa("What is a functional interface? Is @FunctionalInterface mandatory?",
                "An interface with exactly ONE abstract method (default/static methods and public Object\n"
                        + "methods like equals don't count). The annotation is optional but makes the compiler enforce it.");
        qa("Name the core functional interfaces.",
                "Predicate<T> test -> boolean | Function<T,R> apply -> R | Consumer<T> accept -> void |\n"
                        + "Supplier<T> get -> T | UnaryOperator<T> | BinaryOperator<T> | BiFunction/BiPredicate/BiConsumer.");
        qa("Examples of pre-Java 8 functional interfaces?",
                "Runnable, Callable, Comparator, ActionListener, FileFilter.");
        qa("Function.andThen vs compose?",
                "f.andThen(g) = g(f(x)) (f first). f.compose(g) = f(g(x)) (g first).");
        qa("Why primitive specialisations like IntPredicate?", "To avoid autoboxing overhead.");
        qa("Can a functional interface extend another interface?",
                "Yes, as long as the total abstract methods stay exactly one.");
        qa("Supplier vs Callable?",
                "Both take nothing and return a value; Callable can throw checked exceptions and is used with executors.");
    }
}
