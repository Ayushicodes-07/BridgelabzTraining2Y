import java.util.*;

/**
 * Submission: Stacks, Queues, Hash Maps & Hash Functions
 * Part A: Stacks & Queues (5 problems)
 * Part B: Hash Maps & Hash Functions (5 problems)
 */
public class DSASubmission {

    // =====================================================================
    // PART A: STACKS & QUEUES
    // =====================================================================

    // ---- A1. Implement a Queue using Two Stacks -------------------------
    // enqueue -> push on inStack (O(1))
    // dequeue -> if outStack empty, move everything from inStack (amortized O(1))
    static class QueueUsingStacks<T> {
        private final Deque<T> inStack = new ArrayDeque<>();
        private final Deque<T> outStack = new ArrayDeque<>();

        void enqueue(T x) {
            inStack.push(x);
        }

        T dequeue() {
            shift();
            if (outStack.isEmpty()) throw new NoSuchElementException("Queue is empty");
            return outStack.pop();
        }

        T peek() {
            shift();
            if (outStack.isEmpty()) throw new NoSuchElementException("Queue is empty");
            return outStack.peek();
        }

        boolean isEmpty() {
            return inStack.isEmpty() && outStack.isEmpty();
        }

        private void shift() {
            if (outStack.isEmpty()) {
                while (!inStack.isEmpty()) outStack.push(inStack.pop());
            }
        }
    }

    // ---- A2. Sort a Stack using Recursion --------------------------------
    // Pop everything, sort the rest recursively, insert popped element at right place.
    // Result: smallest at the bottom, largest on top.  Time O(n^2), space O(n) recursion.
    static void sortStack(Deque<Integer> stack) {
        if (stack.isEmpty()) return;
        int top = stack.pop();
        sortStack(stack);
        insertSorted(stack, top);
    }

    private static void insertSorted(Deque<Integer> stack, int x) {
        if (stack.isEmpty() || stack.peek() <= x) {
            stack.push(x);
            return;
        }
        int top = stack.pop();
        insertSorted(stack, x);
        stack.push(top);
    }

