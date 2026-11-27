package com.interview.exceptions;

import java.io.FileReader;
import java.io.IOException;

import static com.interview.util.Printer.*;

/**
 * Topic: exception hierarchy, checked vs unchecked, try/catch/finally, multi-catch, throw vs throws,
 * exception chaining, stack unwinding.
 */
public class ExceptionBasics {

    public static void main(String[] args) {
        title("Exception Handling Basics");

        section("Hierarchy");
        line("Throwable");
        line(" ├── Error (OutOfMemoryError, StackOverflowError) - don't catch");
        line(" └── Exception");
        line("      ├── checked: IOException, SQLException, ClassNotFoundException, InterruptedException");
        line("      └── RuntimeException (unchecked): NullPointerException, ArithmeticException,");
        line("          IllegalArgumentException, IndexOutOfBoundsException, ClassCastException");

        section("Unchecked exception");
        try {
            int result = 10 / 0;
            line(result);
        } catch (ArithmeticException e) {
            show("caught", e);
        } finally {
            line("finally always runs");
        }

        section("Checked exception must be handled or declared");
        try {
            readFile("does-not-exist.txt");
        } catch (IOException e) {
            show("caught checked", e.getClass().getSimpleName());
        }

        section("Multi-catch (Java 7)");
        for (int i = 0; i < 3; i++) {
            try {
                risky(i);
            } catch (IllegalArgumentException | IllegalStateException e) {
                show("multi-catch got", e.getClass().getSimpleName());
            } catch (RuntimeException e) {          // more general must come AFTER specific
                show("general catch got", e.getClass().getSimpleName());
            }
        }

        section("Exception chaining (cause)");
        try {
            service();
        } catch (RuntimeException e) {
            show("exception", e.getMessage());
            show("root cause", e.getCause());
        }

        section("Helpful NullPointerException messages (Java 14)");
        try {
            String s = null;
            s.length();
        } catch (NullPointerException e) {
            show("message", e.getMessage());
        }

        section("StackOverflowError");
        try {
            recurse(0);
        } catch (StackOverflowError e) {
            show("caught", "StackOverflowError (infinite recursion)");
        }

        section("Interview questions");
        qa("Checked vs unchecked exceptions?",
                "Checked: subclasses of Exception (not RuntimeException), verified at compile time,\n"
                        + "must be caught or declared. Unchecked: RuntimeException and Error, not enforced.");
        qa("throw vs throws?",
                "throw: statement that actually throws an exception object.\n"
                        + "throws: method signature clause declaring which checked exceptions may propagate.");
        qa("Error vs Exception?",
                "Error: serious JVM problems (OOM, StackOverflow) - usually unrecoverable.\n"
                        + "Exception: conditions an application can reasonably handle.");
        qa("Can we have try without catch?", "Yes: try-finally, or try-with-resources.");
        qa("Order of catch blocks?",
                "Most specific first. Catching a parent before a child is a compile error (unreachable code).");
        qa("What is exception propagation?",
                "An uncaught exception unwinds the call stack method by method until caught or reaches the thread's\n"
                        + "UncaughtExceptionHandler (which prints the stack trace and ends the thread).");
        qa("What is ClassNotFoundException vs NoClassDefFoundError?",
                "ClassNotFoundException: checked, explicit loading failed (Class.forName).\n"
                        + "NoClassDefFoundError: class existed at compile time but is missing/failed init at runtime.");
    }

    static void readFile(String name) throws IOException {
        try (FileReader reader = new FileReader(name)) {
            reader.read();
        }
    }

    static void risky(int i) {
        switch (i) {
            case 0 -> throw new IllegalArgumentException("bad arg");
            case 1 -> throw new IllegalStateException("bad state");
            default -> throw new UnsupportedOperationException("nope");
        }
    }

    static void service() {
        try {
            throw new IOException("disk failure");
        } catch (IOException e) {
            throw new RuntimeException("Service failed", e);   // wrap, keep the cause
        }
    }

    static void recurse(int n) {
        recurse(n + 1);
    }
}
