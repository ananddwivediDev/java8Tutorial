package com.interview.collections;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Stack;

import static com.interview.util.Printer.*;

/**
 * Topic: Queue, Deque, ArrayDeque as stack/queue, PriorityQueue (min/max heap), top-K problem.
 */
public class QueueAndDequeDemo {

    record Task(String name, int priority) { }

    public static void main(String[] args) {
        title("Queue, Deque, PriorityQueue, Stack");

        section("Queue (FIFO) - offer/poll/peek vs add/remove/element");
        Queue<String> queue = new LinkedList<>();
        queue.offer("A");
        queue.offer("B");
        queue.offer("C");
        show("peek", queue.peek());
        show("poll", queue.poll());
        show("queue", queue);
        Queue<String> empty = new ArrayDeque<>();
        show("poll on empty (returns null)", empty.poll());
        try {
            empty.remove();
        } catch (java.util.NoSuchElementException e) {
            show("remove on empty", "NoSuchElementException");
        }

        section("ArrayDeque as Stack (LIFO) - preferred over Stack class");
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        show("stack", stack);
        show("pop", stack.pop());
        show("peek", stack.peek());
        Stack<Integer> legacy = new Stack<>();   // extends Vector - synchronized, legacy
        legacy.push(10);
        show("legacy Stack", legacy);

        section("Balanced parentheses (classic stack problem)");
        for (String s : List.of("{[()]}", "([)]", "((")) show(s, isBalanced(s));

        section("PriorityQueue - min heap by default");
        PriorityQueue<Integer> minHeap = new PriorityQueue<>(List.of(5, 1, 8, 3, 2));
        StringBuilder sb = new StringBuilder();
        while (!minHeap.isEmpty()) sb.append(minHeap.poll()).append(' ');
        show("polled in order", sb.toString().trim());

        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());
        maxHeap.addAll(List.of(5, 1, 8, 3, 2));
        show("max heap peek", maxHeap.peek());

        PriorityQueue<Task> tasks = new PriorityQueue<>(Comparator.comparingInt(Task::priority));
        tasks.add(new Task("deploy", 3));
        tasks.add(new Task("hotfix", 1));
        tasks.add(new Task("docs", 5));
        show("highest priority task", tasks.poll());

        section("Top K largest elements using a min-heap of size K");
        show("top 3 of [7,10,4,3,20,15]", topK(new int[]{7, 10, 4, 3, 20, 15}, 3));

        section("Interview questions");
        qa("offer/poll/peek vs add/remove/element?",
                "Same operations; first group returns false/null on failure, second throws exceptions.");
        qa("Why prefer ArrayDeque over Stack and LinkedList?",
                "Stack extends Vector (synchronized, legacy). ArrayDeque is a resizable circular array: faster,\n"
                        + "less memory than LinkedList nodes. ArrayDeque does not allow null.");
        qa("How is PriorityQueue implemented?",
                "As a binary heap in an array. offer/poll O(log n), peek O(1). Iteration order is NOT sorted.");
        qa("How to find the Kth largest element?",
                "Keep a min-heap of size K; anything bigger than the top replaces it. O(n log k).");
        qa("What are BlockingQueue implementations?",
                "ArrayBlockingQueue, LinkedBlockingQueue, PriorityBlockingQueue, DelayQueue, SynchronousQueue\n"
                        + "(see multithreading/ProducerConsumer).");
    }

    static boolean isBalanced(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '(', '[', '{' -> stack.push(c);
                case ')' -> { if (stack.isEmpty() || stack.pop() != '(') return false; }
                case ']' -> { if (stack.isEmpty() || stack.pop() != '[') return false; }
                case '}' -> { if (stack.isEmpty() || stack.pop() != '{') return false; }
                default -> { }
            }
        }
        return stack.isEmpty();
    }

    static List<Integer> topK(int[] nums, int k) {
        PriorityQueue<Integer> heap = new PriorityQueue<>();
        for (int n : nums) {
            heap.offer(n);
            if (heap.size() > k) heap.poll();
        }
        List<Integer> result = new java.util.ArrayList<>(heap);
        result.sort(Comparator.reverseOrder());
        return result;
    }
}
