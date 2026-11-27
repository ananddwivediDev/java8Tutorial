package com.interview.java8;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.interview.util.Printer.*;

/**
 * Java 8 theory questions (features list, internals, comparisons).
 */
public class Java8InterviewQuestions {

    public static void main(String[] args) {
        title("Java 8 - Theory Interview Questions");

        qa("What are the main features of Java 8?",
                "Lambda expressions, functional interfaces (java.util.function), method references,\n"
                        + "Stream API, default & static interface methods, Optional, new Date/Time API (java.time),\n"
                        + "CompletableFuture, Nashorn JS engine (removed in 15), Base64, StringJoiner,\n"
                        + "Metaspace replaces PermGen, HashMap treeification, parallel array sorting, repeatable annotations,\n"
                        + "type annotations, Collectors, ConcurrentHashMap bulk ops.");

        qa("Why was Java 8 a big release?",
                "It introduced functional programming to Java, enabling declarative and parallel data processing\n"
                        + "with far less boilerplate.");

        qa("What is Metaspace? How is it different from PermGen?",
                "Java 8 removed PermGen (fixed-size heap area for class metadata, frequent 'OutOfMemoryError: PermGen').\n"
                        + "Metaspace stores class metadata in native memory and grows automatically\n"
                        + "(cap with -XX:MaxMetaspaceSize). Interned strings & static vars moved to the heap.");

        qa("What is StringJoiner?", "Utility to build delimited strings with prefix/suffix (used by Collectors.joining).");
        java.util.StringJoiner sj = new java.util.StringJoiner(", ", "{", "}");
        sj.add("a").add("b").setEmptyValue("EMPTY");
        show("StringJoiner", sj);

        qa("What is Base64 support in Java 8?", "java.util.Base64 with basic, URL-safe and MIME encoders/decoders.");
        String encoded = java.util.Base64.getEncoder().encodeToString("interview".getBytes());
        show("encode", encoded);
        show("decode", new String(java.util.Base64.getDecoder().decode(encoded)));

        qa("Collection.stream() vs Collection.forEach() vs for loop?",
                "for-each/forEach: imperative iteration, good for side effects. Stream: declarative pipeline,\n"
                        + "lazy, composable, parallelisable; not always faster for small or simple loops.");

        qa("What is internal vs external iteration?",
                "External: you control the loop (for/iterator). Internal: the library iterates for you (forEach, streams),\n"
                        + "which enables optimisations like laziness and parallelism.");

        qa("Can we modify the source collection inside a stream?",
                "No - non-interference rule. Modifying the source during a pipeline can throw\n"
                        + "ConcurrentModificationException or give undefined results.");

        qa("What is the difference between Collection.removeIf and stream().filter?",
                "removeIf mutates the collection in place. filter creates a new stream; the source is untouched.");

        qa("What is a short-circuit operation?", "One that may finish without processing all elements: limit, findFirst, anyMatch...");
        show("first even > 10 in infinite stream",
                java.util.stream.Stream.iterate(1, i -> i + 1).filter(i -> i % 2 == 0 && i > 10).findFirst().get());

        qa("What does Collectors.groupingBy return by default?", "A HashMap<K, List<T>>.");
        Map<Boolean, List<Integer>> m = java.util.stream.IntStream.range(0, 6).boxed()
                .collect(Collectors.groupingBy(i -> i % 2 == 0));
        show("groupingBy(even)", m);

        qa("What is the difference between Stream.of(array) and Arrays.stream(array) for int[]?",
                "Stream.of(intArray) gives Stream<int[]> with ONE element. Arrays.stream(intArray) gives IntStream.");
        int[] arr = {1, 2, 3};
        show("Stream.of(int[]).count()", java.util.stream.Stream.of(arr).count());
        show("Arrays.stream(int[]).count()", java.util.Arrays.stream(arr).count());

        qa("What are repeatable annotations?", "@Repeatable lets the same annotation appear multiple times on one element.");

        qa("What is the difference between Iterator and Spliterator?",
                "Spliterator (Java 8) can split itself for parallel processing and reports characteristics\n"
                        + "(SIZED, ORDERED, DISTINCT...). Iterator is sequential only.");

        qa("What new methods did Java 8 add to Map / Collection / List?",
                "Map: getOrDefault, putIfAbsent, compute*, merge, forEach, replaceAll, remove(k,v).\n"
                        + "Collection: stream, parallelStream, removeIf, spliterator. Iterable: forEach. List: sort, replaceAll.");

        qa("What is the difference between peek and map?",
                "peek is for side effects/debugging and returns the same elements. map transforms them.");
    }
}
