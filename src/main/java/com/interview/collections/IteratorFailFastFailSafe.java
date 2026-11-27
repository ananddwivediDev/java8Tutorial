package com.interview.collections;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.interview.util.Printer.*;

/**
 * Topic: Iterator, fail-fast vs fail-safe iterators, ConcurrentModificationException, modCount.
 */
public class IteratorFailFastFailSafe {

    public static void main(String[] args) {
        title("Iterator: Fail-Fast vs Fail-Safe");

        section("Fail-fast: modifying ArrayList during for-each");
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4));
        try {
            for (Integer n : list) {
                if (n == 2) list.remove(n);
            }
        } catch (ConcurrentModificationException e) {
            show("result", "ConcurrentModificationException");
        }

        section("Surprise: removing the SECOND LAST element does not throw");
        List<Integer> sneaky = new ArrayList<>(List.of(1, 2, 3));
        for (Integer n : sneaky) {
            if (n == 2) sneaky.remove(n);     // hasNext() becomes false before the check
        }
        show("list", sneaky);

        section("Correct ways to remove while iterating");
        List<Integer> nums = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        Iterator<Integer> it = nums.iterator();
        while (it.hasNext()) {
            if (it.next() % 2 == 0) it.remove();
        }
        show("Iterator.remove (odds kept)", nums);
        nums.removeIf(n -> n > 3);
        show("removeIf(n > 3)", nums);

        section("Fail-fast HashMap");
        Map<String, Integer> map = new HashMap<>(Map.of("a", 1, "b", 2, "c", 3));
        try {
            for (String k : map.keySet()) map.put(k + "x", 0);
        } catch (ConcurrentModificationException e) {
            show("HashMap put during iteration", "ConcurrentModificationException");
        }

        section("Fail-safe / weakly consistent iterators");
        List<Integer> cow = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
        for (Integer n : cow) {
            if (n == 1) cow.add(4);              // iterator works on a snapshot
        }
        show("CopyOnWriteArrayList", cow);
        Map<String, Integer> chm = new ConcurrentHashMap<>(Map.of("a", 1, "b", 2));
        for (String k : chm.keySet()) chm.put(k + "x", 0);
        show("ConcurrentHashMap size after adding during iteration", chm.size() + " (no exception)");

        section("Iterable and Iterator interface");
        Iterator<String> fromArray = List.of("x", "y").iterator();
        fromArray.forEachRemaining(s -> line("forEachRemaining: " + s));

        section("Interview questions");
        qa("Fail-fast vs fail-safe iterator?",
                "Fail-fast (ArrayList, HashMap): check modCount on each next(); structural change by anyone other\n"
                        + "than the iterator -> ConcurrentModificationException. Best-effort, not guaranteed.\n"
                        + "Fail-safe / weakly consistent (CopyOnWriteArrayList, ConcurrentHashMap): iterate a snapshot or\n"
                        + "tolerate concurrent changes; never throw CME; may not reflect latest updates.");
        qa("What is modCount?",
                "A counter in AbstractList/HashMap incremented on each structural modification; the iterator stores\n"
                        + "expectedModCount and compares them.");
        qa("Iterator vs ListIterator vs Enumeration?",
                "Enumeration: legacy (Vector/Hashtable), read-only. Iterator: forward, can remove.\n"
                        + "ListIterator: List only, bidirectional, add/set/remove, index access.");
        qa("Does ConcurrentModificationException only happen in multithreading?",
                "No! Most commonly it happens in a single thread modifying a collection inside for-each.");
    }
}
