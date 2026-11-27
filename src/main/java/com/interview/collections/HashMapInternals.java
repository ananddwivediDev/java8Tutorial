package com.interview.collections;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.interview.util.Printer.*;

/**
 * "How does HashMap work internally?" - THE most asked collections question.
 * This class explains it and implements a simplified HashMap from scratch.
 */
public class HashMapInternals {

    /** Simplified HashMap: array of buckets, each bucket is a linked list of nodes. */
    static class MyHashMap<K, V> {
        private static final int DEFAULT_CAPACITY = 16;      // always power of two
        private static final float LOAD_FACTOR = 0.75f;

        static class Node<K, V> {
            final int hash;
            final K key;
            V value;
            Node<K, V> next;

            Node(int hash, K key, V value, Node<K, V> next) {
                this.hash = hash;
                this.key = key;
                this.value = value;
                this.next = next;
            }
        }

        @SuppressWarnings("unchecked")
        private Node<K, V>[] table = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
        private int size;
        private int resizeCount;

        // same trick as java.util.HashMap: mix high bits into low bits
        static int hash(Object key) {
            int h;
            return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
        }

        // index = hash & (n - 1)  ==  hash % n   when n is a power of two
        private int indexFor(int hash, int length) {
            return hash & (length - 1);
        }

        public V put(K key, V value) {
            int hash = hash(key);
            int index = indexFor(hash, table.length);
            for (Node<K, V> n = table[index]; n != null; n = n.next) {
                if (n.hash == hash && Objects.equals(n.key, key)) {   // key exists -> replace value
                    V old = n.value;
                    n.value = value;
                    return old;
                }
            }
            table[index] = new Node<>(hash, key, value, table[index]);   // collision -> chain
            if (++size > table.length * LOAD_FACTOR) resize();
            return null;
        }

        public V get(K key) {
            int hash = hash(key);
            for (Node<K, V> n = table[indexFor(hash, table.length)]; n != null; n = n.next) {
                if (n.hash == hash && Objects.equals(n.key, key)) return n.value;
            }
            return null;
        }

        public V remove(K key) {
            int hash = hash(key);
            int index = indexFor(hash, table.length);
            Node<K, V> prev = null;
            for (Node<K, V> n = table[index]; n != null; prev = n, n = n.next) {
                if (n.hash == hash && Objects.equals(n.key, key)) {
                    if (prev == null) table[index] = n.next;
                    else prev.next = n.next;
                    size--;
                    return n.value;
                }
            }
            return null;
        }

        @SuppressWarnings("unchecked")
        private void resize() {
            Node<K, V>[] old = table;
            table = (Node<K, V>[]) new Node[old.length * 2];     // double the capacity
            resizeCount++;
            for (Node<K, V> head : old) {
                for (Node<K, V> n = head; n != null; ) {
                    Node<K, V> next = n.next;
                    int idx = indexFor(n.hash, table.length);    // rehash into new table
                    n.next = table[idx];
                    table[idx] = n;
                    n = next;
                }
            }
        }

        public int size() { return size; }
        int capacity() { return table.length; }
        int resizes() { return resizeCount; }
    }

    /** All instances collide into one bucket - shows chaining. */
    record CollidingKey(String name) {
        @Override public int hashCode() { return 42; }
    }

    public static void main(String[] args) {
        title("HashMap Internal Working");

        section("Our own HashMap implementation");
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 0; i < 20; i++) map.put("key" + i, i);
        show("size", map.size());
        show("get(key7)", map.get("key7"));
        show("put existing key returns old value", map.put("key7", 700));
        show("get(key7) now", map.get("key7"));
        show("remove(key3)", map.remove("key3"));
        show("capacity after 20 inserts (16 * 0.75 = 12 threshold)", map.capacity());
        show("resize count", map.resizes());
        map.put(null, -1);
        show("null key stored in bucket 0", map.get(null));

        section("Collisions");
        MyHashMap<CollidingKey, String> collide = new MyHashMap<>();
        collide.put(new CollidingKey("A"), "first");
        collide.put(new CollidingKey("B"), "second");
        show("same hashCode, different keys -> both kept", collide.get(new CollidingKey("A")) + ", "
                + collide.get(new CollidingKey("B")));

        section("Index calculation");
        String key = "Java";
        int h = MyHashMap.hash(key);
        show("\"Java\".hashCode()", key.hashCode());
        show("spread hash h ^ (h >>> 16)", h);
        show("bucket index (h & 15)", h & 15);

        Map<String, Integer> real = new HashMap<>(64);   // tip: pre-size to avoid resizes
        real.put("x", 1);

        section("Interview questions");
        qa("How does HashMap work internally?",
                "1. Backed by an array of buckets (Node<K,V>[] table), default capacity 16, load factor 0.75.\n"
                        + "2. put(k,v): compute hash = k.hashCode() ^ (h >>> 16); index = hash & (n-1).\n"
                        + "3. Empty bucket -> new node. Otherwise walk the chain: if equals() matches replace value,\n"
                        + "   else append node (collision).\n"
                        + "4. If size > capacity * loadFactor -> resize to 2x and redistribute nodes.\n"
                        + "5. get(k): same hash & index, then compare hash and equals() along the chain.");
        qa("What changed in Java 8 HashMap?",
                "When a bucket's chain exceeds 8 nodes (TREEIFY_THRESHOLD) and capacity >= 64,\n"
                        + "the list becomes a Red-Black tree: worst case O(log n) instead of O(n).\n"
                        + "Untreeify at 6. Also: new nodes appended at tail (Java 7 inserted at head, causing\n"
                        + "infinite loops on concurrent resize).");
        qa("Why is capacity always a power of 2?",
                "So index = hash & (n-1) is a fast replacement for modulo and all buckets are reachable.");
        qa("Why the (h ^ h >>> 16) step?",
                "With small tables only the low bits are used; mixing in high bits reduces collisions.");
        qa("What is load factor and threshold?",
                "Threshold = capacity * loadFactor (16*0.75 = 12). Exceeding it triggers resize.\n"
                        + "Higher load factor = less memory, more collisions.");
        qa("Where is the null key stored?", "hash(null) = 0, so in bucket 0. Only one null key allowed.");
        qa("What is the time complexity of HashMap operations?",
                "Average O(1) for get/put/remove; worst case O(log n) in Java 8+ (treeified bucket), O(n) before.");
        qa("Is HashMap thread-safe? What can go wrong?",
                "No. Concurrent puts can lose updates, and in Java 7 concurrent resize could create a cycle.\n"
                        + "Use ConcurrentHashMap.");
    }
}
