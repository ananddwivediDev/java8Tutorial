package com.interview.exceptions;

import java.io.FileNotFoundException;
import java.io.IOException;

import static com.interview.util.Printer.*;

/**
 * The tricky "what is the output?" exception questions interviewers love.
 */
public class FinallyTrickyQuestions {

    public static void main(String[] args) {
        title("Exceptions - Tricky Output Questions");

        qa("What does a method return if try returns 1 and finally returns 2?",
                "2. A return in finally overrides the try's return (and even swallows exceptions). Avoid it!");
        show("returnInFinally()", returnInFinally());

        qa("try returns x, finally changes x. What is returned?",
                "The value is evaluated and saved BEFORE finally runs, so the old value (10) is returned\n"
                        + "for primitives. For objects the reference is saved, so mutations ARE visible.");
        show("primitiveModifiedInFinally()", primitiveModifiedInFinally());
        show("objectModifiedInFinally()", objectModifiedInFinally());

        qa("Exception thrown in try, finally has return. What happens?",
                "The exception is silently discarded; the finally's value is returned.");
        show("exceptionSwallowedByFinally()", exceptionSwallowedByFinally());

        qa("Does finally run after System.exit()?", "No, the JVM halts. (Not executed here to keep the program alive.)");

        qa("Overriding method throwing broader checked exception - legal?",
                "No. Overriding method can throw same, narrower, fewer, or any unchecked exceptions.");
        Parent p = new Child();
        try {
            p.load();
        } catch (IOException e) {
            show("child threw", e.getClass().getSimpleName());
        }

        qa("Can we catch an exception that is never thrown in try?",
                "For checked exceptions (except Exception/Throwable) it's a compile error. Unchecked: fine.");

        qa("What is printed? try { throw new RuntimeException(\"A\"); } finally { throw new RuntimeException(\"B\"); }",
                "Exception B propagates; A is lost (that's why try-with-resources uses suppressed exceptions).");
        try {
            lostException();
        } catch (RuntimeException e) {
            show("caught", e.getMessage());
        }

        qa("Can we rethrow a more specific exception from catch(Exception e)? (Java 7 precise rethrow)",
                "Yes, if e is effectively final the compiler knows the actual checked types thrown in try.");
        try {
            preciseRethrow();
        } catch (FileNotFoundException e) {
            show("precise rethrow type", e.getClass().getSimpleName());
        }
    }

    @SuppressWarnings("finally")
    static int returnInFinally() {
        try {
            return 1;
        } finally {
            return 2;
        }
    }

    static int primitiveModifiedInFinally() {
        int x = 10;
        try {
            return x;
        } finally {
            x = 20;
        }
    }

    static StringBuilder objectModifiedInFinally() {
        StringBuilder sb = new StringBuilder("try");
        try {
            return sb;
        } finally {
            sb.append("+finally");
        }
    }

    @SuppressWarnings("finally")
    static String exceptionSwallowedByFinally() {
        try {
            throw new RuntimeException("lost");
        } finally {
            return "finally wins";
        }
    }

    @SuppressWarnings("finally")
    static void lostException() {
        try {
            throw new RuntimeException("A");
        } finally {
            throw new RuntimeException("B");
        }
    }

    static void preciseRethrow() throws FileNotFoundException {
        try {
            throw new FileNotFoundException("missing");
        } catch (Exception e) {
            throw e;    // compiler knows it's FileNotFoundException
        }
    }

    static class Parent {
        void load() throws IOException { }
    }

    static class Child extends Parent {
        @Override
        void load() throws FileNotFoundException {   // narrower - allowed
            throw new FileNotFoundException("narrower");
        }
    }
}
