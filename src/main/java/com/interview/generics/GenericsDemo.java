package com.interview.generics;

import java.util.ArrayList;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: generic classes, generic methods, bounded types, multiple bounds, generic interfaces.
 */
public class GenericsDemo {

    // generic class
    static class Box<T> {
        private T value;
        Box(T value) { this.value = value; }
        T get() { return value; }
        void set(T value) { this.value = value; }
        <R> Box<R> map(java.util.function.Function<? super T, ? extends R> fn) { return new Box<>(fn.apply(value)); }
        @Override public String toString() { return "Box(" + value + ")"; }
    }

    // two type parameters
    record Pair<K, V>(K key, V value) {
        static <K, V> Pair<K, V> of(K k, V v) { return new Pair<>(k, v); }
    }

    // bounded type parameter
    static class NumberBox<T extends Number> {
        private final List<T> items = new ArrayList<>();
        void add(T t) { items.add(t); }
        double sum() {
            double s = 0;
            for (T t : items) s += t.doubleValue();     // Number methods available thanks to bound
            return s;
        }
    }

    // generic method with bound: works for any Comparable type
    static <T extends Comparable<? super T>> T max(List<T> list) {
        T best = list.get(0);
        for (T t : list) if (t.compareTo(best) > 0) best = t;
        return best;
    }

    // multiple bounds: class first, then interfaces
    static <T extends Number & Comparable<T>> T clampMin(T a, T b) {
        return a.compareTo(b) < 0 ? a : b;
    }

    // generic interface
    interface Repository<T, ID> {
        void save(T entity);
        T findById(ID id);
    }

    record User(int id, String name) { }

    static class UserRepository implements Repository<User, Integer> {
        private final java.util.Map<Integer, User> store = new java.util.HashMap<>();
        public void save(User u) { store.put(u.id(), u); }
        public User findById(Integer id) { return store.get(id); }
    }

    // generic swap
    static <T> void swap(T[] arr, int i, int j) {
        T tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    public static void main(String[] args) {
        title("Generics");

        section("Generic class");
        Box<String> box = new Box<>("hello");          // diamond operator (Java 7)
        show("box", box);
        show("box.map(String::length)", box.map(String::length));
        Pair<String, Integer> pair = Pair.of("age", 30);
        show("pair", pair);

        section("Bounded type");
        NumberBox<Number> nb = new NumberBox<>();
        nb.add(10);
        nb.add(2.5);
        nb.add(3L);
        show("sum of mixed numbers", nb.sum());
        // NumberBox<String> invalid;  -> compile error: String is not a Number

        section("Generic methods");
        show("max([3,9,4])", max(List.of(3, 9, 4)));
        show("max([pear,apple,zoo])", max(List.of("pear", "apple", "zoo")));
        show("clampMin(5, 3)", clampMin(5, 3));
        String[] arr = {"a", "b", "c"};
        swap(arr, 0, 2);
        show("swap", String.join(",", arr));
        show("explicit type witness", GenericsDemo.<Integer>max(List.of(1, 2)));

        section("Generic interface");
        UserRepository repo = new UserRepository();
        repo.save(new User(1, "Asha"));
        show("findById(1)", repo.findById(1));

        section("Why generics? Type safety at compile time");
        List raw = new ArrayList();                       // raw type - avoid!
        raw.add("string");
        raw.add(42);
        try {
            for (Object o : raw) {
                String s = (String) o;                    // fails at runtime
                line(s);
            }
        } catch (ClassCastException e) {
            show("raw list", "ClassCastException at runtime");
        }

        section("Interview questions");
        qa("What are generics and why use them?",
                "Parameterised types (Java 5). Benefits: compile-time type safety, no explicit casts,\n"
                        + "reusable generic algorithms.");
        qa("What is a bounded type parameter?",
                "<T extends Number> restricts T to Number or subclasses, so Number methods can be called.\n"
                        + "Multiple bounds: <T extends Number & Comparable<T>> (class must be first).");
        qa("Can you create a generic array 'new T[10]'?",
                "No, because of erasure T is unknown at runtime. Use (T[]) new Object[n] or Array.newInstance(cls, n).");
        qa("Can you use primitives as type arguments?", "No: List<int> is invalid; use List<Integer>.");
        qa("Can static fields use the class type parameter?",
                "No. Type parameters belong to instances; static members are shared across all parameterisations.");
        qa("What is the diamond operator?", "new ArrayList<>() - compiler infers type args from context (Java 7).");
        qa("Generic type naming conventions?",
                "T type, E element, K key, V value, N number, R return, S/U second/third types.");
    }
}
