package com.interview.util;

/**
 * Small console helper used by every demo so the output is easy to read.
 *
 * <pre>
 *   Printer.title("Streams")          -> big banner for a class
 *   Printer.section("map vs flatMap") -> sub heading
 *   Printer.qa("Question?", "Answer") -> interview question + answer
 * </pre>
 */
public final class Printer {

    private static int questionNo = 0;

    private Printer() {
        // utility class - no instances (interview tip: private constructor prevents instantiation)
    }

    public static void title(String text) {
        questionNo = 0;
        String line = "=".repeat(Math.max(60, text.length() + 8));
        System.out.println();
        System.out.println(line);
        System.out.println("    " + text);
        System.out.println(line);
    }

    public static void section(String text) {
        System.out.println();
        System.out.println("--- " + text + " ---");
    }

    /** Prints a numbered interview question followed by its answer. */
    public static void qa(String question, String answer) {
        questionNo++;
        System.out.println();
        System.out.println("Q" + questionNo + ". " + question);
        for (String line : answer.split("\n")) {
            System.out.println("    " + line);
        }
    }

    /** Prints a labelled value, e.g. {@code show("sum", 10)} -> "sum = 10". */
    public static void show(String label, Object value) {
        System.out.println("  " + label + " = " + value);
    }

    public static void line(Object text) {
        System.out.println("  " + text);
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
