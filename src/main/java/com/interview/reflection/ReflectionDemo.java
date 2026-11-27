package com.interview.reflection;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import static com.interview.util.Printer.*;

/**
 * Topic: Reflection API - inspecting classes, invoking methods, accessing private fields, creating objects.
 */
public class ReflectionDemo {

    static class Product {
        private String name = "Laptop";
        private double price = 50_000;
        public static final String CATEGORY = "Electronics";

        public Product() { }

        private Product(String name, double price) {
            this.name = name;
            this.price = price;
        }

        public String getName() { return name; }

        private double discounted(double percent) { return price - price * percent / 100; }

        @Override
        public String toString() { return "Product{" + name + ", " + price + "}"; }
    }

    public static void main(String[] args) throws Exception {
        title("Reflection API");

        section("Getting a Class object - 3 ways");
        Class<?> c1 = Product.class;
        Class<?> c2 = new Product().getClass();
        Class<?> c3 = Class.forName("com.interview.reflection.ReflectionDemo$Product");
        show("all the same Class object", c1 == c2 && c2 == c3);

        section("Inspecting");
        show("simple name", c1.getSimpleName());
        show("modifiers", Modifier.toString(c1.getModifiers()));
        show("superclass", c1.getSuperclass().getSimpleName());
        show("declared fields", Arrays.stream(c1.getDeclaredFields())
                .map(f -> Modifier.toString(f.getModifiers()) + " " + f.getType().getSimpleName() + " " + f.getName()).toList());
        show("declared methods", Arrays.stream(c1.getDeclaredMethods()).map(Method::getName).sorted().toList());
        show("constructors", c1.getDeclaredConstructors().length);

        section("Reading and writing a private field");
        Product p = new Product();
        Field priceField = c1.getDeclaredField("price");
        priceField.setAccessible(true);                   // bypass 'private'
        show("private price", priceField.get(p));
        priceField.set(p, 99.0);
        show("after set", p);

        section("Invoking a private method");
        Method m = c1.getDeclaredMethod("discounted", double.class);
        m.setAccessible(true);
        show("discounted(10)", m.invoke(p, 10.0));

        section("Creating objects via constructors");
        Product viaDefault = (Product) c1.getDeclaredConstructor().newInstance();
        Constructor<?> priv = c1.getDeclaredConstructor(String.class, double.class);
        priv.setAccessible(true);
        Product viaPrivate = (Product) priv.newInstance("Phone", 20_000.0);
        show("default ctor", viaDefault);
        show("private ctor", viaPrivate);

        section("Static final field");
        show("CATEGORY", c1.getField("CATEGORY").get(null));

        section("Interview questions");
        qa("What is reflection?",
                "The ability to inspect and manipulate classes, fields, methods and constructors at runtime\n"
                        + "(java.lang.reflect). Used by frameworks: Spring DI, Hibernate, JUnit, Jackson, IDEs.");
        qa("Drawbacks of reflection?",
                "Slower (no JIT inlining, security checks), breaks encapsulation, no compile-time checking,\n"
                        + "can fail with strong encapsulation in modules (InaccessibleObjectException) unless the package is opened.");
        qa("getMethods() vs getDeclaredMethods()?",
                "getMethods: all PUBLIC methods including inherited ones. getDeclaredMethods: all methods declared in\n"
                        + "this class (any access), not inherited. Same for fields/constructors.");
        qa("Can reflection break a singleton?", "Yes, via a private constructor - see designpatterns/SingletonPattern.");
        qa("What is MethodHandle?",
                "java.lang.invoke (Java 7) - a faster, typed, JIT-friendly alternative to reflection used by lambdas/invokedynamic.");
    }
}
