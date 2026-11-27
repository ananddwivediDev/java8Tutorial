package com.interview.java8;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.interview.util.Printer.*;

/**
 * Topic: creating streams, intermediate vs terminal ops, laziness, short-circuiting, single use.
 */
public class StreamBasics {

    public static void main(String[] args) {
        title("Stream API Basics (Java 8)");

        section("Creating streams");
        show("Stream.of", Stream.of("a", "b", "c").collect(Collectors.toList()));
        show("list.stream()", List.of(1, 2, 3).stream().map(n -> n * 10).toList());   // toList() Java 16
        show("Arrays.stream(int[])", Arrays.stream(new int[]{4, 5, 6}).sum());
        show("IntStream.range(1,5)", IntStream.range(1, 5).boxed().toList());
        show("IntStream.rangeClosed(1,5)", IntStream.rangeClosed(1, 5).boxed().toList());
        show("Stream.iterate(1, n*2).limit(6)", Stream.iterate(1, n -> n * 2).limit(6).toList());
        show("Stream.iterate(1, n<50, n*3) (Java 9)", Stream.iterate(1, n -> n < 50, n -> n * 3).toList());
        show("Stream.generate(() -> x).limit(3)", Stream.generate(() -> "x").limit(3).toList());
        show("\"hello\".chars()", "hello".chars().mapToObj(c -> String.valueOf((char) c)).toList());
        show("Stream.empty().count()", Stream.empty().count());
        show("Stream.ofNullable(null) (Java 9)", Stream.ofNullable(null).count());

        section("Common intermediate operations");
        List<String> words = List.of("java", "stream", "lambda", "java", "api", "optional");
        show("filter(len > 4)", words.stream().filter(w -> w.length() > 4).toList());
        show("map(toUpperCase)", words.stream().map(String::toUpperCase).toList());
        show("distinct()", words.stream().distinct().toList());
        show("sorted()", words.stream().sorted().toList());
        show("sorted(reverse)", words.stream().sorted(java.util.Comparator.reverseOrder()).toList());
        show("limit(2)", words.stream().limit(2).toList());
        show("skip(4)", words.stream().skip(4).toList());
        show("takeWhile(len<7) (Java 9)", words.stream().takeWhile(w -> w.length() < 7).toList());
        show("dropWhile(len<7) (Java 9)", words.stream().dropWhile(w -> w.length() < 7).toList());

        section("Common terminal operations");
        show("count()", words.stream().count());
        show("anyMatch(startsWith a)", words.stream().anyMatch(w -> w.startsWith("a")));
        show("allMatch(len > 2)", words.stream().allMatch(w -> w.length() > 2));
        show("noneMatch(isEmpty)", words.stream().noneMatch(String::isEmpty));
        show("findFirst()", words.stream().findFirst().orElse("none"));
        show("min by length", words.stream().min(java.util.Comparator.comparing(String::length)).get());
        show("reduce concat", words.stream().limit(3).reduce("", (a, b) -> a + b.charAt(0)));
        show("collect(joining)", words.stream().distinct().collect(Collectors.joining(", ", "[", "]")));
        show("toArray", Arrays.toString(words.stream().limit(2).toArray()));

        section("Laziness: nothing runs until a terminal op");
        Stream<String> lazy = words.stream().filter(w -> {
            line("filtering " + w);
            return w.length() > 3;
        });
        line("stream built, no output yet ^");
        show("first long word", lazy.findFirst().orElse(""));

        section("Vertical execution order (each element goes through the whole pipeline)");
        Stream.of("b", "a", "c")
                .map(s -> { line("map " + s); return s.toUpperCase(); })
                .filter(s -> { line("filter " + s); return !s.equals("A"); })
                .forEach(s -> line("forEach " + s));

        section("peek() for debugging");
        List<Integer> doubled = Stream.of(1, 2, 3).peek(n -> line("before " + n)).map(n -> n * 2).toList();
        show("doubled", doubled);

        section("Streams are single use");
        Stream<String> once = words.stream();
        once.count();
        try {
            once.count();
        } catch (IllegalStateException e) {
            show("reusing stream", "IllegalStateException: " + e.getMessage());
        }

        section("Interview questions");
        qa("What is a Stream? How is it different from a Collection?",
                "A Stream is a sequence of elements supporting functional aggregate operations. It does not store\n"
                        + "data, is lazy, can be infinite, is consumed once, and doesn't modify its source.\n"
                        + "A Collection stores data in memory and is eagerly constructed.");
        qa("Intermediate vs terminal operations?",
                "Intermediate (filter, map, flatMap, sorted, distinct, limit, peek) return a Stream and are lazy.\n"
                        + "Terminal (forEach, collect, reduce, count, findFirst, anyMatch, toList) produce a result and\n"
                        + "trigger processing. Short-circuiting ones: limit, findFirst, anyMatch, allMatch, noneMatch.");
        qa("Stateless vs stateful intermediate operations?",
                "Stateless: filter, map (each element independently). Stateful: sorted, distinct, limit, skip\n"
                        + "(need to see other elements) - expensive in parallel streams.");
        qa("findFirst vs findAny?", "findAny may return any element (faster in parallel); findFirst respects encounter order.");
        qa("Stream.toList() vs collect(Collectors.toList())?",
                "toList() (Java 16) returns an unmodifiable list. Collectors.toList() gives a (currently) mutable ArrayList.");
        qa("What is the difference between map and forEach?", "map transforms (intermediate). forEach consumes (terminal, side effects).");
    }
}
