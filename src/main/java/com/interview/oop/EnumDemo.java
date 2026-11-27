package com.interview.oop;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import static com.interview.util.Printer.*;

/**
 * Topic: enums with fields, constructors, abstract methods, switch, EnumMap/EnumSet, valueOf.
 */
public class EnumDemo {

    enum Planet {
        MERCURY(3.303e+23, 2.4397e6),
        EARTH(5.976e+24, 6.37814e6);

        private final double mass, radius;

        Planet(double mass, double radius) {       // constructor is implicitly private
            this.mass = mass;
            this.radius = radius;
        }

        double surfaceGravity() { return 6.67300E-11 * mass / (radius * radius); }
    }

    // constant-specific method bodies
    enum Operation {
        PLUS("+") { int apply(int a, int b) { return a + b; } },
        MINUS("-") { int apply(int a, int b) { return a - b; } },
        TIMES("*") { int apply(int a, int b) { return a * b; } };

        private final String symbol;
        Operation(String symbol) { this.symbol = symbol; }
        abstract int apply(int a, int b);
    }

    enum Day { MON, TUE, WED, THU, FRI, SAT, SUN }

    // enum implementing interface
    interface Greeter { String greet(); }

    enum Language implements Greeter {
        EN { public String greet() { return "Hello"; } },
        HI { public String greet() { return "Namaste"; } }
    }

    public static void main(String[] args) {
        title("Enums");

        section("Enum with fields and methods");
        for (Planet p : Planet.values()) {
            show(p.name() + " gravity", String.format("%.2f", p.surfaceGravity()));
        }

        section("Constant-specific behaviour");
        for (Operation op : Operation.values()) {
            show("6 " + op.symbol + " 3", op.apply(6, 3));
        }

        section("name, ordinal, valueOf, compareTo");
        Day d = Day.valueOf("WED");
        show("valueOf(\"WED\")", d);
        show("ordinal()", d.ordinal());
        show("WED.compareTo(MON)", d.compareTo(Day.MON));
        try {
            Day.valueOf("wed");
        } catch (IllegalArgumentException e) {
            show("valueOf(\"wed\")", "IllegalArgumentException (case-sensitive)");
        }

        section("Enum in switch expression");
        String type = switch (d) {
            case SAT, SUN -> "Weekend";
            default -> "Weekday";
        };
        show("WED is", type);

        section("EnumSet and EnumMap");
        EnumSet<Day> weekend = EnumSet.of(Day.SAT, Day.SUN);
        show("weekend", weekend);
        show("complementOf(weekend)", EnumSet.complementOf(weekend));
        show("range(TUE, THU)", EnumSet.range(Day.TUE, Day.THU));
        Map<Day, String> schedule = new EnumMap<>(Day.class);
        schedule.put(Day.FRI, "Deploy");
        schedule.put(Day.MON, "Planning");
        show("EnumMap (ordinal order)", schedule);

        section("Enum implementing interface");
        for (Language l : Language.values()) show(l.name(), l.greet());

        section("Interview questions");
        qa("Can enums have constructors? Can we call them?",
                "Yes, but they are implicitly private; constants are created once by the JVM when the enum loads.");
        qa("Can an enum extend a class / implement an interface?",
                "Cannot extend (already extends java.lang.Enum). Can implement interfaces.");
        qa("Why is enum the best way to implement a Singleton?",
                "JVM guarantees one instance, thread-safe, and it's safe against reflection and serialization attacks.");
        qa("Is == safe for comparing enums?", "Yes, each constant is a singleton; == is null-safe and fast.");
        qa("Why use EnumMap / EnumSet?",
                "Array / bit-vector based: very fast, compact, keep natural ordinal order.");
        qa("Can enums be used in switch?", "Yes, use constant names without the enum type prefix (classic switch).");
    }
}
