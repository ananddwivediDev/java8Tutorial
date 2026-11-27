package com.interview.modernjava;

import java.util.List;
import java.util.Objects;

import static com.interview.util.Printer.*;

/**
 * Topic: records (Java 16) - compact constructor validation, static factories, nested records,
 * implementing interfaces, immutability limits.
 */
public class RecordsDemo {

    // canonical record: final fields, accessors, equals/hashCode/toString generated
    record Point(int x, int y) { }

    // compact constructor for validation / normalisation
    record Email(String value) {
        Email {
            Objects.requireNonNull(value, "email required");
            if (!value.contains("@")) throw new IllegalArgumentException("invalid email: " + value);
            value = value.toLowerCase();        // reassigning the parameter before field assignment
        }
    }

    // extra methods, static members, custom constructor delegating to canonical
    record Range(int start, int end) implements Comparable<Range> {
        static final Range EMPTY = new Range(0, 0);

        Range {
            if (start > end) throw new IllegalArgumentException("start > end");
        }

        Range(int end) { this(0, end); }

        int length() { return end - start; }

        static Range of(int s, int e) { return new Range(s, e); }

        @Override
        public int compareTo(Range o) { return Integer.compare(length(), o.length()); }
    }

    // shallow immutability: the list itself can be mutable unless copied
    record Team(String name, List<String> members) {
        Team {
            members = List.copyOf(members);     // defensive copy makes it truly immutable
        }
    }

    // generic record
    record Pair<A, B>(A first, B second) { }

    public static void main(String[] args) {
        title("Records (Java 16)");

        section("Generated members");
        Point p1 = new Point(1, 2), p2 = new Point(1, 2);
        show("toString", p1);
        show("accessor x()", p1.x());
        show("equals", p1.equals(p2));
        show("hashCode equal", p1.hashCode() == p2.hashCode());

        section("Compact constructor validation");
        show("Email normalised", new Email("Asha@Example.COM"));
        try {
            new Email("not-an-email");
        } catch (IllegalArgumentException e) {
            show("invalid", e.getMessage());
        }

        section("Methods, statics, extra constructors");
        Range r = new Range(10);
        show("new Range(10)", r + " length=" + r.length());
        show("Range.EMPTY", Range.EMPTY);
        show("compareTo", Range.of(0, 5).compareTo(Range.of(0, 3)));

        section("Defensive copy for collections");
        List<String> members = new java.util.ArrayList<>(List.of("a", "b"));
        Team team = new Team("core", members);
        members.add("hacker");
        show("team members after external change", team.members());

        section("Generic record + local record");
        Pair<String, Integer> pair = new Pair<>("age", 30);
        show("pair", pair);
        record Temp(String city, double celsius) { }     // local record (implicitly static)
        show("local record", new Temp("Pune", 31.5));

        section("Interview questions");
        qa("What is a record?",
                "A concise, transparent, shallowly immutable data carrier. The compiler generates private final fields,\n"
                        + "canonical constructor, accessors (x(), not getX()), equals, hashCode and toString.");
        qa("Can records extend classes? Be extended?",
                "Records implicitly extend java.lang.Record and are final: they can't extend classes or be subclassed,\n"
                        + "but they can implement interfaces.");
        qa("Can records have instance fields?", "No extra instance fields - only static fields. Methods and nested types are allowed.");
        qa("What is a compact constructor?",
                "Constructor without parameter list used for validation/normalisation; fields are assigned automatically after it.");
        qa("Are records immutable?",
                "Shallowly: fields are final but referenced objects (like a List) may be mutable - copy them defensively.");
        qa("Record vs Lombok @Value / POJO?",
                "Records are language-level, no setters, fixed accessor names, can't be JPA entities (need no-arg ctor\n"
                        + "and mutability), great for DTOs, keys, value objects, and pattern matching (record patterns).");
    }
}
