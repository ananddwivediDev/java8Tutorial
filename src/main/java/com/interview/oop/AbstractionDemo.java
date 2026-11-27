package com.interview.oop;

import static com.interview.util.Printer.*;

/**
 * Topic: abstract classes vs interfaces (Java 8 default/static, Java 9 private methods), functional interfaces.
 */
public class AbstractionDemo {

    // Abstract class: can have state, constructors, concrete + abstract methods
    static abstract class Payment {
        protected final double amount;
        private static int transactions;

        Payment(double amount) {               // abstract classes CAN have constructors
            this.amount = amount;
            transactions++;
        }

        abstract String pay();                 // subclasses must implement

        final String receipt() {               // template method pattern
            return "[" + transactions + "] " + pay() + " | fee=" + fee();
        }

        double fee() { return 0; }             // hook with default behaviour
    }

    static class CardPayment extends Payment {
        CardPayment(double amount) { super(amount); }
        @Override String pay() { return "Paid " + amount + " by card"; }
        @Override double fee() { return amount * 0.02; }
    }

    static class UpiPayment extends Payment {
        UpiPayment(double amount) { super(amount); }
        @Override String pay() { return "Paid " + amount + " by UPI"; }
    }

    // Interface: contract; since Java 8 default & static, since Java 9 private methods
    interface Notifier {
        int MAX_RETRIES = 3;                    // implicitly public static final

        void send(String msg);                  // implicitly public abstract

        default void sendWithRetry(String msg) {   // Java 8
            for (int i = 1; i <= MAX_RETRIES; i++) {
                if (attempt(i)) {
                    send(msg + " (attempt " + i + ")");
                    return;
                }
            }
        }

        private boolean attempt(int i) {        // Java 9 private interface method
            return i == 2;
        }

        static Notifier console() {             // Java 8 static method
            return msg -> line("CONSOLE: " + msg);
        }
    }

    public static void main(String[] args) {
        title("Abstraction: Abstract Class vs Interface");

        section("Abstract class with template method");
        Payment p1 = new CardPayment(1000);
        Payment p2 = new UpiPayment(500);
        line(p1.receipt());
        line(p2.receipt());

        section("Anonymous subclass of abstract class");
        Payment cash = new Payment(200) {
            @Override String pay() { return "Paid " + amount + " in cash"; }
        };
        line(cash.receipt());

        section("Interface with default, static and private methods");
        Notifier n = Notifier.console();
        n.send("hello");
        n.sendWithRetry("important");
        show("Notifier.MAX_RETRIES", Notifier.MAX_RETRIES);

        section("Interview questions");
        qa("Abstract class vs Interface?",
                "Abstract class: state (instance fields), constructors, any access modifier, single inheritance,\n"
                        + "  use for closely related classes sharing code (IS-A).\n"
                        + "Interface: only constants, abstract/default/static/private methods, a class can implement many,\n"
                        + "  use for capability/contract (CAN-DO), e.g. Comparable, Runnable.");
        qa("Can an abstract class have no abstract methods?",
                "Yes. It simply cannot be instantiated (e.g. HttpServlet).");
        qa("Can we instantiate an abstract class?",
                "No, but we can create an anonymous subclass, and its constructor runs when a subclass is created.");
        qa("Why were default methods added in Java 8?",
                "For backward-compatible interface evolution: e.g. adding forEach/stream to Collection\n"
                        + "without breaking every existing implementation.");
        qa("Can an interface have a constructor or instance fields?", "No. Fields are public static final constants.");
        qa("Can an abstract method be private, static or final?",
                "No - it must be overridable. (abstract + static/final/private is a compile error.)");
        qa("What is a functional interface?",
                "An interface with exactly one abstract method (SAM), usable as a lambda target. Notifier above is one.");
    }
}
