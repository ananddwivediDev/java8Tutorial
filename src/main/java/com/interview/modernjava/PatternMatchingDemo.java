package com.interview.modernjava;

import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: pattern matching for instanceof (Java 16, final), switch expressions with yield (Java 14),
 * and how Java 21 extends this with switch patterns / record patterns.
 *
 * This project targets Java 17, so the Java 21 syntax is shown in comments and in the answers,
 * and the runnable code uses the Java 17 equivalent (instanceof patterns).
 */
public class PatternMatchingDemo {

    record Point(int x, int y) { }
    record Line(Point start, Point end) { }
    sealed interface Expr permits Num, Add, Mul { }
    record Num(int value) implements Expr { }
    record Add(Expr left, Expr right) implements Expr { }
    record Mul(Expr left, Expr right) implements Expr { }

    /*
     * Java 21 version of describe():
     *
     *   return switch (o) {
     *       case null                    -> "null value";
     *       case Integer i when i > 100  -> "big integer " + i;
     *       case Integer i               -> "integer " + i;
     *       case String s when s.isBlank() -> "blank string";
     *       case String s                -> "string of length " + s.length();
     *       case Point(int x, int y) when x == y -> "point on diagonal " + x;
     *       case Point(var x, var y)     -> "point " + x + "," + y;
     *       case Line(Point(var x1, var y1), Point(var x2, var y2)) -> "line ...";
     *       default                      -> "other";
     *   };
     */
    static String describe(Object o) {
        if (o == null) return "null value";
        if (o instanceof Integer i && i > 100) return "big integer " + i;
        if (o instanceof Integer i) return "integer " + i;
        if (o instanceof String s && s.isBlank()) return "blank string";
        if (o instanceof String s) return "string of length " + s.length();
        if (o instanceof Point p && p.x() == p.y()) return "point on diagonal " + p.x();
        if (o instanceof Point p) return "point " + p.x() + "," + p.y();
        if (o instanceof Line l) {
            Point a = l.start(), b = l.end();
            return "line length " + String.format("%.2f", Math.hypot(b.x() - a.x(), b.y() - a.y()));
        }
        if (o instanceof int[] arr) return "int array of " + arr.length;
        return "other: " + o.getClass().getSimpleName();
    }

    /*
     * Java 21 version with record patterns (no casts, exhaustive, no default):
     *
     *   return switch (e) {
     *       case Num(int v)          -> v;
     *       case Add(Expr l, Expr r) -> eval(l) + eval(r);
     *       case Mul(Expr l, Expr r) -> eval(l) * eval(r);
     *   };
     */
    static int eval(Expr e) {
        if (e instanceof Num n) return n.value();
        if (e instanceof Add a) return eval(a.left()) + eval(a.right());
        if (e instanceof Mul m) return eval(m.left()) * eval(m.right());
        throw new IllegalStateException("unknown expression " + e);
    }

    public static void main(String[] args) {
        title("Pattern Matching (instanceof in Java 16/17, switch patterns in Java 21)");

        section("instanceof pattern (Java 16)");
        Object obj = "Hello Patterns";
        // old way: if (obj instanceof String) { String s = (String) obj; ... }
        if (obj instanceof String s && s.length() > 5) {
            show("bound variable s", s.toUpperCase());
        }
        if (!(obj instanceof Integer n)) {
            line("not an Integer (n is only in scope when the match succeeds)");
        }

        section("Type tests with guards using instanceof patterns");
        List<Object> inputs = List.of(7, 500, "", "abc", new Point(3, 3), new Point(1, 2),
                new Line(new Point(0, 0), new Point(3, 4)), new int[5], 2.5);
        for (Object in : inputs) line(describe(in));
        line(describe(null));

        section("Expression evaluator over a sealed interface");
        Expr expr = new Add(new Num(2), new Mul(new Num(3), new Num(4)));   // 2 + 3 * 4
        show("eval(2 + 3*4)", eval(expr));

        section("switch expression with yield (Java 14)");
        String grade = "B";
        int points = switch (grade) {
            case "A" -> 10;
            case "B" -> {
                int base = 7;
                yield base + 1;            // yield returns a value from a block
            }
            default -> 0;
        };
        show("points for B", points);

        section("Interview questions");
        qa("What is pattern matching for instanceof?",
                "Combines the type test and cast: if (o instanceof String s) - s is in scope only where the match\n"
                        + "is certain (also usable with && in the same condition). Final in Java 16.");
        qa("What does pattern matching for switch add (Java 21)?",
                "Switch on any type with type patterns (case String s), 'when' guards, record deconstruction,\n"
                        + "'case null', and compiler-checked exhaustiveness for sealed hierarchies.\n"
                        + "It was a preview feature in Java 17-20 (needs --enable-preview there).");
        qa("What are record patterns?",
                "Java 21: deconstruct a record in the pattern itself: case Point(int x, int y) - can be nested.");
        qa("Why does order of case labels matter in pattern switches?",
                "A more general pattern before a specific one 'dominates' it -> compile error.");
        qa("Arrow (->) vs colon (:) case labels?",
                "Arrow: no fall-through, single expression/block/throw. Colon: classic fall-through semantics.");
        qa("What is yield?", "Returns a value from a block inside a switch expression.");
    }
}
