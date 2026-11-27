package com.interview.oop;

import java.util.ArrayList;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: static members, static nested classes, final variables / methods / classes, blank final,
 * effectively final.
 */
public class StaticAndFinalDemo {

    static int staticCounter = 0;        // one copy per class
    int instanceCounter = 0;             // one copy per object

    static final double PI = 3.14159;    // compile-time constant
    final int blankFinal;                // blank final - must be assigned in every constructor
    static final List<String> CONSTANT_LIST = new ArrayList<>();   // reference fixed, content mutable

    StaticAndFinalDemo(int value) {
        this.blankFinal = value;
        staticCounter++;
        instanceCounter++;
    }

    static String utility() {
        // return instanceCounter;   -> compile error: static context cannot access instance members
        return "static methods use only static data (or objects passed in)";
    }

    static final class CannotExtend { }  // like String, Integer

    static class Base {
        final String locked() { return "final method - cannot be overridden"; }
    }

    public static void main(String[] args) {
        title("static & final");

        section("static vs instance variable");
        StaticAndFinalDemo a = new StaticAndFinalDemo(1);
        StaticAndFinalDemo b = new StaticAndFinalDemo(2);
        show("staticCounter (shared)", staticCounter);
        show("a.instanceCounter", a.instanceCounter);
        show("b.instanceCounter", b.instanceCounter);
        show("a.blankFinal / b.blankFinal", a.blankFinal + " / " + b.blankFinal);
        show("utility()", utility());

        section("final reference vs final object");
        CONSTANT_LIST.add("can still add");
        show("CONSTANT_LIST", CONSTANT_LIST);
        // CONSTANT_LIST = new ArrayList<>(); -> compile error

        section("final parameter & effectively final (used by lambdas)");
        int effectivelyFinal = 10;                 // never reassigned
        Runnable r = () -> line("lambda captured " + effectivelyFinal);
        r.run();

        section("static method call on null reference");
        StaticAndFinalDemo nullRef = null;
        show("nullRef.utility() works (resolved by type)", nullRef.utility() != null);

        section("final method");
        show("Base.locked()", new Base().locked());

        section("Interview questions");
        qa("Can we override a static method?", "No, it's hidden. Static methods are bound at compile time.");
        qa("Can static methods access instance variables?",
                "Not directly - there is no 'this'. They need an object reference.");
        qa("Why is main() static?", "So the JVM can invoke it without creating an instance of the class.");
        qa("What is a static nested class vs inner class?",
                "Static nested has no reference to outer instance; inner (non-static) class holds an implicit\n"
                        + "reference to the outer object (can cause memory leaks).");
        qa("What are the uses of final?",
                "final variable: assign once. final method: can't override. final class: can't extend.\n"
                        + "final parameter: can't reassign in method.");
        qa("Can a final variable be initialised later?",
                "Yes: a blank final instance field in each constructor (or instance block), a static blank final in a static block.");
        qa("What is 'effectively final'?",
                "A local variable never reassigned after initialisation; lambdas and anonymous/local classes\n"
                        + "can capture only final or effectively final locals (Java 8).");
        qa("Can an abstract class be final?", "No - contradiction (abstract needs subclassing).");
        qa("When are static variables initialised and where are they stored?",
                "On class initialisation (first active use). Stored with the class (heap / Metaspace class data since Java 8).");
    }
}
