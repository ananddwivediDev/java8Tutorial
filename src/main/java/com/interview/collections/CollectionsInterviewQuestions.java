package com.interview.collections;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.interview.util.Printer.*;

/**
 * Collections coding questions: LRU cache, sort map by value, frequency, hierarchy theory.
 */
public class CollectionsInterviewQuestions {

    /** LRU cache using LinkedHashMap access order - frequently asked! */
    static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;

        LRUCache(int capacity) {
            super(capacity, 0.75f, true);    // accessOrder = true
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    /** LRU cache from scratch: HashMap + doubly linked list, O(1) get/put. */
    static class ManualLRUCache {
        private static class Node {
            int key, value;
            Node prev, next;
            Node(int k, int v) { key = k; value = v; }
        }

        private final int capacity;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);   // sentinels

        ManualLRUCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        int get(int key) {
            Node n = map.get(key);
            if (n == null) return -1;
            unlink(n);
            addFront(n);
            return n.value;
        }

        void put(int key, int value) {
            Node n = map.get(key);
            if (n != null) {
                n.value = value;
                unlink(n);
                addFront(n);
                return;
            }
            if (map.size() == capacity) {
                Node lru = tail.prev;
                unlink(lru);
                map.remove(lru.key);
            }
            n = new Node(key, value);
            map.put(key, n);
            addFront(n);
        }

        private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }

        private void addFront(Node n) {
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node n = head.next; n != tail; n = n.next) sb.append(n.key).append(n.next != tail ? ", " : "");
            return sb.append("] (most recent first)").toString();
        }
    }

    public static void main(String[] args) {
        title("Collections - Interview Questions & Coding");

        qa("Explain the Collection framework hierarchy.",
                "Iterable -> Collection -> List (ArrayList, LinkedList, Vector->Stack)\n"
                        + "                     -> Set (HashSet->LinkedHashSet, SortedSet->NavigableSet->TreeSet)\n"
                        + "                     -> Queue (PriorityQueue, Deque->ArrayDeque/LinkedList)\n"
                        + "Map is separate: HashMap->LinkedHashMap, SortedMap->NavigableMap->TreeMap, Hashtable,\n"
                        + "ConcurrentHashMap, WeakHashMap, IdentityHashMap, EnumMap.");

        qa("Collection vs Collections?",
                "Collection is the root interface. Collections is a utility class with static methods\n"
                        + "(sort, reverse, shuffle, unmodifiableX, synchronizedX, emptyList, frequency, max...).");
        List<Integer> nums = Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6);
        show("Collections.max", Collections.max(nums));
        show("Collections.frequency(1)", Collections.frequency(nums, 1));

        qa("Implement an LRU cache.",
                "Easiest: LinkedHashMap(accessOrder=true) + removeEldestEntry. From scratch: HashMap + doubly linked list.");
        LRUCache<String, Integer> lru = new LRUCache<>(3);
        lru.put("a", 1);
        lru.put("b", 2);
        lru.put("c", 3);
        lru.get("a");               // a becomes most recently used
        lru.put("d", 4);            // evicts b (least recently used)
        show("LinkedHashMap LRU (oldest first)", lru.keySet());
        ManualLRUCache manual = new ManualLRUCache(2);
        manual.put(1, 1);
        manual.put(2, 2);
        manual.get(1);
        manual.put(3, 3);           // evicts 2
        show("manual LRU", manual + ", get(2)=" + manual.get(2));

        qa("Sort a HashMap by values (descending).", "Stream the entrySet, sort with comparingByValue, collect into LinkedHashMap.");
        Map<String, Integer> marks = Map.of("Asha", 88, "Ravi", 95, "Kiran", 72, "Meera", 95);
        Map<String, Integer> sorted = marks.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        show("sorted by value", sorted);

        qa("Find the first non-repeated character in a string.", "LinkedHashMap keeps insertion order of counts.");
        String s = "swiss";
        Map<Character, Integer> counts = new LinkedHashMap<>();
        for (char c : s.toCharArray()) counts.merge(c, 1, Integer::sum);
        char first = counts.entrySet().stream().filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey).findFirst().orElse('-');
        show("first non-repeated in 'swiss'", first);

        qa("How to make a collection thread-safe?",
                "Collections.synchronizedList/Map/Set (coarse lock), or concurrent classes:\n"
                        + "ConcurrentHashMap, CopyOnWriteArrayList, ConcurrentLinkedQueue, BlockingQueues.");

        qa("Which collections allow null?",
                "ArrayList, LinkedList, HashSet, LinkedHashSet, HashMap (1 key), LinkedHashMap: yes.\n"
                        + "TreeMap/TreeSet (natural ordering), Hashtable, ConcurrentHashMap, ArrayDeque, List.of: no.");

        qa("Can we add elements to a List returned by Arrays.asList / List.of?",
                "Arrays.asList: fixed-size (set allowed, add/remove throw). List.of: fully immutable.");

        qa("What is the time complexity of common collection operations?",
                "ArrayList get O(1), add O(1)*, remove(i) O(n), contains O(n)\n"
                        + "LinkedList add/remove at ends O(1), get O(n)\n"
                        + "HashMap/HashSet get/put/contains O(1) average\n"
                        + "TreeMap/TreeSet O(log n)\n"
                        + "PriorityQueue offer/poll O(log n), peek O(1)");
    }
}
