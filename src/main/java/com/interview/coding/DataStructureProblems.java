package com.interview.coding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import static com.interview.util.Printer.*;

/**
 * Data structure questions: linked list (reverse, cycle, middle, merge), stack via queues,
 * min-stack, binary tree traversals / height / BST validation / LCA.
 */
public class DataStructureProblems {

    // ---------------- Linked list ----------------
    static class ListNode {
        int val;
        ListNode next;
        ListNode(int val) { this.val = val; }
    }

    static ListNode build(int... values) {
        ListNode dummy = new ListNode(0), cur = dummy;
        for (int v : values) { cur.next = new ListNode(v); cur = cur.next; }
        return dummy.next;
    }

    static String str(ListNode head) {
        StringBuilder sb = new StringBuilder();
        for (ListNode n = head; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "->" : "");
        return sb.toString();
    }

    static ListNode reverse(ListNode head) {
        ListNode prev = null;
        while (head != null) {
            ListNode next = head.next;
            head.next = prev;
            prev = head;
            head = next;
        }
        return prev;
    }

    static ListNode middle(ListNode head) {            // slow/fast pointers
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }

    static boolean hasCycle(ListNode head) {          // Floyd's tortoise and hare
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) return true;
        }
        return false;
    }

    static ListNode mergeSorted(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; } else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;
        return dummy.next;
    }

    static ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode fast = dummy, slow = dummy;
        for (int i = 0; i <= n; i++) fast = fast.next;
        while (fast != null) { fast = fast.next; slow = slow.next; }
        slow.next = slow.next.next;
        return dummy.next;
    }

    // ---------------- Stack / Queue ----------------
    static class StackUsingQueue {
        private final Queue<Integer> q = new LinkedList<>();
        void push(int x) {
            q.add(x);
            for (int i = 0; i < q.size() - 1; i++) q.add(q.remove());   // rotate so newest is at front
        }
        int pop() { return q.remove(); }
    }

    static class QueueUsingStacks {
        private final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        void enqueue(int x) { in.push(x); }
        int dequeue() {
            if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());   // amortised O(1)
            return out.pop();
        }
    }

    static class MinStack {                            // getMin in O(1)
        private final Deque<int[]> stack = new ArrayDeque<>();   // [value, minSoFar]
        void push(int x) { stack.push(new int[]{x, stack.isEmpty() ? x : Math.min(x, stack.peek()[1])}); }
        int pop() { return stack.pop()[0]; }
        int min() { return stack.peek()[1]; }
    }

    // ---------------- Binary tree ----------------
    static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { val = v; }
    }

    static TreeNode insertBst(TreeNode root, int v) {
        if (root == null) return new TreeNode(v);
        if (v < root.val) root.left = insertBst(root.left, v);
        else root.right = insertBst(root.right, v);
        return root;
    }

    static void inorder(TreeNode n, List<Integer> out) { if (n == null) return; inorder(n.left, out); out.add(n.val); inorder(n.right, out); }
    static void preorder(TreeNode n, List<Integer> out) { if (n == null) return; out.add(n.val); preorder(n.left, out); preorder(n.right, out); }
    static void postorder(TreeNode n, List<Integer> out) { if (n == null) return; postorder(n.left, out); postorder(n.right, out); out.add(n.val); }

    static List<List<Integer>> levelOrder(TreeNode root) {   // BFS
        List<List<Integer>> levels = new ArrayList<>();
        Queue<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int i = q.size(); i > 0; i--) {
                TreeNode n = q.poll();
                level.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            levels.add(level);
        }
        return levels;
    }

    static int height(TreeNode n) { return n == null ? 0 : 1 + Math.max(height(n.left), height(n.right)); }

    static boolean isValidBst(TreeNode n, long min, long max) {
        if (n == null) return true;
        if (n.val <= min || n.val >= max) return false;
        return isValidBst(n.left, min, n.val) && isValidBst(n.right, n.val, max);
    }

    static TreeNode lcaBst(TreeNode root, int p, int q) {
        while (root != null) {
            if (p < root.val && q < root.val) root = root.left;
            else if (p > root.val && q > root.val) root = root.right;
            else return root;
        }
        return null;
    }

    public static void main(String[] args) {
        title("Data Structure Problems");

        section("Linked list");
        qa("Reverse a linked list (iterative).", "1->2->3->4->5 => " + str(reverse(build(1, 2, 3, 4, 5))));
        qa("Find the middle node (slow/fast pointers).", "1..5 middle = " + middle(build(1, 2, 3, 4, 5)).val);
        ListNode cyc = build(1, 2, 3, 4);
        cyc.next.next.next.next = cyc.next;          // 4 -> 2 creates a cycle
        qa("Detect a cycle (Floyd).", "with cycle: " + hasCycle(cyc) + ", without: " + hasCycle(build(1, 2, 3)));
        qa("Merge two sorted lists.", str(mergeSorted(build(1, 3, 5), build(2, 4, 6))));
        qa("Remove Nth node from end (n=2).", str(removeNthFromEnd(build(1, 2, 3, 4, 5), 2)));

        section("Stack & queue");
        StackUsingQueue s = new StackUsingQueue();
        s.push(1); s.push(2); s.push(3);
        qa("Implement stack using a queue.", "pushed 1,2,3 -> pop " + s.pop() + ", pop " + s.pop());
        QueueUsingStacks q = new QueueUsingStacks();
        q.enqueue(1); q.enqueue(2); q.enqueue(3);
        qa("Implement queue using two stacks.", "enqueued 1,2,3 -> dequeue " + q.dequeue() + ", dequeue " + q.dequeue());
        MinStack ms = new MinStack();
        ms.push(5); ms.push(2); ms.push(8); ms.push(1);
        String before = "min=" + ms.min();
        ms.pop();
        qa("Min stack with O(1) getMin.", before + ", after pop min=" + ms.min());

        section("Binary tree / BST");
        TreeNode root = null;
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) root = insertBst(root, v);
        List<Integer> in = new ArrayList<>(), pre = new ArrayList<>(), post = new ArrayList<>();
        inorder(root, in);
        preorder(root, pre);
        postorder(root, post);
        qa("Tree traversals (DFS).", "inorder (sorted for BST) " + in + "\npreorder " + pre + "\npostorder " + post);
        qa("Level order traversal (BFS).", levelOrder(root).toString());
        qa("Height of a binary tree.", String.valueOf(height(root)));
        qa("Validate a BST.", String.valueOf(isValidBst(root, Long.MIN_VALUE, Long.MAX_VALUE)));
        qa("Lowest common ancestor in BST of 20 and 40.", String.valueOf(lcaBst(root, 20, 40).val));
    }
}
