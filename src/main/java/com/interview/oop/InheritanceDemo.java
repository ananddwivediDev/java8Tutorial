package com.interview.oop;

import static com.interview.util.Printer.*;

/**
 * Topic: inheritance types, super, constructor order, method hiding, diamond problem, composition.
 */
public class InheritanceDemo {

    static class Vehicle {
        protected String brand = "Generic";
        static String type() { return "Vehicle (static)"; }

        Vehicle() { line("Vehicle constructor"); }

        String describe() { return "I am a vehicle by " + brand; }
    }

    static class Car extends Vehicle {
        protected String brand = "Tata";          // field HIDING (not overriding)
        static String type() { return "Car (static)"; }   // method HIDING

        Car() {
            super();                               // implicit if omitted
            line("Car constructor");
        }

        @Override
        String describe() { return "I am a car by " + brand + ", parent brand field = " + super.brand; }
    }

    static class ElectricCar extends Car {         // multilevel inheritance
        ElectricCar() { line("ElectricCar constructor"); }

        @Override
        String describe() { return super.describe() + " (electric)"; }
    }

    // ---- diamond problem with interfaces (Java 8 default methods) ----
    interface Camera { default String click() { return "Camera click"; } }
    interface Phone { default String click() { return "Phone click"; } }

    static class SmartPhone implements Camera, Phone {
        @Override
        public String click() {                    // MUST override to resolve the conflict
            return Camera.super.click() + " + " + Phone.super.click();
        }
    }

    // ---- composition (HAS-A) ----
    static class Engine { String start() { return "engine started"; } }

    static class Bike {
        private final Engine engine = new Engine();   // Bike HAS-A Engine
        String ride() { return "Bike: " + engine.start(); }
    }

    public static void main(String[] args) {
        title("Inheritance");

        section("Constructor execution order");
        Vehicle v = new ElectricCar();

        section("Overridden method (runtime type) vs hidden field/static (reference type)");
        show("v.describe()", v.describe());
        show("v.brand (field uses reference type)", v.brand);
        show("((Car) v).brand", ((Car) v).brand);
        show("Vehicle.type()", Vehicle.type());
        show("Car.type()", Car.type());

        section("Diamond problem with default methods");
        show("new SmartPhone().click()", new SmartPhone().click());

        section("Composition over inheritance");
        show("bike.ride()", new Bike().ride());

        section("instanceof checks");
        show("v instanceof Car", v instanceof Car);
        show("v instanceof ElectricCar", v instanceof ElectricCar);
        show("new Vehicle() instanceof Car", new Vehicle() instanceof Car);

        section("Interview questions");
        qa("Why doesn't Java support multiple inheritance of classes?",
                "To avoid the diamond problem (ambiguous state/behaviour from two parents).\n"
                        + "Multiple inheritance of TYPE is allowed through interfaces.");
        qa("How do default methods create a diamond problem and how is it resolved?",
                "If two interfaces provide the same default method, the class must override it and may\n"
                        + "call a specific one with InterfaceName.super.method(). Rules: class wins > more specific interface wins.");
        qa("Types of inheritance supported in Java?",
                "Single, multilevel, hierarchical (classes); multiple and hybrid only via interfaces.");
        qa("Can we override static methods?",
                "No. A static method with same signature in child HIDES the parent one; resolved at compile time\n"
                        + "using the reference type.");
        qa("Can we override private or final methods?",
                "No. Private methods aren't inherited (a same-named method is new). Final methods can't be overridden.");
        qa("Is-A vs Has-A?",
                "Is-A = inheritance (Car is a Vehicle). Has-A = composition (Bike has an Engine).\n"
                        + "Prefer composition: looser coupling, change behaviour at runtime, no fragile base class.");
        qa("What is the root class of all classes?", "java.lang.Object.");
        qa("Can a subclass constructor not call super()?",
                "The compiler inserts super() automatically. If parent has no no-arg constructor you must call super(args).");
    }
}
