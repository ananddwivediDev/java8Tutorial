package com.interview.oop;

import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: compile-time (overloading) vs runtime (overriding) polymorphism, covariant return,
 * overriding rules, dynamic dispatch.
 */
public class PolymorphismDemo {

    // ---------- Overloading (compile time) ----------
    static class Calculator {
        int add(int a, int b) { return a + b; }
        int add(int a, int b, int c) { return a + b + c; }
        double add(double a, double b) { return a + b; }
        String add(String a, String b) { return a + b; }
        // int add(int x, int y) returning long -> NOT allowed; return type alone doesn't overload
    }

    static void print(Object o) { line("print(Object)"); }
    static void print(String s) { line("print(String)"); }

    // ---------- Overriding (runtime) ----------
    static abstract class Shape {
        abstract double area();

        Shape copy() { return this; }

        @Override
        public String toString() { return getClass().getSimpleName() + " area=" + String.format("%.2f", area()); }
    }

    static class Circle extends Shape {
        final double r;
        Circle(double r) { this.r = r; }
        @Override double area() { return Math.PI * r * r; }
        @Override Circle copy() { return new Circle(r); }   // covariant return type
    }

    static class Rectangle extends Shape {
        final double w, h;
        Rectangle(double w, double h) { this.w = w; this.h = h; }
        @Override double area() { return w * h; }
    }

    static class Animal {
        void sound() throws Exception { line("..."); }
    }

    static class Dog extends Animal {
        @Override
        public void sound() {          // wider access allowed, narrower/no checked exception allowed
            line("Woof");
        }
    }

    public static void main(String[] args) throws Exception {
        title("Polymorphism");

        section("Method overloading (compile-time binding)");
        Calculator c = new Calculator();
        show("add(1,2)", c.add(1, 2));
        show("add(1,2,3)", c.add(1, 2, 3));
        show("add(1.5,2.5)", c.add(1.5, 2.5));
        show("add(\"a\",\"b\")", c.add("a", "b"));
        print(null);                    // most specific type (String) wins
        Object obj = "I'm a String";
        print(obj);                     // chosen by REFERENCE type -> Object

        section("Method overriding (runtime dynamic dispatch)");
        List<Shape> shapes = List.of(new Circle(1), new Rectangle(2, 3));
        for (Shape s : shapes) {
            line(s);                    // actual object's area() is called
        }
        Shape copy = new Circle(2).copy();
        show("covariant copy() type", copy.getClass().getSimpleName());

        Animal a = new Dog();
        a.sound();

        section("Upcasting and downcasting");
        Shape up = new Circle(3);            // upcast - implicit, always safe
        if (up instanceof Circle circle) {   // safe downcast with pattern matching (Java 16)
            show("radius after downcast", circle.r);
        }
        try {
            Shape rect = new Rectangle(1, 1);
            Circle wrong = (Circle) rect;
            line(wrong);
        } catch (ClassCastException e) {
            show("bad downcast", "ClassCastException");
        }

        section("Interview questions");
        qa("Overloading vs Overriding?",
                "Overloading: same name, different parameter list, same class, compile-time, return type may differ.\n"
                        + "Overriding: same signature in subclass, runtime, needs inheritance, covariant return allowed.");
        qa("Rules for overriding a method?",
                "Same name & parameters; return type same or subtype (covariant);\n"
                        + "access cannot be more restrictive; cannot throw new/broader CHECKED exceptions;\n"
                        + "cannot override static, final or private methods.");
        qa("Can we overload by changing only the return type?", "No, compile error: duplicate method.");
        qa("Which method is called for print(null) with print(Object) and print(String)?",
                "print(String): the compiler chooses the most specific. With print(String) and print(Integer)\n"
                        + "it is ambiguous -> compile error.");
        qa("What is dynamic method dispatch?",
                "The JVM decides at runtime which overridden method to call based on the actual object\n"
                        + "(via the virtual method table), not the reference type.");
        qa("Are fields polymorphic?", "No. Fields are resolved by the reference type (field hiding).");
    }
}
