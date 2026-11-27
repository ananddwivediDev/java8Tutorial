package com.interview.jvm;

import static com.interview.util.Printer.*;

/**
 * Topic: class loaders (bootstrap, platform, application), delegation model, class initialisation triggers,
 * Class.forName vs ClassLoader.loadClass.
 */
public class ClassLoadingDemo {

    static class Lazy {
        static { line("   >>> Lazy class INITIALISED"); }
        static final int CONSTANT = 10;           // compile-time constant: inlined, does NOT trigger init
        static int counter = 5;                   // non-constant: access triggers init
    }

    static class Parent { static { line("   >>> Parent initialised"); } static int value = 1; }
    static class Child extends Parent { static { line("   >>> Child initialised"); } }

    public static void main(String[] args) throws Exception {
        title("Class Loading");

        section("Class loader hierarchy");
        ClassLoader app = ClassLoadingDemo.class.getClassLoader();
        show("this class", app);
        show("parent", app.getParent());
        show("grand parent (bootstrap is null)", app.getParent().getParent());
        show("String.class loader", String.class.getClassLoader() + " (bootstrap)");
        show("java.sql loader", ClassLoader.getPlatformClassLoader().getName());

        section("When does initialisation happen?");
        line("accessing Lazy.CONSTANT:");
        show("value", Lazy.CONSTANT);
        line("accessing Lazy.counter:");
        show("value", Lazy.counter);
        line("Child.value (static field declared in Parent) only initialises Parent:");
        show("value", Child.value);
        line("creating array Child[] does NOT initialise Child:");
        Child[] arr = new Child[2];
        show("array length", arr.length);

        section("Class.forName vs loadClass");
        String name = "com.interview.jvm.ClassLoadingDemo$Fresh";
        Class<?> loaded = app.loadClass(name);           // loads, does NOT initialise
        show("loadClass done", loaded.getSimpleName());
        Class.forName(name);                             // loads AND initialises
        Class.forName(name, false, app);                 // control flag

        section("Interview questions");
        qa("What are the built-in class loaders?",
                "Bootstrap (native, loads java.base core classes), Platform (Java 9+, formerly Extension: java.sql etc.),\n"
                        + "Application/System (classpath / module path). Custom loaders extend ClassLoader.");
        qa("What is the parent delegation model?",
                "A loader first delegates to its parent; only if the parent can't find the class does it load it itself.\n"
                        + "Prevents core classes (java.lang.String) from being replaced and avoids duplicate loading.");
        qa("Phases of class loading?",
                "Loading (find bytes, create Class) -> Linking (Verification, Preparation: default static values,\n"
                        + "Resolution of symbolic refs) -> Initialisation (static initialisers run, in textual order).");
        qa("Class.forName() vs ClassLoader.loadClass()?",
                "forName initialises the class by default (runs static blocks - used to register JDBC drivers);\n"
                        + "loadClass only loads it.");
        qa("What triggers class initialisation?",
                "new instance, static method call, non-constant static field access, reflection (forName), subclass init,\n"
                        + "being the main class. NOT: compile-time constants, array creation, Class literal X.class.");
        qa("Can two classes with the same name coexist?",
                "Yes, if loaded by different class loaders - they are different runtime types (common in app servers).");
    }

    static class Fresh {
        static { line("   >>> Fresh initialised by Class.forName"); }
    }
}