    // ---- A3. Stock Span Problem ------------------------------------------
    // Stack holds indices of prices in decreasing order. Time O(n), space O(n).
    static int[] stockSpan(int[] price) {
        int n = price.length;
        int[] span = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && price[st.peek()] <= price[i]) st.pop();
            span[i] = st.isEmpty() ? i + 1 : i - st.peek();
            st.push(i);
        }
        return span;
    }

    // ---- A4. Sliding Window Maximum --------------------------------------
    // Deque holds indices; values decreasing front -> back. Time O(n), space O(k).
    static int[] slidingWindowMax(int[] a, int k) {
        if (a.length == 0 || k <= 0) return new int[0];
        int n = a.length;
        int[] res = new int[n - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();      // out of window
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();   // smaller useless
            dq.offerLast(i);
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
        }
        return res;
    }

    // ---- A5. Circular Tour (Gas Station) ---------------------------------
    // Queue-style simulation: keep a running surplus, drop the start when it goes negative.
    // Returns starting pump index, or -1 if no tour possible. Time O(n), space O(1).
    static int circularTour(int[] petrol, int[] distance) {
        int n = petrol.length;
        int start = 0, surplus = 0, total = 0;
        for (int i = 0; i < n; i++) {
            int diff = petrol[i] - distance[i];
            surplus += diff;
            total += diff;
            if (surplus < 0) {       // can't reach i+1 from current start
                start = i + 1;
                surplus = 0;
            }
        }
        return total >= 0 ? start : -1;
    }

    // =====================================================================
    // PART B: HASH MAPS & HASH FUNCTIONS
    // =====================================================================

    // ---- B1. Find All Subarrays with Zero Sum ----------------------------
    // Map: prefixSum -> list of indices where it occurred. Time O(n + output).
    static List<int[]> zeroSumSubarrays(int[] a) {
        List<int[]> res = new ArrayList<>();
        Map<Integer, List<Integer>> map = new HashMap<>();
        map.computeIfAbsent(0, x -> new ArrayList<>()).add(-1);
        int sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i];
            if (map.containsKey(sum)) {
                for (int start : map.get(sum)) res.add(new int[]{start + 1, i});
            }
            map.computeIfAbsent(sum, x -> new ArrayList<>()).add(i);
        }
        return res;
    }

    // ---- B2. Check for a Pair with Given Sum -----------------------------
    // Time O(n), space O(n).
    static boolean hasPairWithSum(int[] a, int target) {
        Set<Integer> seen = new HashSet<>();
        for (int x : a) {
            if (seen.contains(target - x)) return true;
            seen.add(x);
        }
        return false;
    }

    // ---- B3. Longest Consecutive Sequence --------------------------------
    // Only start counting from numbers that have no (x-1). Time O(n).
    static int longestConsecutive(int[] a) {
        Set<Integer> set = new HashSet<>();
        for (int x : a) set.add(x);
        int best = 0;
        for (int x : set) {
            if (!set.contains(x - 1)) {
                int cur = x, len = 1;
                while (set.contains(cur + 1)) { cur++; len++; }
                best = Math.max(best, len);
            }
        }
        return best;
    }

    // ---- B4. Custom HashMap (separate chaining) --------------------------
    // Array of linked-list buckets, resizes when load factor > 0.75.
    static class MyHashMap<K, V> {
        private static class Node<K, V> {
            final K key;
            V value;
            Node<K, V> next;
            Node(K k, V v, Node<K, V> n) { key = k; value = v; next = n; }
        }

        private Node<K, V>[] buckets;
        private int size;
        private static final double LOAD_FACTOR = 0.75;

        @SuppressWarnings("unchecked")
        MyHashMap() {
            buckets = (Node<K, V>[]) new Node[16];
        }

        private int index(Object key, int cap) {
            int h = (key == null) ? 0 : key.hashCode();
            h ^= (h >>> 16);                       // spread higher bits
            return (h & 0x7fffffff) % cap;
        }

        void put(K key, V value) {
            int i = index(key, buckets.length);
            for (Node<K, V> n = buckets[i]; n != null; n = n.next) {
                if (Objects.equals(n.key, key)) { n.value = value; return; }   // update
            }
            buckets[i] = new Node<>(key, value, buckets[i]);                   // insert at head
            if (++size > buckets.length * LOAD_FACTOR) resize();
        }

        V get(K key) {
            int i = index(key, buckets.length);
            for (Node<K, V> n = buckets[i]; n != null; n = n.next) {
                if (Objects.equals(n.key, key)) return n.value;
            }
            return null;
        }

        boolean containsKey(K key) {
            int i = index(key, buckets.length);
            for (Node<K, V> n = buckets[i]; n != null; n = n.next) {
                if (Objects.equals(n.key, key)) return true;
            }
            return false;
        }

        V remove(K key) {
            int i = index(key, buckets.length);
            Node<K, V> prev = null;
            for (Node<K, V> n = buckets[i]; n != null; prev = n, n = n.next) {
                if (Objects.equals(n.key, key)) {
                    if (prev == null) buckets[i] = n.next; else prev.next = n.next;
                    size--;
                    return n.value;
                }
            }
            return null;
        }

        int size() { return size; }

        @SuppressWarnings("unchecked")
        private void resize() {
            Node<K, V>[] old = buckets;
            Node<K, V>[] fresh = (Node<K, V>[]) new Node[old.length * 2];
            for (Node<K, V> head : old) {
                for (Node<K, V> n = head; n != null; ) {
                    Node<K, V> next = n.next;
                    int i = index(n.key, fresh.length);
                    n.next = fresh[i];
                    fresh[i] = n;
                    n = next;
                }
            }
            buckets = fresh;
        }
    }

    // ---- B5. Two Sum (indices) -------------------------------------------
    // Map: value -> index. Time O(n), space O(n).
    static int[] twoSum(int[] a, int target) {
        Map<Integer, Integer> idx = new HashMap<>();
        for (int i = 0; i < a.length; i++) {
            Integer j = idx.get(target - a[i]);
            if (j != null) return new int[]{j, i};
            idx.put(a[i], i);
        }
        return new int[]{-1, -1};
    }

    // =====================================================================
    // MAIN: demo / test of every problem
    // =====================================================================
    public static void main(String[] args) {
        System.out.println("===== PART A: STACKS & QUEUES =====");

        // A1
        QueueUsingStacks<Integer> q = new QueueUsingStacks<>();
        q.enqueue(1); q.enqueue(2); q.enqueue(3);
        System.out.print("A1 Queue using stacks -> dequeue: " + q.dequeue());
        q.enqueue(4);
        System.out.println(", " + q.dequeue() + ", " + q.dequeue() + ", " + q.dequeue());

        // A2
        Deque<Integer> st = new ArrayDeque<>(List.of(3, 1, 4, 2));   // top = 3
        sortStack(st);
        System.out.println("A2 Sorted stack (top -> bottom): " + st);

        // A3
        System.out.println("A3 Stock span [100,80,60,70,60,75,85] -> "
                + Arrays.toString(stockSpan(new int[]{100, 80, 60, 70, 60, 75, 85})));

        // A4
        System.out.println("A4 Sliding window max [1,3,-1,-3,5,3,6,7], k=3 -> "
                + Arrays.toString(slidingWindowMax(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3)));

        // A5
        System.out.println("A5 Circular tour start index -> "
                + circularTour(new int[]{4, 6, 7, 4}, new int[]{6, 5, 3, 5}));

        System.out.println("\n===== PART B: HASH MAPS & HASH FUNCTIONS =====");

        // B1
        System.out.print("B1 Zero-sum subarrays in [4,2,-3,1,6] -> ");
        for (int[] r : zeroSumSubarrays(new int[]{4, 2, -3, 1, 6}))
            System.out.print("[" + r[0] + ".." + r[1] + "] ");
        System.out.println();

        // B2
        System.out.println("B2 Pair with sum 9 in [2,7,11,15] -> " + hasPairWithSum(new int[]{2, 7, 11, 15}, 9));
        System.out.println("B2 Pair with sum 100 in [2,7,11,15] -> " + hasPairWithSum(new int[]{2, 7, 11, 15}, 100));

        // B3
        System.out.println("B3 Longest consecutive in [100,4,200,1,3,2] -> "
                + longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}));

        // B4
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 0; i < 50; i++) map.put("key" + i, i);   // forces resize
        map.put("key7", 700);                                   // update
        map.remove("key10");
        System.out.println("B4 Custom HashMap -> size=" + map.size()
                + ", get(key7)=" + map.get("key7")
                + ", get(key10)=" + map.get("key10")
                + ", containsKey(key49)=" + map.containsKey("key49"));

        // B5
        System.out.println("B5 Two Sum [2,7,11,15], target 9 -> "
                + Arrays.toString(twoSum(new int[]{2, 7, 11, 15}, 9)));
    }
}
