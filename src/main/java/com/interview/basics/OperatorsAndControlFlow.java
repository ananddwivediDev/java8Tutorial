package com.interview.basics;

import static com.interview.util.Printer.*;

/**
 * Topic: operators, precedence, short-circuiting, bitwise, loops, labelled break, switch.
 */
public class OperatorsAndControlFlow {

    public static void main(String[] args) {
        title("Operators & Control Flow");

        section("Pre vs post increment");
        int x = 5;
        int y = x++ + ++x;      // 5 + 7
        show("x++ + ++x (x starts 5)", y + ", x is now " + x);
        int z = 10;
        z = z++;                // classic trick: z stays 10
        show("z = z++ (z starts 10)", z);

        section("Integer division and modulo");
        show("7 / 2", 7 / 2);
        show("7 % 2", 7 % 2);
        show("-7 % 2 (sign follows dividend)", -7 % 2);
        show("Math.floorMod(-7, 2)", Math.floorMod(-7, 2));

        section("Short-circuit && vs non short-circuit &");
        int[] counter = {0};
        boolean r1 = false && increment(counter);
        show("false && inc() -> calls", counter[0]);
        boolean r2 = false & increment(counter);
        show("false &  inc() -> calls", counter[0]);
        show("results", r1 + ", " + r2);

        section("Bitwise operators");
        int p = 0b1100, q = 0b1010;
        show("12 & 10", p & q);
        show("12 | 10", p | q);
        show("12 ^ 10", p ^ q);
        show("~12", ~p);
        show("8 << 2", 8 << 2);
        show("-16 >> 2 (sign kept)", -16 >> 2);
        show("-16 >>> 28 (zero fill)", -16 >>> 28);
        show("isPowerOfTwo(64)", (64 & (64 - 1)) == 0);
        show("isEven(7) using bit", (7 & 1) == 0);

        section("Ternary");
        int age = 20;
        show("age >= 18 ? adult : minor", age >= 18 ? "adult" : "minor");

        section("Loops and labelled break/continue");
        StringBuilder sb = new StringBuilder();
        outer:
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 3; j++) {
                if (j == 2) continue outer;   // skip to next i
                if (i == 3) break outer;      // leave both loops
                sb.append("(").append(i).append(",").append(j).append(")");
            }
        }
        show("labelled loop output", sb);

        int n = 0;
        do {
            n++;
        } while (n < 0);         // do-while body runs at least once
        show("do-while ran times", n);

        section("Classic switch (fall-through)");
        int day = 2;
        StringBuilder fall = new StringBuilder();
        switch (day) {
            case 1:
                fall.append("Mon ");
            case 2:
                fall.append("Tue ");   // no break -> falls through
            case 3:
                fall.append("Wed ");
                break;
            default:
                fall.append("Other");
        }
        show("switch(2) without break", fall.toString().trim());

        section("Interview questions");
        qa("Difference between & and &&?",
                "&& short-circuits (right side skipped if left is false). & always evaluates both\n"
                        + "and is also the bitwise AND operator for integers.");
        qa("Difference between >> and >>>?",
                ">> is arithmetic shift (keeps sign bit). >>> is logical shift (fills with zeros).");
        qa("What types can be used in a switch?",
                "byte, short, char, int, their wrappers, enum, String (Java 7). Java 21 pattern\n"
                        + "matching allows any reference type. Not long, float, double or boolean (classic switch).");
        qa("What is the output of: int i = 10; i = i++ + i++;",
                "10 + 11 = 21. Post-increment returns the old value then increments.");
        qa("Does Java support goto?",
                "'goto' is a reserved keyword but unused. Labelled break/continue cover the valid use-cases.");
    }

    private static boolean increment(int[] counter) {
        counter[0]++;
        return true;
    }
}
