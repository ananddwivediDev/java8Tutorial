package com.interview.modernjava;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.interview.util.Printer.*;

/**
 * Topic: smaller but frequently asked features from Java 9 to 17
 * (collection factories, var, new String/Files/Optional/Stream methods, Process API, etc.).
 */
public class Java9To17Features {

    public static void main(String[] args) throws IOException {
        title("Java 9 - 17 Feature Tour");

        section("Java 9: immutable collection factories");
        List<String> list = List.of("a", "b");
        Set<Integer> set = Set.of(1, 2, 3);
        Map<String, Integer> map = Map.of("one", 1, "two", 2);
        Map<String, Integer> big = Map.ofEntries(Map.entry("k1", 1), Map.entry("k2", 2));
        show("List.of / Set.of / Map.of / ofEntries", list + " " + set.size() + " " + map.size() + " " + big.size());

        section("Java 9: Stream & Optional improvements");
        show("takeWhile", Stream.of(1, 2, 3, 10, 4).takeWhile(n -> n < 5).toList());
        show("iterate with predicate", Stream.iterate(1, n -> n <= 16, n -> n * 2).toList());
        show("Optional.stream", Optional.of("x").stream().count());

        section("Java 9: Process API");
        ProcessHandle self = ProcessHandle.current();
        show("current pid > 0", self.pid() > 0);

        section("Java 10: var + copyOf + toUnmodifiableList");
        var names = new java.util.ArrayList<>(List.of("Zed", "Amy"));
        var copy = List.copyOf(names);
        names.add("Bob");
        show("List.copyOf is a snapshot", copy);
        show("Collectors.toUnmodifiableList", names.stream().collect(Collectors.toUnmodifiableList()));
        show("Optional.orElseThrow()", Optional.of(5).orElseThrow());

        section("Java 11: String & Files helpers, Predicate.not");
        show("\" \".isBlank()", " ".isBlank());
        show("\"  x  \".strip()", "[" + "  x  ".strip() + "]");
        show("\"ab\".repeat(3)", "ab".repeat(3));
        show("\"a\\nb\".lines()", "a\nb".lines().toList());
        Path tmp = Files.createTempFile("java11", ".txt");
        Files.writeString(tmp, "hello from Files.writeString");
        show("Files.readString", Files.readString(tmp));
        Files.deleteIfExists(tmp);
        show("Predicate.not", Stream.of("a", " ", "b").filter(java.util.function.Predicate.not(String::isBlank)).toList());
        show("toArray(String[]::new) via Collection.toArray(IntFunction)", list.toArray(String[]::new).length);
        line("java.net.http.HttpClient became standard; run single-file programs with: java Hello.java");

        section("Java 12: Collectors.teeing, String.indent/transform, switch expressions (preview)");
        show("transform", "java".transform(s -> s + "!"));
        System.out.print("  indent(4): " + "x".indent(4));

        section("Java 14: switch expressions (final), helpful NPE messages");
        int day = 6;
        String kind = switch (day) {
            case 6, 7 -> "weekend";
            default -> "weekday";
        };
        show("switch expression", kind);

        section("Java 15: text blocks; Java 16: records, instanceof patterns, Stream.toList()");
        String json = """
                {"lang": "Java", "version": 21}""";
        show("text block", json);
        Object o = "pattern";
        if (o instanceof String s && s.length() > 3) show("instanceof pattern", s.toUpperCase());

        section("Java 17: sealed classes (see SealedClassesDemo), strong encapsulation of JDK internals");
        show("Java version running this", Runtime.version());

        section("Interview questions");
        qa("Most important features by LTS version?",
                "Java 8  : lambdas, streams, Optional, java.time, default methods, CompletableFuture\n"
                        + "Java 11 : var in lambdas, String methods, HttpClient, Files.readString, single-file launch, ZGC (exp)\n"
                        + "Java 17 : sealed classes, records, pattern matching instanceof, text blocks, switch expressions\n"
                        + "Java 21 : virtual threads, record patterns, pattern matching for switch, sequenced collections,\n"
                        + "          generational ZGC, string templates (preview, later dropped)");
        qa("What is var? Limitations?",
                "Local variable type inference (Java 10). Only for local variables with initialiser, for-loops, lambdas (11).\n"
                        + "Not for fields, method params, return types; can't be null-initialised; type is still static.");
        qa("List.of vs Arrays.asList vs Collections.unmodifiableList?",
                "List.of: immutable, no nulls. Arrays.asList: fixed-size, writable view of array, nulls OK.\n"
                        + "unmodifiableList: read-only view of a list that can still change underneath.");
        qa("strip() vs trim()?", "trim removes chars <= U+0020; strip is Unicode-aware (removes all whitespace per Character.isWhitespace).");
        qa("What is JShell?", "Java 9 REPL for trying snippets interactively: run 'jshell'.");
    }
}
