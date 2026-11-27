package com.interview.collections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Vector;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.interview.util.Printer.*;

/**
 * Topic: ArrayList vs LinkedList vs Vector vs CopyOnWriteArrayList, List operations, immutable lists.
 */
public class ListDemo {

    public static void main(String[] args) {
        title("List: ArrayList, LinkedList, Vector");

        section("ArrayList basics");
        List<String> list = new ArrayList<>();      // default capacity 10, grows by 50%
        list.add("Java");
        list.add("Python");
        list.add(0, "Go");
        list.addAll(List.of("Rust", "Java"));
        show("list", list);
        show("get(1)", list.get(1));
        show("indexOf(Java) / lastIndexOf(Java)", list.indexOf("Java") + " / " + list.lastIndexOf("Java"));
        show("contains(Rust)", list.contains("Rust"));
        list.set(1, "Kotlin");
        show("after set(1, Kotlin)", list);
        list.removeIf(s -> s.startsWith("R"));     // Java 8
        show("after removeIf(startsWith R)", list);
        list.replaceAll(String::toUpperCase);      // Java 8
        show("after replaceAll(toUpperCase)", list);
        Collections.sort(list);
        show("sorted", list);
        show("subList(0,2)", list.subList(0, 2));

        section("LinkedList as List + Deque");
        LinkedList<Integer> linked = new LinkedList<>(List.of(2, 3));
        linked.addFirst(1);
        linked.addLast(4);
        show("linked", linked);
        show("peekFirst / peekLast", linked.peekFirst() + " / " + linked.peekLast());
        linked.removeFirst();
        show("after removeFirst", linked);

        section("ListIterator (bidirectional, can modify)");
        ListIterator<Integer> it = linked.listIterator();
        while (it.hasNext()) {
            int v = it.next();
            if (v == 3) it.set(30);
            if (v == 4) it.add(5);
        }
        show("after ListIterator edits", linked);

        section("Thread-safe lists");
        List<Integer> vector = new Vector<>(List.of(1, 2));        // legacy, synchronized methods
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        List<Integer> cow = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
        for (Integer i : cow) {
            if (i == 2) cow.add(99);        // no ConcurrentModificationException - iterates snapshot
        }
        show("Vector", vector);
        show("synchronizedList", syncList);
        show("CopyOnWriteArrayList", cow);

        section("Immutable lists (Java 9+)");
        List<String> immutable = List.of("a", "b");
        try {
            immutable.add("c");
        } catch (UnsupportedOperationException e) {
            show("List.of().add", "UnsupportedOperationException");
        }
        try {
            List.of("a", null);
        } catch (NullPointerException e) {
            show("List.of(null)", "NullPointerException");
        }
        show("Collections.nCopies(3,\"x\")", Collections.nCopies(3, "x"));

        section("Interview questions");
        qa("ArrayList vs LinkedList?",
                "ArrayList: dynamic array; get(i) O(1); add at end amortised O(1); insert/remove in middle O(n) (shift);\n"
                        + "  cache friendly, less memory.\n"
                        + "LinkedList: doubly linked list; get(i) O(n); add/remove at ends O(1); insert in middle O(1)\n"
                        + "  once positioned; extra memory per node. In practice ArrayList is almost always faster.");
        qa("How does ArrayList grow?",
                "When full, creates a new array of size old + old/2 (1.5x) and copies elements (Arrays.copyOf).\n"
                        + "A new ArrayList() starts with an empty array; capacity 10 is allocated on first add.");
        qa("ArrayList vs Vector?",
                "Vector is synchronized (slow), grows 2x, legacy (Java 1.0). Use ArrayList or CopyOnWriteArrayList.");
        qa("When to use CopyOnWriteArrayList?",
                "Many reads, rare writes (listeners, config). Every write copies the whole array; iterators never throw CME.");
        qa("How to make an ArrayList read-only?",
                "Collections.unmodifiableList(list) (view) or List.copyOf(list) (Java 10, real copy).");
        qa("How to remove elements while iterating?",
                "Iterator.remove(), removeIf() (Java 8), or iterate backwards by index. Not list.remove() in for-each.");
        qa("What is RandomAccess?",
                "Marker interface implemented by ArrayList/Vector telling algorithms index access is fast.");
    }
}
