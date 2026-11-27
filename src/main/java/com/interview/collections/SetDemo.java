package com.interview.collections;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;

import static com.interview.util.Printer.*;

/**
 * Topic: HashSet vs LinkedHashSet vs TreeSet, set operations, NavigableSet.
 */
public class SetDemo {

    public static void main(String[] args) {
        title("Set: HashSet, LinkedHashSet, TreeSet");

        List<String> input = List.of("banana", "apple", "cherry", "apple", "date");

        section("Ordering differences");
        show("HashSet (no order)", new HashSet<>(input));
        show("LinkedHashSet (insertion order)", new LinkedHashSet<>(input));
        show("TreeSet (sorted)", new TreeSet<>(input));
        TreeSet<String> byLength = new TreeSet<>(Comparator.comparing(String::length).thenComparing(s -> s));
        byLength.addAll(input);
        show("TreeSet with comparator", byLength);

        section("add() returns false for duplicates");
        Set<Integer> set = new HashSet<>();
        show("add(1)", set.add(1));
        show("add(1) again", set.add(1));
        show("HashSet allows one null", set.add(null));

        section("Set operations");
        Set<Integer> a = new HashSet<>(List.of(1, 2, 3, 4));
        Set<Integer> b = new HashSet<>(List.of(3, 4, 5));
        Set<Integer> union = new TreeSet<>(a);
        union.addAll(b);
        Set<Integer> intersection = new TreeSet<>(a);
        intersection.retainAll(b);
        Set<Integer> difference = new TreeSet<>(a);
        difference.removeAll(b);
        show("union", union);
        show("intersection", intersection);
        show("difference a-b", difference);

        section("NavigableSet (TreeSet) methods");
        NavigableSet<Integer> nums = new TreeSet<>(List.of(10, 20, 30, 40, 50));
        show("first / last", nums.first() + " / " + nums.last());
        show("floor(25) <=", nums.floor(25));
        show("ceiling(25) >=", nums.ceiling(25));
        show("lower(30) <", nums.lower(30));
        show("higher(30) >", nums.higher(30));
        show("headSet(30)", nums.headSet(30));
        show("tailSet(30)", nums.tailSet(30));
        show("descendingSet", nums.descendingSet());
        show("pollFirst", nums.pollFirst());

        section("TreeSet and null / non-comparable");
        try {
            new TreeSet<String>().add(null);
        } catch (NullPointerException e) {
            show("TreeSet.add(null)", "NullPointerException");
        }
        try {
            new TreeSet<Object>().add(new Object());
        } catch (ClassCastException e) {
            show("TreeSet.add(new Object())", "ClassCastException (not Comparable)");
        }

        section("Interview questions");
        qa("How does HashSet work internally?",
                "It is backed by a HashMap: elements are stored as KEYS with a dummy constant value (PRESENT).\n"
                        + "So uniqueness depends on hashCode() and equals().");
        qa("HashSet vs LinkedHashSet vs TreeSet?",
                "HashSet: O(1), no order, one null.\n"
                        + "LinkedHashSet: O(1), insertion order (doubly linked list across entries).\n"
                        + "TreeSet: O(log n), sorted (Red-Black tree via TreeMap), no null with natural ordering.");
        qa("How does TreeSet decide duplicates?",
                "Using compareTo()/compare() == 0, NOT equals(). Keep the comparator consistent with equals.");
        qa("How to remove duplicates from a list but keep order?",
                "new ArrayList<>(new LinkedHashSet<>(list)) or list.stream().distinct().toList().");
    }
}
