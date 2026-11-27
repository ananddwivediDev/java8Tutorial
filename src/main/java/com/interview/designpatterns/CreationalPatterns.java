package com.interview.designpatterns;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.interview.util.Printer.*;

/**
 * Creational patterns: Factory Method, Abstract Factory, Builder, Prototype.
 */
public class CreationalPatterns {

    // ---------- Factory ----------
    interface Notification { String send(String msg); }
    static class EmailNotification implements Notification { public String send(String m) { return "Email: " + m; } }
    static class SmsNotification implements Notification { public String send(String m) { return "SMS: " + m; } }
    static class PushNotification implements Notification { public String send(String m) { return "Push: " + m; } }

    static class NotificationFactory {
        // Java 8 style registry instead of a big if/else or switch
        private static final Map<String, Supplier<Notification>> REGISTRY = Map.of(
                "EMAIL", EmailNotification::new,
                "SMS", SmsNotification::new,
                "PUSH", PushNotification::new);

        static Notification create(String type) {
            Supplier<Notification> s = REGISTRY.get(type.toUpperCase());
            if (s == null) throw new IllegalArgumentException("Unknown type " + type);
            return s.get();
        }
    }

    // ---------- Abstract Factory: families of related objects ----------
    interface Button { String render(); }
    interface Checkbox { String render(); }
    interface UiFactory { Button button(); Checkbox checkbox(); }

    static class DarkFactory implements UiFactory {
        public Button button() { return () -> "[Dark Button]"; }
        public Checkbox checkbox() { return () -> "[Dark Checkbox]"; }
    }

    static class LightFactory implements UiFactory {
        public Button button() { return () -> "[Light Button]"; }
        public Checkbox checkbox() { return () -> "[Light Checkbox]"; }
    }

    // ---------- Builder ----------
    static final class Pizza {
        private final String size;                 // required
        private final boolean cheese, mushrooms;   // optional
        private final List<String> extras;

        private Pizza(Builder b) {
            this.size = b.size;
            this.cheese = b.cheese;
            this.mushrooms = b.mushrooms;
            this.extras = List.copyOf(b.extras);
        }

        static Builder builder(String size) { return new Builder(size); }

        static final class Builder {
            private final String size;
            private boolean cheese, mushrooms;
            private final List<String> extras = new ArrayList<>();

            private Builder(String size) { this.size = size; }
            Builder cheese() { this.cheese = true; return this; }
            Builder mushrooms() { this.mushrooms = true; return this; }
            Builder extra(String e) { extras.add(e); return this; }

            Pizza build() {
                if (size == null) throw new IllegalStateException("size required");   // validate once
                return new Pizza(this);
            }
        }

        @Override
        public String toString() {
            return "Pizza{size=" + size + ", cheese=" + cheese + ", mushrooms=" + mushrooms + ", extras=" + extras + "}";
        }
    }

    // ---------- Prototype ----------
    static class Document implements Cloneable {
        String title;
        List<String> pages;
        Document(String t, List<String> p) { title = t; pages = p; }

        @Override
        public Document clone() {
            try {
                Document d = (Document) super.clone();
                d.pages = new ArrayList<>(pages);       // deep copy the mutable part
                return d;
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }
    }

    public static void main(String[] args) {
        title("Creational Patterns: Factory, Abstract Factory, Builder, Prototype");

        section("Factory Method");
        for (String t : List.of("email", "sms", "push")) line(NotificationFactory.create(t).send("hi"));

        section("Abstract Factory");
        for (UiFactory f : List.of(new DarkFactory(), new LightFactory()))
            line(f.button().render() + " " + f.checkbox().render());

        section("Builder");
        Pizza pizza = Pizza.builder("Large").cheese().extra("olives").extra("jalapeno").build();
        line(pizza);
        line(Pizza.builder("Small").build());

        section("Prototype");
        Document template = new Document("Template", new ArrayList<>(List.of("cover")));
        Document copy = template.clone();
        copy.title = "Report";
        copy.pages.add("chapter 1");
        show("template pages", template.pages);
        show("copy pages", copy.pages);

        section("Interview questions");
        qa("Factory vs Abstract Factory?",
                "Factory Method creates ONE product type, choosing the concrete class (e.g. Calendar.getInstance()).\n"
                        + "Abstract Factory creates FAMILIES of related products that must be used together (themes, DB drivers).");
        qa("When to use the Builder pattern?",
                "Many optional parameters (avoids telescoping constructors), immutable objects, readable creation.\n"
                        + "JDK examples: StringBuilder, HttpRequest.newBuilder(), Stream.builder(), Lombok @Builder.");
        qa("JDK examples of factory methods?",
                "List.of, Integer.valueOf, LocalDate.of, Executors.newFixedThreadPool, NumberFormat.getInstance.");
        qa("What is the Prototype pattern?", "Create new objects by copying an existing one (clone / copy constructor).");
    }
}
