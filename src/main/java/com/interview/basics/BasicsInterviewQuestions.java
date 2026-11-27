package com.interview.basics;

import static com.interview.util.Printer.*;

/**
 * Most asked "Core Java fundamentals" interview questions with short runnable proofs.
 */
public class BasicsInterviewQuestions {

    public static void main(String[] args) {
        title("Core Java Basics - Interview Questions");

        qa("Difference between JDK, JRE and JVM?",
                "JVM: executes bytecode, provides memory management/GC, JIT; platform specific.\n"
                        + "JRE: JVM + core libraries needed to RUN Java (no separate JRE since Java 11).\n"
                        + "JDK: JRE + development tools (javac, jar, javadoc, jshell, jlink...).");

        qa("Why is Java platform independent?",
                "javac compiles to bytecode (.class) which runs on any OS that has a JVM:\n"
                        + "'Write once, run anywhere'. The JVM itself is platform dependent.");

        qa("Is Java 100% object oriented?",
                "No. It has primitive types (int, char, ...) and static members that are not objects.");

        qa("Explain public static void main(String[] args).",
                "public: JVM must call it from outside. static: called without creating an object.\n"
                        + "void: returns nothing to JVM. String[] args: command-line arguments.\n"
                        + "(Java 21+ preview / Java 25 allows instance 'void main()' in simple source files.)");

        qa("Can we overload main()? Can we run a class without main()?",
                "Yes, main can be overloaded, but the JVM only calls main(String[]).\n"
                        + "Since Java 7 a class without main cannot be launched (static block trick no longer works).");
        main(5);

        qa("What are JIT compiler and HotSpot?",
                "The JIT compiles frequently executed bytecode (hot spots) into native machine code at runtime\n"
                        + "(C1 = fast compile, C2 = heavy optimisation; tiered compilation uses both).");

        qa("What is the difference between == and equals()?",
                "== compares primitives by value and references by identity.\n"
                        + "equals() compares logical content (if overridden; Object.equals is ==).");
        String s1 = new String("hi"), s2 = new String("hi");
        show("s1 == s2", s1 == s2);
        show("s1.equals(s2)", s1.equals(s2));

        qa("What are the access modifiers?",
                "private (class) < default/package-private (package) < protected (package + subclasses)\n"
                        + "< public (everywhere). Top-level classes can only be public or default.");

        qa("What is a static block? When does it run?",
                "Runs once when the class is loaded/initialised, before main() and constructors.");
        show("static block value", StaticHolder.VALUE);

        qa("Order of initialisation in a class?",
                "1. static fields & static blocks (textual order, once)\n"
                        + "2. instance fields & instance initializer blocks (per object)\n"
                        + "3. constructor body. Parent class goes first at every step.");
        new Child();

        qa("What is the difference between final, finally and finalize?",
                "final: keyword - constant variable, non-overridable method, non-extendable class.\n"
                        + "finally: block that always runs after try/catch.\n"
                        + "finalize(): Object method called by GC (deprecated since Java 9, marked for removal in Java 18).");

        qa("What is a marker interface?",
                "An interface with no methods used to tag a class: Serializable, Cloneable, RandomAccess.\n"
                        + "Annotations are the modern alternative.");

        qa("What is the transient keyword?", "Field is skipped during Java serialization.");
        qa("What is the volatile keyword?",
                "Guarantees visibility of writes across threads and prevents reordering; NOT atomicity.");
        qa("What is the strictfp keyword?",
                "Forced IEEE-754 strict floating point. Since Java 17 all FP is strict, keyword is redundant.");

        qa("What is the 'this' and 'super' keyword?",
                "this: current object (call other constructor with this(...)).\n"
                        + "super: parent members / parent constructor super(...). Both must be first statement.");

        qa("Can a constructor be private / final / static?",
                "Private: yes (singleton, factory, utility class). Final/static/abstract: no, compile error.");

        qa("What is the difference between a shallow and deep copy?",
                "Shallow copies field values (references shared). Deep copy recursively copies referenced objects.");
    }

    // overloaded main - legal, but JVM never calls it
    public static void main(int x) {
        line("overloaded main(int) called explicitly with " + x);
    }

    static class StaticHolder {
        static final String VALUE;

        static {
            VALUE = "initialised in static block";
        }
    }

    static class Parent {
        static {
            line("1. Parent static block");
        }

        {
            line("3. Parent instance block");
        }

        Parent() {
            line("4. Parent constructor");
        }
    }

    static class Child extends Parent {
        static {
            line("2. Child static block");
        }

        {
            line("5. Child instance block");
        }

        Child() {
            super();
            line("6. Child constructor");
        }
    }
}
