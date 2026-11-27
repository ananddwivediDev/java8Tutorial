package com.interview.designpatterns;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import static com.interview.util.Printer.*;

/**
 * Behavioral patterns: Strategy, Observer, Template Method, Chain of Responsibility, Command.
 */
public class BehavioralPatterns {

    // ---------- Strategy ----------
    interface ShippingStrategy { double cost(double weightKg); }

    static class ShoppingCart {
        private ShippingStrategy strategy;
        void setStrategy(ShippingStrategy s) { strategy = s; }     // swap algorithm at runtime
        double shipping(double kg) { return strategy.cost(kg); }
    }

    // ---------- Observer ----------
    static class StockTicker {
        private final List<Consumer<Double>> observers = new ArrayList<>();
        void subscribe(Consumer<Double> o) { observers.add(o); }
        void unsubscribe(Consumer<Double> o) { observers.remove(o); }
        void priceChanged(double price) { observers.forEach(o -> o.accept(price)); }
    }

    // ---------- Template Method ----------
    static abstract class DataExporter {
        final String export() {                         // fixed algorithm skeleton
            return header() + body() + footer();
        }
        protected String header() { return "<start>"; }
        protected abstract String body();               // step supplied by subclasses
        protected String footer() { return "<end>"; }
    }

    static class CsvExporter extends DataExporter { protected String body() { return "a,b,c"; } }
    static class JsonExporter extends DataExporter {
        protected String header() { return "{"; }
        protected String body() { return "\"a\":1"; }
        protected String footer() { return "}"; }
    }

    // ---------- Chain of Responsibility ----------
    static abstract class Approver {
        private Approver next;
        Approver then(Approver next) { this.next = next; return next; }
        String approve(double amount) {
            if (canApprove(amount)) return getClass().getSimpleName() + " approved " + amount;
            return next == null ? "rejected " + amount : next.approve(amount);
        }
        abstract boolean canApprove(double amount);
    }

    static class TeamLead extends Approver { boolean canApprove(double a) { return a <= 1_000; } }
    static class Manager extends Approver { boolean canApprove(double a) { return a <= 10_000; } }
    static class Director extends Approver { boolean canApprove(double a) { return a <= 100_000; } }

    // ---------- Command ----------
    interface Command { void execute(); void undo(); }

    static class TextEditor {
        final StringBuilder text = new StringBuilder();
        private final java.util.Deque<Command> history = new java.util.ArrayDeque<>();

        void run(Command c) { c.execute(); history.push(c); }
        void undo() { if (!history.isEmpty()) history.pop().undo(); }

        Command append(String s) {
            return new Command() {
                public void execute() { text.append(s); }
                public void undo() { text.setLength(text.length() - s.length()); }
            };
        }
    }

    public static void main(String[] args) {
        title("Behavioral Patterns: Strategy, Observer, Template, Chain, Command");

        section("Strategy (lambdas make it trivial)");
        Map<String, ShippingStrategy> strategies = Map.of(
                "standard", kg -> 50 + kg * 10,
                "express", kg -> 150 + kg * 20,
                "free", kg -> 0);
        ShoppingCart cart = new ShoppingCart();
        for (String name : List.of("standard", "express", "free")) {
            cart.setStrategy(strategies.get(name));
            show(name + " shipping for 2kg", cart.shipping(2));
        }

        section("Observer");
        StockTicker ticker = new StockTicker();
        Consumer<Double> mobile = p -> line("mobile app: price " + p);
        Consumer<Double> alert = p -> { if (p > 100) line("ALERT: price above 100 -> " + p); };
        ticker.subscribe(mobile);
        ticker.subscribe(alert);
        ticker.priceChanged(95.5);
        ticker.priceChanged(101.2);
        ticker.unsubscribe(mobile);
        ticker.priceChanged(120.0);

        section("Template Method");
        line(new CsvExporter().export());
        line(new JsonExporter().export());

        section("Chain of Responsibility");
        Approver chain = new TeamLead();
        chain.then(new Manager()).then(new Director());
        for (double amt : new double[]{500, 5_000, 50_000, 500_000}) line(chain.approve(amt));

        section("Command with undo");
        TextEditor editor = new TextEditor();
        editor.run(editor.append("Hello"));
        editor.run(editor.append(" World"));
        show("text", editor.text);
        editor.undo();
        show("after undo", editor.text);

        section("Function composition as a pipeline (functional Chain/Decorator)");
        UnaryOperator<String> trim = String::trim;
        UnaryOperator<String> upper = String::toUpperCase;
        show("pipeline", trim.andThen(upper).andThen(s -> s + "!").apply("  java  "));

        section("Interview questions");
        qa("What is the Strategy pattern? JDK example?",
                "Encapsulate interchangeable algorithms behind an interface and pick one at runtime.\n"
                        + "JDK: Comparator passed to sort(). With Java 8 each strategy can be a lambda.");
        qa("What is the Observer pattern? Examples?",
                "One-to-many dependency: subject notifies all registered observers on state change.\n"
                        + "Examples: event listeners, Spring ApplicationEvent, reactive streams (Flow API), Kafka consumers.");
        qa("Template Method vs Strategy?",
                "Template uses inheritance: the skeleton is fixed in a base class, subclasses fill steps.\n"
                        + "Strategy uses composition: the whole algorithm is swapped via an injected object.");
        qa("Chain of Responsibility examples?", "Servlet filters, Spring Security filter chain, logging levels, exception handlers.");
        qa("Name design pattern categories (GoF).",
                "Creational (Singleton, Factory, Abstract Factory, Builder, Prototype),\n"
                        + "Structural (Adapter, Decorator, Proxy, Facade, Composite, Bridge, Flyweight),\n"
                        + "Behavioral (Strategy, Observer, Template, Command, Chain, Iterator, State, Visitor, Mediator, Memento).");
    }
}
