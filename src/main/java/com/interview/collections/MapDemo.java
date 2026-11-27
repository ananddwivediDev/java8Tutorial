package com.interview.collections;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.WeakHashMap;

import static com.interview.util.Printer.*;

/**
 * Topic: HashMap, LinkedHashMap, TreeMap, Hashtable, Java 8 Map API (getOrDefault, merge, compute...),
 * iteration, special maps.
 */
public class MapDemo {

    public static void main(String[] args) {
        title("Map: HashMap, LinkedHashMap, TreeMap & Java 8 Map API");

        section("Basic operations");
        Map<String, Integer> stock = new HashMap<>();
        stock.put("apple", 10);
        stock.put("banana", 5);
        show("put returns previous value", stock.put("apple", 12));
        show("get(apple)", stock.get("apple"));
        show("get(missing)", stock.get("missing"));
        show("containsKey / containsValue", stock.containsKey("banana") + " / " + stock.containsValue(5));
        stock.put(null, 0);                       // HashMap allows one null key
        show("HashMap with null key", stock);
        stock.remove(null);

        section("Java 8 Map methods");
        show("getOrDefault(kiwi, 0)", stock.getOrDefault("kiwi", 0));
        stock.putIfAbsent("kiwi", 7);
        stock.putIfAbsent("apple", 999);          // ignored - key exists
        show("after putIfAbsent", stock);
        stock.merge("apple", 3, Integer::sum);    // add to existing
        stock.merge("mango", 1, Integer::sum);    // insert new
        show("after merge", stock);
        stock.compute("banana", (k, v) -> v == null ? 1 : v * 2);
        stock.computeIfAbsent("grape", k -> k.length());
        stock.computeIfPresent("kiwi", (k, v) -> null);   // returning null REMOVES the entry
        show("after compute*", stock);
        stock.replaceAll((k, v) -> v + 100);
        show("after replaceAll", stock);

        section("Word frequency - classic interview question");
        String text = "the quick brown fox jumps over the lazy dog the end";
        Map<String, Integer> freq = new TreeMap<>();
        for (String w : text.split(" ")) freq.merge(w, 1, Integer::sum);
        show("frequency", freq);

        section("Iteration (entrySet is the efficient way)");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            if (e.getValue() > 1) sb.append(e.getKey()).append('=').append(e.getValue()).append(' ');
        }
        show("entrySet loop (count>1)", sb.toString().trim());
        sb.setLength(0);
        freq.forEach((k, v) -> sb.append(k.charAt(0)));
        show("forEach first letters", sb);

        section("Ordering: HashMap vs LinkedHashMap vs TreeMap");
        String[] keys = {"zebra", "apple", "mango"};
        Map<String, Integer> hash = new HashMap<>(), linked = new LinkedHashMap<>(), tree = new TreeMap<>();
        for (String k : keys) { hash.put(k, 1); linked.put(k, 1); tree.put(k, 1); }
        show("HashMap", hash.keySet());
        show("LinkedHashMap", linked.keySet());
        show("TreeMap", tree.keySet());

        section("NavigableMap");
        NavigableMap<Integer, String> grades = new TreeMap<>(Map.of(90, "A", 75, "B", 60, "C", 0, "F"));
        show("grade for 82 (floorEntry)", grades.floorEntry(82).getValue());
        show("headMap(75)", grades.headMap(75));
        show("descendingMap", grades.descendingMap());

        section("Special maps");
        Map<String, String> identity = new IdentityHashMap<>();
        identity.put(new String("k"), "1");
        identity.put(new String("k"), "2");
        show("IdentityHashMap size (uses ==)", identity.size());
        Map<Object, String> weak = new WeakHashMap<>();
        weak.put(new Object(), "evicted after GC when key is unreachable");
        show("WeakHashMap", "entries removed when keys are only weakly reachable");
        try {
            new Hashtable<String, String>().put(null, "x");
        } catch (NullPointerException e) {
            show("Hashtable.put(null,..)", "NullPointerException");
        }
        show("Map.of / Map.entry (Java 9)", Map.of("a", 1).entrySet() + " " + Map.entry("k", "v"));

        section("Interview questions");
        qa("HashMap vs Hashtable vs ConcurrentHashMap?",
                "HashMap: not synchronized, one null key + null values, fail-fast iterators.\n"
                        + "Hashtable: legacy, every method synchronized, no nulls.\n"
                        + "ConcurrentHashMap: thread-safe with fine-grained locking/CAS, no nulls, weakly consistent iterators.");
        qa("HashMap vs TreeMap vs LinkedHashMap?",
                "HashMap O(1) no order; LinkedHashMap O(1) insertion/access order; TreeMap O(log n) sorted (Red-Black tree).");
        qa("Why does ConcurrentHashMap not allow null?",
                "Ambiguity: get() returning null can't tell 'absent' from 'mapped to null' without a race-free containsKey.");
        qa("What is the difference between put and putIfAbsent / computeIfAbsent?",
                "put overwrites. putIfAbsent inserts only if absent (value computed eagerly).\n"
                        + "computeIfAbsent computes the value lazily only when needed - great for multimaps:\n"
                        + "map.computeIfAbsent(key, k -> new ArrayList<>()).add(v)");
        qa("How do you sort a HashMap by values?",
                "map.entrySet().stream().sorted(Map.Entry.comparingByValue()) and collect into LinkedHashMap\n"
                        + "(see collections/CollectionsInterviewQuestions).");
    }
}
