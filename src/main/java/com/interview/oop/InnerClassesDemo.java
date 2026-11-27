package com.interview.oop;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

import static com.interview.util.Printer.*;

/**
 * Topic: 4 kinds of nested classes - static nested, inner (member), local, anonymous.
 */
public class InnerClassesDemo {

    private String outerField = "outer secret";
    private static String staticField = "static outer";

    // 1. Static nested class - no outer instance needed
    static class StaticNested {
        String show() { return "StaticNested sees " + staticField; }
    }

    // 2. Inner (member) class - bound to an outer instance, can see private members
    class Inner {
        private String outerField = "inner shadow";

        String show() {
            return "Inner sees " + InnerClassesDemo.this.outerField + " and own '" + this.outerField + "'";
        }
    }

    // inner class used as a real-world iterator
    static class Range implements Iterable<Integer> {
        private final int from, to;
        Range(int from, int to) { this.from = from; this.to = to; }

        @Override
        public Iterator<Integer> iterator() {
            // 3. Local class - declared inside a method
            class RangeIterator implements Iterator<Integer> {
                int current = from;
                @Override public boolean hasNext() { return current <= to; }
                @Override public Integer next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return current++;
                }
            }
            return new RangeIterator();
        }
    }

    public static void main(String[] args) {
        title("Nested & Inner Classes");

        section("1. Static nested class");
        StaticNested nested = new StaticNested();
        line(nested.show());

        section("2. Inner class (needs outer instance)");
        InnerClassesDemo outer = new InnerClassesDemo();
        InnerClassesDemo.Inner inner = outer.new Inner();
        line(inner.show());

        section("3. Local class (custom Iterator)");
        StringBuilder sb = new StringBuilder();
        for (int n : new Range(1, 5)) sb.append(n).append(' ');
        line(sb.toString().trim());

        section("4. Anonymous class vs lambda");
        Comparator<String> anon = new Comparator<>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }

            @Override
            public String toString() { return "anonymous: this = the anonymous object"; }
        };
        Comparator<String> lambda = Comparator.comparingInt(String::length);
        show("anon.compare(\"aa\",\"b\")", anon.compare("aa", "b"));
        show("lambda.compare(\"aa\",\"b\")", lambda.compare("aa", "b"));
        line(anon);

        section("Interview questions");
        qa("What kinds of nested classes exist?",
                "Static nested, inner (non-static member), local (in a method), anonymous (no name, inline).");
        qa("Why can inner classes cause memory leaks?",
                "Each inner/anonymous instance holds a hidden reference to the outer object, keeping it alive\n"
                        + "(classic Android/listener leak). Prefer static nested classes when outer state isn't needed.");
        qa("Anonymous class vs lambda?",
                "Anonymous class: can implement interfaces with many methods or extend classes, has its own 'this',\n"
                        + "creates a .class file. Lambda: only functional interfaces, 'this' is the enclosing instance,\n"
                        + "compiled with invokedynamic (no extra class file).");
        qa("Can an inner class have static members?",
                "Before Java 16 only static final constants. Since Java 16 inner classes may declare static members.");
        qa("How do you access the outer class field shadowed by an inner field?", "OuterClass.this.field");
    }
}
