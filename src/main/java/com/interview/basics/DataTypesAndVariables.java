package com.interview.basics;

import static com.interview.util.Printer.*;

/**
 * Topic: primitive types, ranges, defaults, casting, overflow, literals, var.
 */
public class DataTypesAndVariables {

    // instance fields get default values; local variables do NOT (must be initialised)
    static int defaultInt;
    static boolean defaultBoolean;
    static double defaultDouble;
    static char defaultChar;
    static String defaultReference;

    public static void main(String[] args) {
        title("Data Types & Variables");

        section("8 primitive types and their sizes");
        show("byte   (8 bit) ", Byte.MIN_VALUE + " .. " + Byte.MAX_VALUE);
        show("short  (16 bit)", Short.MIN_VALUE + " .. " + Short.MAX_VALUE);
        show("int    (32 bit)", Integer.MIN_VALUE + " .. " + Integer.MAX_VALUE);
        show("long   (64 bit)", Long.MIN_VALUE + " .. " + Long.MAX_VALUE);
        show("float  (32 bit)", Float.MIN_VALUE + " .. " + Float.MAX_VALUE);
        show("double (64 bit)", Double.MIN_VALUE + " .. " + Double.MAX_VALUE);
        show("char   (16 bit)", (int) Character.MIN_VALUE + " .. " + (int) Character.MAX_VALUE);
        show("boolean        ", "true / false (size is JVM dependent)");

        section("Default values of fields");
        show("int", defaultInt);
        show("boolean", defaultBoolean);
        show("double", defaultDouble);
        show("char (as int)", (int) defaultChar);
        show("reference", defaultReference);

        section("Widening (implicit) and narrowing (explicit) casting");
        int i = 100;
        long l = i;            // widening - automatic
        double d = l;          // widening - automatic
        show("int -> long -> double", d);
        double pi = 3.99;
        int truncated = (int) pi;   // narrowing - decimal part is dropped, not rounded
        show("(int) 3.99", truncated);
        int big = 130;
        byte b = (byte) big;        // 130 doesn't fit in byte -> wraps around
        show("(byte) 130", b);

        section("Integer overflow is silent");
        int max = Integer.MAX_VALUE;
        show("Integer.MAX_VALUE + 1", max + 1);
        try {
            Math.addExact(max, 1);
        } catch (ArithmeticException e) {
            show("Math.addExact(MAX, 1)", "throws " + e.getMessage());
        }

        section("Floating point is not exact");
        show("0.1 + 0.2", 0.1 + 0.2);
        show("0.1 + 0.2 == 0.3", (0.1 + 0.2) == 0.3);
        show("BigDecimal(\"0.1\").add(\"0.2\")",
                new java.math.BigDecimal("0.1").add(new java.math.BigDecimal("0.2")));
        show("1.0 / 0", 1.0 / 0);
        show("0.0 / 0", 0.0 / 0);

        section("Literals");
        int binary = 0b1010;
        int octal = 012;
        int hex = 0xFF;
        long million = 1_000_000L;   // underscores allowed since Java 7
        show("0b1010", binary);
        show("012 (octal)", octal);
        show("0xFF", hex);
        show("1_000_000L", million);

        section("char arithmetic");
        char c = 'A';
        c += 2;                      // compound assignment does implicit cast
        show("'A' + 2 (compound)", c);
        show("'A' + 2 (expression)", 'A' + 2);   // promoted to int

        section("var (Java 10 local variable type inference)");
        var list = new java.util.ArrayList<String>();
        list.add("var works only for local variables");
        show("var list type", list.getClass().getSimpleName());

        section("Interview questions");
        qa("Is Java pass-by-value or pass-by-reference?",
                "Always pass-by-value. For objects, the VALUE of the reference is copied,\n"
                        + "so you can mutate the object but cannot make the caller's variable point elsewhere.");
        demoPassByValue();
        qa("Why is 'byte b = 10; b = b + 1;' a compile error but 'b += 1' is fine?",
                "b + 1 is promoted to int. Compound operators (+=, -=) include an implicit narrowing cast.");
        qa("What is the default value of a local variable?",
                "None. Local variables must be definitely assigned before use or the code won't compile.");
        qa("Difference between int and Integer?",
                "int is a primitive (no null, stored by value). Integer is a wrapper object\n"
                        + "(can be null, usable in collections/generics, has methods, cached for -128..127).");
        qa("Why use BigDecimal for money?",
                "float/double are binary fractions and cannot represent 0.1 exactly; BigDecimal is exact decimal.");
    }

    static void demoPassByValue() {
        StringBuilder sb = new StringBuilder("original");
        modify(sb);
        show("after modify(sb)", sb);   // mutation is visible
        reassign(sb);
        show("after reassign(sb)", sb); // reassignment is NOT visible
    }

    static void modify(StringBuilder sb) {
        sb.append(" + mutated");
    }

    static void reassign(StringBuilder sb) {
        sb = new StringBuilder("brand new");   // only the local copy of the reference changes
    }
}
