package com.interview.exceptions;

import static com.interview.util.Printer.*;

/**
 * Topic: try-with-resources (Java 7), AutoCloseable, closing order, suppressed exceptions,
 * Java 9 effectively-final resources.
 */
public class TryWithResourcesDemo {

    static class Resource implements AutoCloseable {
        private final String name;
        private final boolean failOnClose;

        Resource(String name, boolean failOnClose) {
            this.name = name;
            this.failOnClose = failOnClose;
            line("open  " + name);
        }

        void use(boolean fail) {
            line("use   " + name);
            if (fail) throw new IllegalStateException("failure while using " + name);
        }

        @Override
        public void close() {
            line("close " + name);
            if (failOnClose) throw new IllegalArgumentException("failure while closing " + name);
        }
    }

    public static void main(String[] args) {
        title("try-with-resources");

        section("Resources are closed in reverse order");
        try (Resource db = new Resource("DB", false);
             Resource file = new Resource("File", false)) {
            db.use(false);
            file.use(false);
        }

        section("Suppressed exceptions");
        try (Resource r = new Resource("Socket", true)) {
            r.use(true);
        } catch (IllegalStateException e) {
            show("primary", e.getMessage());
            for (Throwable s : e.getSuppressed()) show("suppressed", s.getMessage());
        }

        section("Java 9: use an effectively final variable");
        Resource existing = new Resource("Cache", false);
        try (existing) {
            existing.use(false);
        }

        section("Interview questions");
        qa("What is try-with-resources?",
                "A try statement that declares AutoCloseable resources which are closed automatically\n"
                        + "(in reverse order) whether the block completes normally or throws.");
        qa("What are suppressed exceptions?",
                "If the try block throws and close() also throws, the close() exception is attached\n"
                        + "to the primary one via addSuppressed(); retrieve with getSuppressed().\n"
                        + "With old try/finally the finally exception would HIDE the original one.");
        qa("AutoCloseable vs Closeable?",
                "Closeable (java.io) extends AutoCloseable, throws IOException and must be idempotent.\n"
                        + "AutoCloseable.close() throws Exception.");
        qa("Is finally executed if there is a return in try?",
                "Yes (see FinallyTrickyQuestions). Only System.exit(), JVM crash or killed thread skip it.");
    }
}
