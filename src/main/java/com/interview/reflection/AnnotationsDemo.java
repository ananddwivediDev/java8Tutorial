package com.interview.reflection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.interview.util.Printer.*;

/**
 * Topic: built-in annotations, meta-annotations, writing custom annotations and processing them at runtime
 * (a mini validation framework and a mini test runner).
 */
public class AnnotationsDemo {

    // ---------- custom annotations ----------
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface NotBlank { String message() default "must not be blank"; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Range { int min(); int max(); }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Test { boolean enabled() default true; }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @Repeatable(Roles.class)                 // Java 8 repeatable annotations
    @interface Role { String value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Roles { Role[] value(); }

    // ---------- annotated classes ----------
    @Role("ADMIN")
    @Role("USER")
    static class Customer {
        @NotBlank(message = "name is required") String name;
        @Range(min = 18, max = 60) int age;

        Customer(String name, int age) { this.name = name; this.age = age; }
    }

    static class CalculatorTests {
        @Test void addition() { if (2 + 2 != 4) throw new AssertionError("2+2"); }
        @Test void failing() { throw new AssertionError("expected 5 but was 4"); }
        @Test(enabled = false) void skipped() { }
        void helper() { }
    }

    // ---------- annotation processor (runtime) ----------
    static java.util.List<String> validate(Object obj) throws IllegalAccessException {
        java.util.List<String> errors = new java.util.ArrayList<>();
        for (Field f : obj.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            Object value = f.get(obj);
            NotBlank nb = f.getAnnotation(NotBlank.class);
            if (nb != null && (value == null || value.toString().isBlank())) errors.add(f.getName() + ": " + nb.message());
            Range r = f.getAnnotation(Range.class);
            if (r != null) {
                int v = (int) value;
                if (v < r.min() || v > r.max()) errors.add(f.getName() + ": must be between " + r.min() + " and " + r.max());
            }
        }
        return errors;
    }

    static void runTests(Class<?> testClass) throws Exception {
        Object instance = testClass.getDeclaredConstructor().newInstance();
        for (Method m : testClass.getDeclaredMethods()) {
            Test t = m.getAnnotation(Test.class);
            if (t == null) continue;
            if (!t.enabled()) { line("SKIP " + m.getName()); continue; }
            m.setAccessible(true);
            try {
                m.invoke(instance);
                line("PASS " + m.getName());
            } catch (java.lang.reflect.InvocationTargetException e) {
                line("FAIL " + m.getName() + " -> " + e.getCause().getMessage());
            }
        }
    }

    @Deprecated(since = "1.0", forRemoval = false)
    static void oldMethod() { }

    public static void main(String[] args) throws Exception {
        title("Annotations");

        section("Custom validation annotations");
        show("valid customer errors", validate(new Customer("Asha", 30)));
        show("invalid customer errors", validate(new Customer(" ", 12)));

        section("Mini JUnit-like test runner");
        runTests(CalculatorTests.class);

        section("Repeatable annotation");
        for (Role r : Customer.class.getAnnotationsByType(Role.class)) line("role: " + r.value());

        section("Built-in annotations");
        line("@Override, @Deprecated, @SuppressWarnings, @FunctionalInterface, @SafeVarargs, @Serial (14)");
        show("oldMethod is @Deprecated", AnnotationsDemo.class.getDeclaredMethod("oldMethod").isAnnotationPresent(Deprecated.class));

        section("Interview questions");
        qa("What are annotations?",
                "Metadata attached to code elements. They don't change behaviour by themselves; compilers, tools or\n"
                        + "frameworks read them (at compile time via annotation processors, or at runtime via reflection).");
        qa("What are meta-annotations?",
                "Annotations on annotations: @Retention (SOURCE / CLASS / RUNTIME), @Target (where allowed),\n"
                        + "@Documented, @Inherited (class annotations inherited by subclasses), @Repeatable.");
        qa("RetentionPolicy SOURCE vs CLASS vs RUNTIME?",
                "SOURCE: discarded by compiler (@Override, Lombok). CLASS: in .class file but not visible at runtime\n"
                        + "(default). RUNTIME: readable via reflection (Spring, JPA, JUnit).");
        qa("What element types can annotation attributes have?",
                "Primitives, String, Class, enums, other annotations, and 1-D arrays of these. No null values.");
        qa("How does Spring use annotations?",
                "Scans the classpath for @Component/@Service etc., reads them via reflection, and creates/wires beans;\n"
                        + "@Transactional/@Async create proxies around beans.");
    }
}
