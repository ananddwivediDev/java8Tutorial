package com.interview.modernjava;

import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: sealed classes and interfaces (Java 17), permits, final / sealed / non-sealed subclasses,
 * exhaustive switch.
 */
public class SealedClassesDemo {

    // only the listed types may implement Shape
    sealed interface Shape permits Circle, Square, Rectangle { }

    record Circle(double radius) implements Shape { }            // records are implicitly final

    record Square(double side) implements Shape { }

    static non-sealed class Rectangle implements Shape {          // open for further extension
        final double w, h;
        Rectangle(double w, double h) { this.w = w; this.h = h; }
    }

    static class RoundedRectangle extends Rectangle {             // allowed because Rectangle is non-sealed
        RoundedRectangle(double w, double h) { super(w, h); }
    }

    // sealed abstract class with a sealed subclass hierarchy
    static sealed abstract class Payment permits Card, Upi { }
    static final class Card extends Payment { }
    static sealed class Upi extends Payment permits UpiLite { }
    static final class UpiLite extends Upi { }

    // Java 17: instanceof patterns over the closed set of subtypes.
    // Java 21 allows an exhaustive switch with no default:
    //   return switch (s) { case Circle c -> ...; case Square sq -> ...; case Rectangle r -> ...; };
    static double area(Shape s) {
        if (s instanceof Circle c) return Math.PI * c.radius() * c.radius();
        if (s instanceof Square sq) return sq.side() * sq.side();
        if (s instanceof Rectangle r) return r.w * r.h;
        throw new IllegalStateException("unreachable: Shape is sealed");
    }

    public static void main(String[] args) {
        title("Sealed Classes (Java 17)");

        for (Shape s : List.of(new Circle(1), new Square(2), new Rectangle(2, 3), new RoundedRectangle(1, 1))) {
            show(s.getClass().getSimpleName() + " area", String.format("%.2f", area(s)));
        }

        section("Reflection support");
        show("Shape.isSealed()", Shape.class.isSealed());
        show("permitted subclasses", java.util.Arrays.stream(Shape.class.getPermittedSubclasses())
                .map(Class::getSimpleName).toList());
        show("Payment subtypes", java.util.Arrays.stream(Payment.class.getPermittedSubclasses())
                .map(Class::getSimpleName).toList());

        section("Interview questions");
        qa("What are sealed classes?",
                "Classes/interfaces that restrict which classes may extend/implement them using 'permits'.\n"
                        + "They model closed hierarchies (algebraic data types) while still allowing polymorphism.");
        qa("What modifiers must permitted subclasses use?",
                "Each must be final (no further subclasses), sealed (restricted further) or non-sealed (open again).");
        qa("Where must permitted subclasses live?",
                "In the same module (named module) or same package (unnamed module). The permits clause can be\n"
                        + "omitted if they are in the same source file.");
        qa("Why are sealed classes useful with switch?",
                "The compiler knows all subtypes so a pattern switch can be exhaustive without default: adding a new\n"
                        + "subtype causes compile errors where it isn't handled.");
        qa("Sealed vs final?", "final allows no subclasses; sealed allows a known, fixed set of subclasses.");
    }
}
