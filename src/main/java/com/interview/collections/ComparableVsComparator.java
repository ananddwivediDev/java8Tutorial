package com.interview.collections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: Comparable (natural order) vs Comparator (custom order), Java 8 comparator combinators.
 */
public class ComparableVsComparator {

    static class Student implements Comparable<Student> {
        final String name;
        final int age;
        final double gpa;

        Student(String name, int age, double gpa) {
            this.name = name;
            this.age = age;
            this.gpa = gpa;
        }

        String getName() { return name; }
        int getAge() { return age; }
        double getGpa() { return gpa; }

        @Override
        public int compareTo(Student other) {        // natural order: by name
            return this.name.compareTo(other.name);
        }

        @Override
        public String toString() { return name + "(" + age + "," + gpa + ")"; }
    }

    public static void main(String[] args) {
        title("Comparable vs Comparator");

        List<Student> students = new ArrayList<>(List.of(
                new Student("Ravi", 22, 8.1),
                new Student("Asha", 21, 9.2),
                new Student("Kiran", 22, 9.2),
                new Student("Meera", 20, 7.5)));

        section("Comparable - natural ordering (by name)");
        Collections.sort(students);
        show("sorted", students);

        section("Comparator - old style anonymous class");
        students.sort(new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                return Integer.compare(a.age, b.age);
            }
        });
        show("by age", students);

        section("Java 8 Comparator combinators");
        students.sort(Comparator.comparingDouble(Student::getGpa).reversed());
        show("by gpa desc", students);
        students.sort(Comparator.comparing(Student::getGpa, Comparator.reverseOrder())
                .thenComparing(Student::getName));
        show("by gpa desc, then name", students);
        students.sort(Comparator.comparingInt(Student::getAge).thenComparing(Comparator.reverseOrder()));
        show("by age, then reverse natural", students);

        section("Null handling");
        List<String> withNulls = new ArrayList<>(java.util.Arrays.asList("b", null, "a", null, "c"));
        withNulls.sort(Comparator.nullsFirst(Comparator.naturalOrder()));
        show("nullsFirst", withNulls);
        withNulls.sort(Comparator.nullsLast(Comparator.reverseOrder()));
        show("nullsLast reverse", withNulls);

        section("Pitfall: subtraction comparator overflow");
        Comparator<Integer> broken = (a, b) -> a - b;
        show("broken.compare(MIN_VALUE, 1) (should be negative)", broken.compare(Integer.MIN_VALUE, 1));
        show("Integer.compare(MIN_VALUE, 1)", Integer.compare(Integer.MIN_VALUE, 1));

        section("Interview questions");
        qa("Comparable vs Comparator?",
                "Comparable: java.lang, compareTo(T), implemented by the class itself, ONE natural order.\n"
                        + "Comparator: java.util, compare(T,T), separate class/lambda, MANY orderings,\n"
                        + "works for classes you can't modify. Comparator is a functional interface.");
        qa("What should compareTo return?",
                "Negative if this < other, zero if equal, positive if greater. Should be consistent with equals.");
        qa("Why avoid 'return a - b' in comparators?", "Integer overflow can flip the sign. Use Integer.compare.");
        qa("How to sort in descending order?",
                "list.sort(Comparator.reverseOrder()) or comparing(...).reversed() or Collections.reverseOrder().");
        qa("Which sorting algorithm does Collections.sort / Arrays.sort use?",
                "Objects: TimSort (stable, O(n log n)). Primitives: Dual-Pivot Quicksort (not stable).");
    }
}
