package com.interview.oop;

import java.util.List;

import static com.interview.util.Printer.*;

/**
 * OOP concepts and SOLID principles - the theory questions asked in almost every interview,
 * each with a tiny code example.
 */
public class OopInterviewQuestions {

    // ---------- SOLID examples ----------
    // S - Single Responsibility: one reason to change
    record Invoice(String id, double amount) { }
    static class InvoicePrinter { String print(Invoice i) { return "Invoice " + i.id() + ": " + i.amount(); } }
    static class InvoiceRepository { String save(Invoice i) { return "saved " + i.id(); } }

    // O - Open/Closed: add new discount without modifying existing code
    interface Discount { double apply(double amount); }
    static class NoDiscount implements Discount { public double apply(double a) { return a; } }
    static class FestivalDiscount implements Discount { public double apply(double a) { return a * 0.8; } }

    // L - Liskov: subtypes must be usable wherever the parent is expected
    interface Bird { String move(); }
    interface FlyingBird extends Bird { default String fly() { return "flying"; } }
    static class Sparrow implements FlyingBird { public String move() { return fly(); } }
    static class Penguin implements Bird { public String move() { return "swimming"; } }   // not forced to fly

    // I - Interface Segregation: small focused interfaces
    interface Printer { String print(); }
    interface Scanner { String scan(); }
    static class SimplePrinter implements Printer { public String print() { return "printing"; } }

    // D - Dependency Inversion: depend on abstractions, inject them
    interface MessageSender { String send(String msg); }
    static class EmailSender implements MessageSender { public String send(String m) { return "email: " + m; } }
    static class SmsSender implements MessageSender { public String send(String m) { return "sms: " + m; } }
    static class NotificationService {
        private final MessageSender sender;                 // abstraction
        NotificationService(MessageSender sender) { this.sender = sender; }   // constructor injection
        String notifyUser(String msg) { return sender.send(msg); }
    }

    public static void main(String[] args) {
        title("OOP & SOLID - Interview Questions");

        qa("What are the 4 pillars of OOP?",
                "Encapsulation - hide state behind methods (EncapsulationAndImmutability.java)\n"
                        + "Abstraction   - expose what, hide how (AbstractionDemo.java)\n"
                        + "Inheritance   - reuse via IS-A (InheritanceDemo.java)\n"
                        + "Polymorphism  - one interface, many forms (PolymorphismDemo.java)");

        qa("Explain SOLID principles.",
                "S - Single Responsibility, O - Open/Closed, L - Liskov Substitution,\n"
                        + "I - Interface Segregation, D - Dependency Inversion. Demo below:");
        Invoice inv = new Invoice("INV-1", 1000);
        show("S", new InvoicePrinter().print(inv) + " | " + new InvoiceRepository().save(inv));
        for (Discount d : List.of(new NoDiscount(), new FestivalDiscount()))
            show("O " + d.getClass().getSimpleName(), d.apply(1000));
        for (Bird b : List.of(new Sparrow(), new Penguin()))
            show("L " + b.getClass().getSimpleName(), b.move());
        show("I", new SimplePrinter().print() + " (doesn't implement scan())");
        show("D", new NotificationService(new EmailSender()).notifyUser("hi") + " / "
                + new NotificationService(new SmsSender()).notifyUser("hi"));

        qa("Association vs Aggregation vs Composition?",
                "Association: general relationship (Teacher - Student).\n"
                        + "Aggregation: weak HAS-A, part can live independently (Department has Professors).\n"
                        + "Composition: strong HAS-A, part dies with whole (House has Rooms).");

        qa("What is coupling and cohesion?",
                "Coupling: dependency between classes - aim for LOW (use interfaces, DI).\n"
                        + "Cohesion: how focused a class is - aim for HIGH (single responsibility).");

        qa("What is the difference between abstraction and encapsulation?",
                "Abstraction is design level - hiding complexity, showing only essentials (interfaces).\n"
                        + "Encapsulation is implementation level - hiding data with access modifiers.");

        qa("What is method signature?", "Method name + parameter types (order/count). Not return type or throws.");

        qa("Can we achieve polymorphism without inheritance?",
                "Runtime polymorphism needs subtyping (class or interface). Overloading is compile-time polymorphism.");

        qa("What is the Liskov violation in the classic Rectangle/Square example?",
                "Square extends Rectangle; setWidth changes height too, so code expecting a Rectangle\n"
                        + "(area = w*h after setting both) breaks. Prefer separate types sharing a Shape interface.");

        qa("What is Dependency Injection? How is it related to IoC?",
                "IoC: framework controls object creation/lifecycle. DI is one way: dependencies are passed in\n"
                        + "(constructor/setter) instead of created inside (Spring does this).");

        qa("What is a POJO / JavaBean?",
                "POJO: plain object with no framework restrictions. JavaBean: POJO with private fields,\n"
                        + "public no-arg constructor, getters/setters, ideally Serializable.");
    }
}
