package com.interview.java8;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.interview.util.Printer.*;

/**
 * Topic: Optional creation, orElse vs orElseGet, map/flatMap/filter, Java 9-11 additions, anti-patterns.
 */
public class OptionalDemo {

    record Address(String city) { }
    record User(String name, Address address) { }

    static final Map<Integer, User> USERS = Map.of(
            1, new User("Asha", new Address("Pune")),
            2, new User("Ravi", null));

    static Optional<User> findUser(int id) {
        return Optional.ofNullable(USERS.get(id));
    }

    static String expensiveDefault() {
        line("   expensiveDefault() called!");
        return "default";
    }

    public static void main(String[] args) {
        title("Optional (Java 8)");

        section("Creating");
        Optional<String> present = Optional.of("value");
        Optional<String> empty = Optional.empty();
        Optional<String> nullable = Optional.ofNullable(null);
        show("of", present);
        show("empty", empty);
        show("ofNullable(null)", nullable);
        try {
            Optional.of(null);
        } catch (NullPointerException e) {
            show("Optional.of(null)", "NullPointerException");
        }

        section("Getting values");
        show("orElse", empty.orElse("fallback"));
        show("orElseGet", empty.orElseGet(() -> "lazy fallback"));
        try {
            empty.orElseThrow(() -> new IllegalArgumentException("not found"));
        } catch (IllegalArgumentException e) {
            show("orElseThrow(supplier)", e.getMessage());
        }
        try {
            empty.get();
        } catch (java.util.NoSuchElementException e) {
            show("empty.get()", "NoSuchElementException - avoid get()!");
        }

        section("orElse vs orElseGet (orElse is ALWAYS evaluated)");
        line("present.orElse(expensiveDefault()):");
        present.orElse(expensiveDefault());
        line("present.orElseGet(OptionalDemo::expensiveDefault):");
        present.orElseGet(OptionalDemo::expensiveDefault);
        line("   (not called)");

        section("Transforming: map, flatMap, filter - safe navigation");
        show("user 1 city", findUser(1).map(User::address).map(Address::city).orElse("unknown"));
        show("user 2 city (null address)", findUser(2).map(User::address).map(Address::city).orElse("unknown"));
        show("user 9 city (no user)", findUser(9).map(User::address).map(Address::city).orElse("unknown"));
        show("filter(name starts with A)", findUser(1).filter(u -> u.name().startsWith("A")).isPresent());
        Optional<Optional<String>> nestedOpt = present.map(Optional::of);
        show("map(Optional::of) gives nested", nestedOpt);
        show("flatMap(Optional::of) flattens", present.flatMap(Optional::of));

        section("Consuming");
        present.ifPresent(v -> line("ifPresent: " + v));
        empty.ifPresentOrElse(v -> line("never"), () -> line("ifPresentOrElse: empty branch (Java 9)"));
        show("isEmpty() (Java 11)", empty.isEmpty());
        show("or() (Java 9)", empty.or(() -> Optional.of("alternative")).get());
        show("stream() (Java 9)", List.of(present, empty, Optional.of("x")).stream()
                .flatMap(Optional::stream).toList());
        show("orElseThrow() no-arg (Java 10)", present.orElseThrow());

        section("Interview questions");
        qa("What problem does Optional solve?",
                "Makes 'value may be absent' explicit in the API (return type) and reduces NullPointerExceptions\n"
                        + "with a fluent, null-safe chain (map/flatMap/filter/orElse).");
        qa("orElse vs orElseGet?",
                "orElse(value) evaluates its argument even when the Optional is present.\n"
                        + "orElseGet(supplier) is lazy - use it for expensive defaults (DB call, object creation).");
        qa("Optional.of vs Optional.ofNullable?", "of throws NPE on null; ofNullable returns Optional.empty().");
        qa("Optional best practices / anti-patterns?",
                "Use as a RETURN type only. Don't use for fields, method parameters, collections (return empty list),\n"
                        + "or serialisable classes (Optional isn't Serializable). Avoid isPresent()+get(); prefer map/orElse.\n"
                        + "Never return null from a method that returns Optional.");
        qa("map vs flatMap on Optional?",
                "map wraps the result in Optional; use flatMap when the function already returns an Optional.");
        qa("Are there primitive Optionals?", "OptionalInt, OptionalLong, OptionalDouble (e.g. from IntStream.max()).");
    }
}
