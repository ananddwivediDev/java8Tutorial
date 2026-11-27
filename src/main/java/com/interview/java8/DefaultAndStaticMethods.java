package com.interview.java8;

import static com.interview.util.Printer.*;

/**
 * Topic: Java 8 default & static interface methods, resolution rules, Java 9 private methods.
 */
public class DefaultAndStaticMethods {

    interface Vehicle {
        String name();

        default String start() {                       // inherited by all implementors
            return name() + " starting " + sound();
        }

        private String sound() { return "vroom"; }     // Java 9: share code between defaults

        static Vehicle of(String name) {               // static factory, NOT inherited
            return () -> name;
        }
    }

    interface Electric {
        default String start() { return "silent start"; }
    }

    // Rule 1: class implementation wins over interface defaults
    static class Base {
        public String start() { return "Base class start wins"; }
    }

    static class Hybrid extends Base implements Vehicle, Electric {
        public String name() { return "Hybrid"; }
    }

    // Rule 3: ambiguity must be resolved explicitly
    static class Tesla implements Vehicle, Electric {
        public String name() { return "Tesla"; }

        @Override
        public String start() { return Electric.super.start() + " / " + Vehicle.super.start(); }
    }

    // Rule 2: more specific interface wins
    interface SportsVehicle extends Vehicle {
        @Override default String start() { return "sport mode start"; }
    }

    static class Ferrari implements Vehicle, SportsVehicle {
        public String name() { return "Ferrari"; }
    }

    public static void main(String[] args) {
        title("Default & Static Interface Methods");

        show("Vehicle.of(\"Bike\").start()", Vehicle.of("Bike").start());
        show("Hybrid (class wins)", new Hybrid().start());
        show("Tesla (explicit X.super.m())", new Tesla().start());
        show("Ferrari (more specific interface wins)", new Ferrari().start());

        section("Interview questions");
        qa("Why were default methods introduced?",
                "To add methods to existing interfaces (e.g. Collection.stream(), Iterable.forEach(),\n"
                        + "List.sort()) without breaking millions of existing implementations.");
        qa("What are the resolution rules for conflicting default methods?",
                "1. Class or superclass method wins over any interface default.\n"
                        + "2. Otherwise the most specific (sub-)interface wins.\n"
                        + "3. Otherwise the class must override and may choose with Interface.super.method().");
        qa("Can a default method override Object's equals/hashCode/toString?",
                "No - compile error. Class methods always win, so it would be pointless.");
        qa("Are static interface methods inherited?",
                "No. Call them via the interface name only: Vehicle.of(...), Comparator.naturalOrder().");
        qa("Abstract class vs interface after Java 8?",
                "Interfaces can now have behaviour but still no instance state or constructors.\n"
                        + "Use abstract classes when you need shared state / protected members / constructors.");
    }
}
