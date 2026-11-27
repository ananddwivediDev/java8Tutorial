package com.interview.modernjava;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import static com.interview.util.Printer.*;

/**
 * Topic: first/last element access across collection types.
 * Runs on Java 17 using the classic APIs, and explains the Java 21 Sequenced Collections API
 * (getFirst/getLast/addFirst/reversed) that unifies them.
 */
public class SequencedCollectionsDemo {

    public static void main(String[] args) {
        title("First / Last Access & Sequenced Collections (Java 21)");

        section("Java 17: every collection type does it differently");
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
        list.add(0, 0);                                   // Java 21: list.addFirst(0)
        show("List first / last", list.get(0) + " / " + list.get(list.size() - 1));   // getFirst()/getLast()
        List<Integer> reversedCopy = new ArrayList<>(list);
        Collections.reverse(reversedCopy);                // Java 21: list.reversed() (a view)
        show("List reversed (copy)", reversedCopy);

        Deque<Integer> deque = new ArrayDeque<>(List.of(1, 2, 3));
        show("Deque getFirst / getLast", deque.getFirst() + " / " + deque.getLast());

        TreeSet<Integer> tree = new TreeSet<>(List.of(5, 1, 9));
        show("TreeSet first / last", tree.first() + " / " + tree.last());
        show("TreeSet descendingSet", tree.descendingSet());

        LinkedHashSet<String> lhs = new LinkedHashSet<>(List.of("a", "b", "c"));
        String last = null;
        for (Iterator<String> it = lhs.iterator(); it.hasNext(); ) last = it.next();   // no direct API!
        show("LinkedHashSet first / last (iterate)", lhs.iterator().next() + " / " + last);

        LinkedHashMap<String, Integer> lhm = new LinkedHashMap<>();
        lhm.put("one", 1);
        lhm.put("two", 2);
        lhm.put("three", 3);
        Map.Entry<String, Integer> lastEntry = null;
        for (Map.Entry<String, Integer> e : lhm.entrySet()) lastEntry = e;
        show("LinkedHashMap first / last entry", lhm.entrySet().iterator().next() + " / " + lastEntry);

        TreeMap<String, Integer> tm = new TreeMap<>(lhm);
        show("TreeMap firstEntry / lastEntry", tm.firstEntry() + " / " + tm.lastEntry());

        section("Java 21: one uniform API (shown, not executed on Java 17)");
        line("list.getFirst(); list.getLast(); list.addFirst(x); list.removeLast(); list.reversed();");
        line("linkedHashSet.getLast(); linkedHashSet.addFirst(x); linkedHashSet.reversed();");
        line("linkedHashMap.firstEntry(); linkedHashMap.putFirst(k, v); linkedHashMap.pollLastEntry();");
        line("New interfaces: SequencedCollection, SequencedSet, SequencedMap");

        section("Interview questions");
        qa("What problem do Sequenced Collections solve (Java 21)?",
                "Before Java 21, getting the last element was different for each type: list.get(size-1),\n"
                        + "deque.getLast(), sortedSet.last(), and LinkedHashSet had no way at all. Java 21 adds one API:\n"
                        + "getFirst/getLast/addFirst/addLast/removeFirst/removeLast/reversed().");
        qa("Which interfaces were added?", "SequencedCollection, SequencedSet, SequencedMap (JEP 431).");
        qa("Does reversed() copy the collection?",
                "No - it returns a view; changes are reflected both ways. Collections.reverse() mutates in place.");
    }
}
