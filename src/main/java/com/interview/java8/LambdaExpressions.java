package com.interview.java8;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import static com.interview.util.Printer.*;

/**
 * Topic: lambda syntax, target typing, variable capture, 'this' in lambdas, lambdas vs anonymous classes.
 */
public class LambdaExpressions {

    @FunctionalInterface
    interface MathOperation {
        int operate(int a, int b);
    }

    @FunctionalInterface
    interface Greeting {
        String greet(String name);

        default Greeting twice() {                // default methods don't break SAM
            return n -> greet(greet(n));
        }
    }

    private final String owner = "LambdaExpressions instance";

    public static void main(String[] args) {
        title("Lambda Expressions (Java 8)");

        section("Before Java 8: anonymous class");
        Runnable oldWay = new Runnable() {
            @Override
            public void run() { line("anonymous Runnable"); }
        };
        oldWay.run();

        section("Lambda syntax variations");
        Runnable noArgs = () -> line("no args lambda");
        Greeting oneArg = name -> "Hello " + name;                  // parentheses optional for one param
        MathOperation add = (a, b) -> a + b;                       // types inferred
        MathOperation multiply = (int a, int b) -> a * b;          // explicit types
        MathOperation power = (var a, var b) -> {                  // Java 11 'var' in lambda params
            int result = 1;
            for (int i = 0; i < b; i++) result *= a;
            return result;                                          // block body needs return
        };
        noArgs.run();
        show("oneArg.greet(Java)", oneArg.greet("Java"));
        show("oneArg.twice().greet(Java)", oneArg.twice().greet("Java"));
        show("add(3,4)", add.operate(3, 4));
        show("multiply(3,4)", multiply.operate(3, 4));
        show("power(2,10)", power.operate(2, 10));

        section("Lambdas with collections");
        List<String> names = new ArrayList<>(Arrays.asList("Ravi", "Asha", "Kiran", "Bob"));
        names.sort((a, b) -> a.compareTo(b));
        show("sorted", names);
        names.sort(Comparator.comparing(String::length));
        show("by length", names);
        StringBuilder sb = new StringBuilder();
        names.forEach(n -> sb.append(n.charAt(0)));
        show("forEach initials", sb);

        section("Variable capture: effectively final only");
        int base = 100;
        // base = 200;   -> would make capture below a compile error
        MathOperation addBase = (a, b) -> a + b + base;
        show("addBase(1,2)", addBase.operate(1, 2));
        int[] counter = {0};                      // workaround: mutate an array/AtomicInteger (not recommended)
        Runnable inc = () -> counter[0]++;
        inc.run();
        inc.run();
        show("counter via array", counter[0]);

        section("'this' inside lambda vs anonymous class");
        new LambdaExpressions().thisDemo();

        section("Lambda returning lambda (higher order function)");
        BiFunction<Integer, Integer, Integer> sum = Integer::sum;
        Supplier<MathOperation> factory = () -> (a, b) -> a - b;
        show("sum.apply(2,3)", sum.apply(2, 3));
        show("factory.get().operate(10,4)", factory.get().operate(10, 4));
        java.util.function.Function<Integer, java.util.function.Function<Integer, Integer>> curriedAdd = a -> b -> a + b;
        show("curried add(5)(6)", curriedAdd.apply(5).apply(6));

        section("Interview questions");
        qa("What is a lambda expression?",
                "An anonymous function: (params) -> body. It provides the implementation of a functional\n"
                        + "interface's single abstract method, enabling functional-style code.");
        qa("Can a lambda be used without a functional interface?",
                "No. A lambda needs a target type, which must be a functional interface.");
        qa("Why must captured local variables be effectively final?",
                "Lambdas capture the VALUE (locals live on the stack and may be gone when the lambda runs).\n"
                        + "Allowing mutation would also create data races. Instance/static fields CAN be modified.");
        qa("What does 'this' mean inside a lambda?",
                "The enclosing instance - lambdas don't introduce a new scope. In an anonymous class 'this'\n"
                        + "is the anonymous object itself.");
        qa("How are lambdas compiled?",
                "Into a private synthetic method + an invokedynamic call site using LambdaMetafactory.\n"
                        + "No separate .class file per lambda (unlike anonymous classes).");
        qa("Can a lambda throw checked exceptions?",
                "Only if the functional interface method declares them (Callable can, Runnable/Function can't).\n"
                        + "Otherwise wrap in a try/catch or write a custom functional interface with 'throws'.");
    }

    void thisDemo() {
        Runnable lambda = () -> line("lambda this.owner = " + this.owner);
        Runnable anon = new Runnable() {
            @Override
            public void run() {
                line("anonymous this = " + this.getClass().getName().replace("com.interview.java8.", ""));
            }
        };
        lambda.run();
        anon.run();
    }
}
