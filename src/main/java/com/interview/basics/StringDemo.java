package com.interview.basics;

import static com.interview.util.Printer.*;

/**
 * Topic: String immutability, String pool, ==, equals, intern, StringBuilder vs StringBuffer.
 */
public class StringDemo {

    public static void main(String[] args) {
        title("Strings");

        section("String pool and ==");
        String a = "java";
        String b = "java";
        String c = new String("java");
        String d = c.intern();
        show("a == b (both literals from pool)", a == b);
        show("a == c (new creates heap object)", a == c);
        show("a.equals(c)", a.equals(c));
        show("a == c.intern()", a == d);

        section("Compile-time constant concatenation");
        String s1 = "ja" + "va";        // folded by compiler -> pooled
        String part = "ja";
        String s2 = part + "va";        // computed at runtime -> new object
        final String finalPart = "ja";
        String s3 = finalPart + "va";   // final constant -> folded at compile time
        show("\"ja\" + \"va\" == a", s1 == a);
        show("part + \"va\" == a", s2 == a);
        show("finalPart + \"va\" == a", s3 == a);

        section("Immutability");
        String original = "hello";
        String upper = original.toUpperCase();
        show("original", original);
        show("upper", upper);
        String concat = original.concat(" world");
        show("original after concat", original);
        show("concat result", concat);

        section("StringBuilder vs StringBuffer");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            builder.append(i).append(',');
        }
        builder.setLength(builder.length() - 1);
        show("StringBuilder", builder);
        show("reverse()", new StringBuilder("racecar level").reverse());
        StringBuffer buffer = new StringBuffer("thread-safe");
        buffer.insert(0, "synchronized ");
        show("StringBuffer", buffer);

        section("Useful String methods");
        String text = "  Java Interview Prep  ";
        show("trim()", "[" + text.trim() + "]");
        show("strip() (Java 11, unicode aware)", "[" + text.strip() + "]");
        show("isBlank() (Java 11)", "   ".isBlank());
        show("repeat(3) (Java 11)", "ab".repeat(3));
        show("lines().count() (Java 11)", "a\nb\nc".lines().count());
        show("split(\",\")", java.util.Arrays.toString("a,b,,c".split(",")));
        show("String.join", String.join("-", "2026", "11", "27"));
        show("chars().filter(vowel).count()",
                "interview".chars().filter(ch -> "aeiou".indexOf(ch) >= 0).count());
        show("formatted() (Java 15)", "%s is %d years".formatted("Java", 31));
        show("compareTo(\"apple\",\"banana\")", "apple".compareTo("banana"));
        show("equalsIgnoreCase", "JAVA".equalsIgnoreCase("java"));

        section("Interview questions");
        qa("Why is String immutable in Java?",
                "1. String pool: shared literals would break if one reference could change them.\n"
                        + "2. Security: class names, file paths, URLs, DB credentials can't be altered after checks.\n"
                        + "3. Thread safety: immutable objects can be shared freely.\n"
                        + "4. hashCode caching: safe as HashMap key, hash computed once.");
        qa("How many objects are created by: String s = new String(\"abc\");",
                "Up to two: one \"abc\" in the String pool (if not already there) and one on the heap.");
        qa("String vs StringBuilder vs StringBuffer?",
                "String: immutable, thread-safe.\n"
                        + "StringBuilder: mutable, NOT synchronized, fastest (Java 5).\n"
                        + "StringBuffer: mutable, synchronized methods, slower legacy class.");
        qa("Why is char[] preferred over String for passwords?",
                "A String stays in memory (and possibly the pool) until GC; a char[] can be wiped with Arrays.fill.");
        qa("What does intern() do?",
                "Returns the canonical pooled instance; adds the string to the pool if absent.");
        qa("Where is the String pool located?",
                "Since Java 7 it lives in the main heap (earlier in PermGen), so pooled strings can be GC'd.");
        qa("Is string concatenation with + in a loop bad?",
                "Yes, each iteration creates a new String. Use StringBuilder. (Outside loops, javac already\n"
                        + "optimises + using StringBuilder / invokedynamic StringConcatFactory since Java 9.)");
        qa("Can we use String in switch?", "Yes, since Java 7. It uses hashCode() then equals().");
    }
}
