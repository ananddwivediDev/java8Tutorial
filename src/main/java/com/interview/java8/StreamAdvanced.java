package com.interview.java8;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.interview.util.Printer.*;

/**
 * Topic: map vs flatMap, reduce (3 forms), primitive streams, parallel streams, mapMulti (Java 16).
 */
public class StreamAdvanced {

    public static void main(String[] args) {
        title("Advanced Streams");

        section("map vs flatMap");
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3, 4), List.of(5));
        show("map(List::size)", nested.stream().map(List::size).toList());
        show("flatMap(List::stream)", nested.stream().flatMap(List::stream).toList());
        List<String> sentences = List.of("java is fun", "streams are lazy");
        show("words via flatMap", sentences.stream().flatMap(s -> Arrays.stream(s.split(" "))).toList());
        show("unique chars via flatMap", Stream.of("aab", "bcc").flatMap(s -> s.chars().mapToObj(c -> (char) c))
                .distinct().map(String::valueOf).collect(Collectors.joining()));

        section("reduce - three forms");
        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        Optional<Integer> sumOpt = nums.stream().reduce(Integer::sum);          // 1. no identity -> Optional
        int sumIdentity = nums.stream().reduce(0, Integer::sum);                // 2. identity
        int lengthSum = Stream.of("a", "bb", "ccc")                               // 3. identity, accumulator, combiner
                .reduce(0, (acc, s) -> acc + s.length(), Integer::sum);
        show("reduce(Integer::sum)", sumOpt.get());
        show("reduce(0, Integer::sum)", sumIdentity);
        show("reduce(0, acc+len, sum)", lengthSum);
        show("product", nums.stream().reduce(1, (a, b) -> a * b));
        show("max via reduce", nums.stream().reduce(Integer::max).get());

        section("Primitive streams: IntStream, LongStream, DoubleStream");
        show("IntStream.of(..).average()", IntStream.of(2, 4, 6).average().getAsDouble());
        show("summaryStatistics", IntStream.rangeClosed(1, 10).summaryStatistics());
        show("mapToInt(String::length).sum()", Stream.of("ab", "cde").mapToInt(String::length).sum());
        show("boxed()", IntStream.range(0, 3).boxed().toList());
        show("mapToObj", IntStream.range(0, 3).mapToObj(i -> "#" + i).toList());
        show("factorial(10) with LongStream", java.util.stream.LongStream.rangeClosed(1, 10).reduce(1, (a, b) -> a * b));

        section("Parallel streams");
        long start = System.nanoTime();
        long primeCount = IntStream.rangeClosed(2, 200_000).parallel().filter(StreamAdvanced::isPrime).count();
        long parallelMs = (System.nanoTime() - start) / 1_000_000;
        start = System.nanoTime();
        long primeCountSeq = IntStream.rangeClosed(2, 200_000).filter(StreamAdvanced::isPrime).count();
        long seqMs = (System.nanoTime() - start) / 1_000_000;
        show("primes <= 200000 (parallel/sequential)", primeCount + " / " + primeCountSeq);
        show("time ms (parallel/sequential)", parallelMs + " / " + seqMs + "  (varies by machine)");
        show("forEach on parallel (unordered)", IntStream.range(0, 5).parallel().boxed()
                .collect(Collectors.toList()) + " collected in order, but forEach order is random");
        show("common pool parallelism", java.util.concurrent.ForkJoinPool.commonPool().getParallelism());

        section("Pitfall: shared mutable state in parallel stream");
        List<Integer> unsafe = new java.util.ArrayList<>();
        try {
            IntStream.range(0, 10_000).parallel().forEach(unsafe::add);   // race condition!
        } catch (RuntimeException e) {
            line("ArrayList threw " + e.getClass().getSimpleName());
        }
        show("ArrayList size (expected 10000)", unsafe.size());
        show("collect() instead - always correct", IntStream.range(0, 10_000).parallel().boxed().toList().size());

        section("mapMulti (Java 16)");
        List<Object> mixed = List.of(1, List.of(2, 3), 4);
        List<Integer> flat = mixed.stream().<Integer>mapMulti((o, sink) -> {
            if (o instanceof Integer i) sink.accept(i);
            else if (o instanceof List<?> l) l.forEach(x -> sink.accept((Integer) x));
        }).toList();
        show("mapMulti flatten", flat);

        section("Interview questions");
        qa("map vs flatMap?",
                "map: one-to-one transformation, Stream<T> -> Stream<R>.\n"
                        + "flatMap: one-to-many, each element -> Stream, then flattened: Stream<List<T>> -> Stream<T>.");
        qa("When should you NOT use parallel streams?",
                "Small data, I/O or blocking tasks, ordered/stateful ops (sorted, limit), LinkedList sources\n"
                        + "(poor splitting), shared mutable state, inside servers where the common ForkJoinPool is shared.");
        qa("What thread pool do parallel streams use?",
                "ForkJoinPool.commonPool() with (cores - 1) worker threads plus the calling thread.");
        qa("What is the role of the combiner in reduce?",
                "Combines partial results from different threads in parallel streams; must be associative.");
        qa("What is a Spliterator?",
                "'Splittable iterator' - how a source is split into chunks for parallel processing (trySplit).");
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; (long) i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }
}
