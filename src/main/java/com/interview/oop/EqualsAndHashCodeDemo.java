package com.interview.oop;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.interview.util.Printer.*;

/**
 * Topic: equals/hashCode contract and what breaks when you violate it.
 */
public class EqualsAndHashCodeDemo {

    // only equals overridden - BROKEN in hash based collections
    static class BadKey {
        final String id;
        BadKey(String id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadKey other && id.equals(other.id);
        }
    }

    // correct implementation
    static final class Employee {
        private final int id;
        private final String name;

        Employee(int id, String name) { this.id = id; this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;                         // 1. same reference
            if (o == null || getClass() != o.getClass()) return false;  // 2. null & type check
            Employee that = (Employee) o;
            return id == that.id && Objects.equals(name, that.name);    // 3. compare significant fields
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);                      // same fields as equals
        }

        @Override
        public String toString() { return "Employee(" + id + "," + name + ")"; }
    }

    // mutable key - hashCode changes after insertion
    static class MutableKey {
        int value;
        MutableKey(int v) { value = v; }
        @Override public boolean equals(Object o) { return o instanceof MutableKey m && m.value == value; }
        @Override public int hashCode() { return value; }
    }

    public static void main(String[] args) {
        title("equals() and hashCode()");

        section("Only equals() overridden");
        Set<BadKey> badSet = new HashSet<>();
        badSet.add(new BadKey("A"));
        badSet.add(new BadKey("A"));
        show("equals", new BadKey("A").equals(new BadKey("A")));
        show("HashSet size (should be 1)", badSet.size());

        section("Both overridden correctly");
        Set<Employee> set = new HashSet<>();
        set.add(new Employee(1, "Asha"));
        set.add(new Employee(1, "Asha"));
        show("HashSet size", set.size());
        Map<Employee, String> map = new HashMap<>();
        map.put(new Employee(2, "Ravi"), "Developer");
        show("map.get(new Employee(2,Ravi))", map.get(new Employee(2, "Ravi")));

        section("Mutating a key after insertion");
        Map<MutableKey, String> m = new HashMap<>();
        MutableKey key = new MutableKey(1);
        m.put(key, "value");
        key.value = 2;                             // hash bucket is now wrong
        show("m.get(key)", m.get(key));
        show("m.containsKey(key)", m.containsKey(key));
        show("m.size()", m.size() + "  <- entry is 'lost'");

        section("Interview questions");
        qa("What is the equals() and hashCode() contract?",
                "If a.equals(b) then a.hashCode() == b.hashCode() (MUST).\n"
                        + "Equal hash codes do NOT imply equals (collisions are allowed).\n"
                        + "equals must be reflexive, symmetric, transitive, consistent, and x.equals(null) == false.");
        qa("What happens if you override equals but not hashCode?",
                "Equal objects land in different buckets, so HashMap/HashSet treat them as different keys (shown above).");
        qa("What happens if hashCode always returns the same constant?",
                "Still correct, but every entry goes to one bucket: O(n) lookups (O(log n) after treeification in Java 8).");
        qa("getClass() vs instanceof inside equals?",
                "getClass() is strict (subclasses never equal parent) and keeps symmetry.\n"
                        + "instanceof allows subclasses but can break symmetry if a subclass adds fields.");
        qa("Why should HashMap keys be immutable?",
                "If a key's hashCode changes after insertion the entry can no longer be found (shown above).");
        qa("Default implementation of hashCode and equals?",
                "Object.equals is ==. Object.hashCode is an identity hash (often derived from a random/thread-local\n"
                        + "number, not literally the memory address).");
    }
}
