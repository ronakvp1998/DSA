package strivers.stackandqueues.learning;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 *  LEETCODE 622. DESIGN CIRCULAR QUEUE (Medium) — MASTERCLASS SINGLE-FILE DOCUMENTATION
 * =================================================================================================
 *
 * -------------------------------------------------------------------------------------------------
 * 1. HEADER & PROBLEM CONTEXT
 * -------------------------------------------------------------------------------------------------
 *
 * [Formal Problem Statement]
 * Design your implementation of the circular queue. The circular queue is a linear data structure
 * in which the operations are performed based on FIFO (First In First Out) principle, and the last
 * position is connected back to the first position to make a circle. It is also called "Ring Buffer".
 *
 * One of the benefits of the circular queue is that we can make use of the spaces in front of the
 * queue. In a normal queue, once the queue becomes full, we cannot insert the next element even if
 * there is a space in front of the queue. But using the circular queue, we can use the space to
 * store new values.
 *
 * Implement the MyCircularQueue class:
 *   - MyCircularQueue(k)      : Initializes the object with the size of the queue to be k.
 *   - int Front()             : Gets the front item from the queue. If the queue is empty, return -1.
 *   - int Rear()              : Gets the last item from the queue. If the queue is empty, return -1.
 *   - boolean enQueue(int val): Inserts an element into the circular queue. Return true if successful.
 *   - boolean deQueue()       : Deletes an element from the circular queue. Return true if successful.
 *   - boolean isEmpty()       : Checks whether the circular queue is empty or not.
 *   - boolean isFull()        : Checks whether the circular queue is full or not.
 *
 * You must solve the problem without using the built-in queue data structure in your programming
 * language.
 *
 * [Input / Output Format]
 *   - Input  : A sequence of constructor & method calls with their corresponding arguments.
 *   - Output : An array of return values (null for constructor, boolean for enQueue/deQueue/isEmpty/isFull,
 *              int for Front/Rear).
 *
 * [Constraints]
 *   - 1 <= k <= 1000
 *   - 0 <= value <= 1000   (CRITICAL EDGE CASE: 0 is a valid value; never use 0 as an empty sentinel!)
 *   - At most 3000 calls will be made to enQueue, deQueue, Front, Rear, isEmpty, and isFull.
 *
 * [Example 1 (Standard Wrap-Around — Official LeetCode Example)]
 *   Input:
 *     ["MyCircularQueue", "enQueue", "enQueue", "enQueue", "enQueue", "Rear", "isFull", "deQueue", "enQueue", "Rear"]
 *     [[3],               [1],       [2],       [3],       [4],       [],     [],       [],        [4],       []]
 *   Output:
 *     [null,              true,      true,      true,      false,     3,      true,     true,      true,      4]
 *   Explanation:
 *     MyCircularQueue q = new MyCircularQueue(3);
 *     q.enQueue(1); // true  | buffer: [1, _, _], head=0, count=1
 *     q.enQueue(2); // true  | buffer: [1, 2, _], head=0, count=2
 *     q.enQueue(3); // true  | buffer: [1, 2, 3], head=0, count=3 (FULL)
 *     q.enQueue(4); // false | queue is full
 *     q.Rear();     // 3     | tailIndex = (0 + 3 - 1) % 3 = 2 -> buffer[2] = 3
 *     q.isFull();   // true
 *     q.deQueue();  // true  | head advances to (0 + 1) % 3 = 1, count=2 -> slot 0 is now reusable!
 *     q.enQueue(4); // true  | insertIndex = (1 + 2) % 3 = 0 -> buffer[0] = 4, count=3 (WRAPPED AROUND!)
 *     q.Rear();     // 4     | tailIndex = (1 + 3 - 1) % 3 = 0 -> buffer[0] = 4
 *
 * [Example 2 (Zero-Value, Complete Drain & Refill Edge Case)]
 *   Input:
 *     ["MyCircularQueue", "isEmpty", "Front", "enQueue", "Front", "Rear", "deQueue", "isEmpty", "enQueue", "Front"]
 *     [[2],               [],        [],      [0],       [],      [],     [],        [],        [99],      []]
 *   Output:
 *     [null,              true,      -1,      true,      0,       0,      true,      true,      true,      99]
 *   Explanation:
 *     - Calling Front() on an empty queue returns -1.
 *     - Inserting value 0 succeeds and both Front() and Rear() return 0 (not -1).
 *     - After deQueue(), queue is empty again; subsequent enQueue(99) seamlessly inserts at index 1.
 *
 * [Conceptual Visualization — How the Ring Buffer Wraps Around (k = 3)]
 *
 *   Linear Array View:                  Ring Buffer View (Index 2 connects back to Index 0):
 *
 *   Step A: After enQueue(1, 2, 3)            [0]: 1  <-- head (oldest)
 *     idx :   0    1    2                    /      \
 *     val : [ 1 ][ 2 ][ 3 ]             [2]: 3 ---- [1]: 2
 *             ^         ^                 ^
 *           head       tail              tail (newest)
 *
 *   Step B: After deQueue() + enQueue(4)      [0]: 4  <-- tail (wrapped around!)
 *     idx :   0    1    2                    /      \
 *     val : [ 4 ][ 2 ][ 3 ]             [2]: 3 ---- [1]: 2 <-- head (oldest)
 *             ^    ^
 *           tail  head
 *
 *   Key Modular Invariants (Optimal Approach):
 *     - Next write position (enQueue) = (head + count) % capacity
 *     - Current rear element (Rear)   = (head + count - 1) % capacity
 *     - Next front position (deQueue) = (head + 1) % capacity
 *
 * -------------------------------------------------------------------------------------------------
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP DATA STRUCTURE DESIGN)
 * -------------------------------------------------------------------------------------------------
 *   - Phase 1 : Optimal Approach              -> Fixed-Size Array + (head, count) Modulo Ring Buffer
 *   - Phase 2 : Brute Force Approach          -> Fixed-Size Linear Array with O(k) Left-Shift on deQueue
 *   - Phase 3A: Alternative Approach (Array)  -> Two-Pointer Ring Buffer with 1 Sentinel Slot (No count)
 *   - Phase 3B: Alternative Approach (Nodes)  -> Singly Linked List with (head, tail, count)
 *
 * =================================================================================================
 */
public class DesignCircularQueue {

    /**
     * Common contract implemented by all phases so the testing suite can validate
     * every approach uniformly via Java 8 Streams and functional factories.
     */
    public interface CircularQueue {
        boolean enQueue(int value);
        boolean deQueue();
        int Front();
        int Rear();
        boolean isEmpty();
        boolean isFull();
    }

    // =============================================================================================
    // PHASE 1: OPTIMAL APPROACH — Fixed-Size Array with `head` & `count` (Modulo Ring Buffer)
    // =============================================================================================
    /**
     * [Detailed Intuition]
     * A naive linear array wastes vacated slots at the front unless you shift all remaining items
     * left on every deQueue() (which degrades deQueue to O(k)).
     *
     * Instead, we treat a contiguous fixed-size array `buffer[0..k-1]` as a closed ring using
     * modular arithmetic. Rather than tracking both `head` and `tail` (which creates the classic
     * "does head == tail mean empty or full?" ambiguity), we maintain just TWO state variables:
     *   1. `head`  : index of the current front element.
     *   2. `count` : exact number of active elements currently stored (0 <= count <= capacity).
     *
     * From `head` and `count`, the insertion slot and rear element are derived in O(1):
     *   - Insert slot : (head + count) % capacity
     *   - Rear slot   : (head + count - 1) % capacity
     *   - pop head    : head = (head + 1) % capacity;
     *
     *
     * Why this is the interviewer's gold standard:
     *   - Strictly O(1) worst-case time for every single operation.
     *   - Zero wasted sentinel slots (allocates exact capacity `k`).
     *   - Superior CPU cache locality (contiguous primitive `int[]` with zero per-op GC allocations).
     *   - Note for concurrency follow-ups: wrapping state mutations in a `ReentrantLock` immediately
     *     makes this class thread-safe.
     *
     * [Complexity Analysis]
     *   - Time Complexity  :
     *       * Constructor : O(k) to allocate and zero-initialize the backing array of size k.
     *       * enQueue()   : O(1)
     *       * deQueue()   : O(1)
     *       * Front()     : O(1)
     *       * Rear()      : O(1)
     *       * isEmpty()   : O(1)
     *       * isFull()    : O(1)
     *       * Total for M operations: O(k + M)
     *   - Space Complexity :
     *       * Heap Space           : O(k) for the single fixed `int[k]` array.
     *       * Auxiliary Stack Space: O(1) (no recursion; constant local primitives per call).
     */
    public static class MyCircularQueue implements CircularQueue {
        private final int[] buffer;
        private final int capacity;
        private int head;
        private int count;

        public MyCircularQueue(int k) {
            this.buffer = new int[k];
            this.capacity = k;
            this.head = 0;
            this.count = 0;
        }

        @Override
        public boolean enQueue(int value) {
            if (isFull()) {
                return false;
            }
            int insertIndex = (head + count) % capacity;
            buffer[insertIndex] = value;
            count++;
            return true;
        }

        @Override
        public boolean deQueue() {
            if (isEmpty()) {
                return false;
            }
            head = (head + 1) % capacity;
            count--;
            return true;
        }

        @Override
        public int Front() {
            if (isEmpty()) {
                return -1;
            }
            return buffer[head];
        }

        @Override
        public int Rear() {
            if (isEmpty()) {
                return -1;
            }
            int rearIndex = (head + count - 1) % capacity;
            return buffer[rearIndex];
        }

        @Override
        public boolean isEmpty() {
            return count == 0;
        }

        @Override
        public boolean isFull() {
            return count == capacity;
        }
    }

    // =============================================================================================
    // PHASE 2: BRUTE FORCE APPROACH — Linear Array with Left-Shift on `deQueue()` ("Think It")
    // =============================================================================================
    /**
     * [Detailed Intuition]
     * Transition from Phase 1 (Mental Origin of the Problem):
     * Before discovering circular wrap-around, the most natural first thought is to keep the front
     * element permanently pinned at `buffer[0]` and append new elements at `buffer[size]`.
     *
     * To reuse the space freed at index 0 after `deQueue()`, every remaining element `buffer[1..size-1]`
     * must be shifted one index to the left. While functionally 100% correct and trivial to reason
     * about, shifting up to `k - 1` elements on every removal introduces an O(k) bottleneck.
     *
     * Comparing Phase 2 -> Phase 1 highlights the exact insight behind Ring Buffers:
     *   "Instead of moving the DATA to the front pointer in O(k), move the FRONT POINTER around
     *    the array in O(1) using modulo arithmetic."
     *
     * [Complexity Analysis]
     *   - Time Complexity  :
     *       * Constructor : O(k)
     *       * enQueue()   : O(1)
     *       * deQueue()   : O(k) worst-case (shifts `size - 1` elements left)
     *       * Front()     : O(1)
     *       * Rear()      : O(1)
     *       * isEmpty()   : O(1)
     *       * isFull()    : O(1)
     *       * Total for M operations: O(k * M) worst-case
     *   - Space Complexity :
     *       * Heap Space           : O(k) for the fixed `int[k]` array.
     *       * Auxiliary Stack Space: O(1) (iterative loop with a single index variable).
     */
    public static class BruteForceCircularQueue implements CircularQueue {
        private final int[] buffer;
        private final int capacity;
        private int size;

        public BruteForceCircularQueue(int k) {
            this.buffer = new int[k];
            this.capacity = k;
            this.size = 0;
        }

        @Override
        public boolean enQueue(int value) {
            if (isFull()) {
                return false;
            }
            buffer[size++] = value;
            return true;
        }

        @Override
        public boolean deQueue() {
            if (isEmpty()) {
                return false;
            }
            // Shift all elements left by one position to reclaim the front slot
            for (int i = 1; i < size; i++) {
                buffer[i - 1] = buffer[i];
            }
            size--;
            return true;
        }

        @Override
        public int Front() {
            return isEmpty() ? -1 : buffer[0];
        }

        @Override
        public int Rear() {
            return isEmpty() ? -1 : buffer[size - 1];
        }

        @Override
        public boolean isEmpty() {
            return size == 0;
        }

        @Override
        public boolean isFull() {
            return size == capacity;
        }
    }

    // =============================================================================================
    // PHASE 3A: ALTERNATIVE APPROACH — Two-Pointer Ring Buffer with 1 Sentinel Slot (No `count`)
    // =============================================================================================
    /**
     * [Detailed Intuition]
     * Transition from Phase 1 & Phase 2:
     * In systems programming and lock-free Single-Producer Single-Consumer (SPSC) ring buffers,
     * maintaining a shared `count` variable mutated by BOTH `enQueue` and `deQueue` creates
     * contention between producer and consumer threads.
     *
     * How do we eliminate `count` while avoiding the `front == rear` empty-vs-full collision?
     * Allocate `k + 1` slots instead of `k`, deliberately leaving ONE dummy sentinel slot unused:
     *   - `front` points to the current front element.
     *   - `rear`  points to the NEXT empty slot to write into.
     *   - Empty condition : `front == rear`
     *   - Full condition  : `(rear + 1) % (k + 1) == front`
     *   - Rear element    : `buffer[(rear - 1 + arrayLen) % arrayLen]` (adding `arrayLen` prevents
     *                       Java's negative remainder when `rear == 0`).
     *
     * Notice that `enQueue()` only mutates `rear`, and `deQueue()` only mutates `front` — the exact
     * foundation of lock-free SPSC queues (e.g., Linux kernel kfifo / LMAX Disruptor concepts).
     *
     * [Complexity Analysis]
     *   - Time Complexity  :
     *       * Constructor : O(k)
     *       * All Queue Operations (enQueue, deQueue, Front, Rear, isEmpty, isFull): O(1)
     *       * Total for M operations: O(k + M)
     *   - Space Complexity :
     *       * Heap Space           : O(k + 1) = O(k) (trades 1 extra int slot to remove `count`).
     *       * Auxiliary Stack Space: O(1).
     */
    public static class SentinelSlotCircularQueue implements CircularQueue {
        private final int[] buffer;
        private final int arrayLen; // k + 1
        private int front;
        private int rear;

        public SentinelSlotCircularQueue(int k) {
            this.arrayLen = k + 1;
            this.buffer = new int[arrayLen];
            this.front = 0;
            this.rear = 0;
        }

        @Override
        public boolean enQueue(int value) {
            if (isFull()) {
                return false;
            }
            buffer[rear] = value;
            rear = (rear + 1) % arrayLen;
            return true;
        }

        @Override
        public boolean deQueue() {
            if (isEmpty()) {
                return false;
            }
            front = (front + 1) % arrayLen;
            return true;
        }

        @Override
        public int Front() {
            return isEmpty() ? -1 : buffer[front];
        }

        @Override
        public int Rear() {
            if (isEmpty()) {
                return -1;
            }
            int lastIndex = (rear - 1 + arrayLen) % arrayLen;
            return buffer[lastIndex];
        }

        @Override
        public boolean isEmpty() {
            return front == rear;
        }

        @Override
        public boolean isFull() {
            return (rear + 1) % arrayLen == front;
        }
    }

    // =============================================================================================
    // PHASE 3B: ALTERNATIVE APPROACH — Singly Linked List with `head` & `tail` Pointers
    // =============================================================================================
    /**
     * [Detailed Intuition]
     * Transition from Array-Based Approaches (Phases 1 & 3A):
     * An array-based circular queue eagerly pre-allocates O(k) memory upfront, even if `k = 1000`
     * and the queue typically holds only 2 items at any given moment.
     *
     * Using a Singly Linked List with `head`, `tail`, and `count` allocates nodes lazily on demand:
     *   - `enQueue()` appends a new `Node` at `tail` in O(1).
     *   - `deQueue()` advances `head = head.next` in O(1) (and clears `tail = null` when `count == 0`
     *     so the last dequeued node can be garbage-collected immediately).
     *
     * Trade-off Comparison vs. Phase 1:
     *   + Advantage : Memory usage is O(N) where N <= k (active elements only), avoiding upfront waste
     *                 when capacity `k` is huge and occupancy is sparse.
     *   - Drawback  : Higher per-element memory overhead (object header + `next` reference), poorer
     *                 CPU cache locality (pointer chasing), and GC pressure from node allocation.
     *
     * [Complexity Analysis]
     *   - Time Complexity  :
     *       * Constructor : O(1) (no upfront array allocation!)
     *       * All Queue Operations (enQueue, deQueue, Front, Rear, isEmpty, isFull): O(1)
     *       * Total for M operations: O(M)
     *   - Space Complexity :
     *       * Heap Space           : O(N) where N is the current number of elements (worst-case O(k)).
     *       * Auxiliary Stack Space: O(1).
     */
    public static class LinkedListCircularQueue implements CircularQueue {
        private static final class Node {
            final int val;
            Node next;

            Node(int val) {
                this.val = val;
            }
        }

        private final int capacity;
        private Node head;
        private Node tail;
        private int count;

        public LinkedListCircularQueue(int k) {
            this.capacity = k;
            this.head = null;
            this.tail = null;
            this.count = 0;
        }

        @Override
        public boolean enQueue(int value) {
            if (isFull()) {
                return false;
            }
            Node newNode = new Node(value);
            if (isEmpty()) {
                head = newNode;
                tail = newNode;
            } else {
                tail.next = newNode;
                tail = newNode;
            }
            count++;
            return true;
        }

        @Override
        public boolean deQueue() {
            if (isEmpty()) {
                return false;
            }
            head = head.next;
            count--;
            if (count == 0) {
                tail = null; // Prevent loitering reference for GC
            }
            return true;
        }

        @Override
        public int Front() {
            return isEmpty() ? -1 : head.val;
        }

        @Override
        public int Rear() {
            return isEmpty() ? -1 : tail.val;
        }

        @Override
        public boolean isEmpty() {
            return count == 0;
        }

        @Override
        public boolean isFull() {
            return count == capacity;
        }
    }

    // =============================================================================================
    // 4. TESTING SUITE (Standard Cases, Zero-Value Edge Cases, Boundary Cases & Oracle Stress Test)
    // =============================================================================================

    /**
     * Executes a LeetCode-style command script against a CircularQueue implementation using
     * Java 8 Streams and returns the exact list of outputs for assertion.
     */
    private static List<Object> executeCommandScript(
            IntFunction<CircularQueue> factory,
            List<String> commands,
            List<Integer> args) {
        final CircularQueue[] queueHolder = new CircularQueue[1];
        return IntStream.range(0, commands.size())
                .mapToObj(i -> {
                    String cmd = commands.get(i);
                    switch (cmd) {
                        case "MyCircularQueue":
                            queueHolder[0] = factory.apply(args.get(i));
                            return null;
                        case "enQueue":
                            return queueHolder[0].enQueue(args.get(i));
                        case "deQueue":
                            return queueHolder[0].deQueue();
                        case "Front":
                            return queueHolder[0].Front();
                        case "Rear":
                            return queueHolder[0].Rear();
                        case "isEmpty":
                            return queueHolder[0].isEmpty();
                        case "isFull":
                            return queueHolder[0].isFull();
                        default:
                            throw new IllegalArgumentException("Unknown command: " + cmd);
                    }
                })
                .collect(Collectors.toList());
    }

    private static void runScriptTest(
            String testName,
            Map<String, IntFunction<CircularQueue>> implementations,
            List<String> commands,
            List<Integer> args,
            List<Object> expected) {
        System.out.println("=== Test: " + testName + " ===");
        implementations.forEach((name, factory) -> {
            List<Object> actual = executeCommandScript(factory, commands, args);
            boolean passed = Objects.equals(expected, actual);
            System.out.printf("  [%-4s] %-42s%n", passed ? "PASS" : "FAIL", name);
            if (!passed) {
                throw new AssertionError(
                        "Mismatch in " + name + " for " + testName
                                + "\n  Expected: " + expected
                                + "\n  Actual  : " + actual);
            }
        });
    }

    /**
     * Randomized differential stress test comparing ALL implementations simultaneously
     * against a trusted reference oracle (Java's ArrayDeque capped at capacity k).
     */
    private static void runRandomizedOracleStressTest(
            Map<String, IntFunction<CircularQueue>> implementations,
            int capacity,
            int operations,
            long seed) {
        System.out.printf("=== Stress Test: Randomized Oracle (k=%d, ops=%d, seed=%d) ===%n",
                capacity, operations, seed);

        Deque<Integer> oracle = new ArrayDeque<>(capacity);
        Map<String, CircularQueue> instances = implementations.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().apply(capacity),
                        (a, b) -> a,
                        LinkedHashMap::new));

        Random rng = new Random(seed);

        IntStream.range(0, operations).forEach(step -> {
            int op = rng.nextInt(6);
            int val = rng.nextInt(1001); // Covers [0, 1000], including value == 0

            Object expected;
            switch (op) {
                case 0: // enQueue
                    if (oracle.size() < capacity) {
                        oracle.addLast(val);
                        expected = true;
                    } else {
                        expected = false;
                    }
                    break;
                case 1: // deQueue
                    if (!oracle.isEmpty()) {
                        oracle.removeFirst();
                        expected = true;
                    } else {
                        expected = false;
                    }
                    break;
                case 2: // Front
                    expected = oracle.isEmpty() ? -1 : oracle.peekFirst();
                    break;
                case 3: // Rear
                    expected = oracle.isEmpty() ? -1 : oracle.peekLast();
                    break;
                case 4: // isEmpty
                    expected = oracle.isEmpty();
                    break;
                default: // isFull
                    expected = oracle.size() == capacity;
                    break;
            }

            final Object expectedResult = expected;
            instances.forEach((name, q) -> {
                Object actual;
                switch (op) {
                    case 0:  actual = q.enQueue(val); break;
                    case 1:  actual = q.deQueue();    break;
                    case 2:  actual = q.Front();      break;
                    case 3:  actual = q.Rear();       break;
                    case 4:  actual = q.isEmpty();    break;
                    default: actual = q.isFull();     break;
                }
                if (!Objects.equals(expectedResult, actual)) {
                    throw new AssertionError(String.format(
                            "Oracle mismatch in %s at step %d (op=%d, val=%d): expected=%s, actual=%s",
                            name, step, op, val, expectedResult, actual));
                }
            });
        });

        instances.keySet().forEach(name ->
                System.out.printf("  [PASS] %-42s (verified %d ops)%n", name, operations));
    }

    public static void main(String[] args) {
        // Register all implementations in Progressive Roadmap order
        Map<String, IntFunction<CircularQueue>> implementations = new LinkedHashMap<>();
        implementations.put("Phase 1  - Optimal (Array + head/count)", MyCircularQueue::new);
        implementations.put("Phase 2  - Brute Force (Array + Shift)", BruteForceCircularQueue::new);
        implementations.put("Phase 3A - Alt (Sentinel Slot, No count)", SentinelSlotCircularQueue::new);
        implementations.put("Phase 3B - Alt (Singly Linked List)", LinkedListCircularQueue::new);

        // -----------------------------------------------------------------------------------------
        // Test 1: Official LeetCode Example 1 (Fill, Reject Overflow, Dequeue, Wrap-Around Enqueue)
        // -----------------------------------------------------------------------------------------
        runScriptTest(
                "Example 1 - LeetCode Standard Wrap-Around (k=3)",
                implementations,
                Arrays.asList("MyCircularQueue", "enQueue", "enQueue", "enQueue", "enQueue",
                        "Rear", "isFull", "deQueue", "enQueue", "Rear"),
                Arrays.asList(3, 1, 2, 3, 4, null, null, null, 4, null),
                Arrays.asList(null, true, true, true, false, 3, true, true, true, 4)
        );

        // -----------------------------------------------------------------------------------------
        // Test 2: Zero-Value Edge Case (value == 0 must NOT be confused with empty/-1)
        // -----------------------------------------------------------------------------------------
        runScriptTest(
                "Example 2 - Zero-Value & Drain/Refill Edge Case (k=2)",
                implementations,
                Arrays.asList("MyCircularQueue", "isEmpty", "Front", "Rear", "deQueue",
                        "enQueue", "isEmpty", "Front", "Rear",
                        "deQueue", "isEmpty", "Front", "enQueue", "Front", "Rear"),
                Arrays.asList(2, null, null, null, null,
                        0, null, null, null,
                        null, null, null, 99, null, null),
                Arrays.asList(null, true, -1, -1, false,
                        true, false, 0, 0,
                        true, true, -1, true, 99, 99)
        );

        // -----------------------------------------------------------------------------------------
        // Test 3: Minimum Capacity Edge Case (k = 1) — Single Slot Boundary & Repeated Toggles
        // -----------------------------------------------------------------------------------------
        runScriptTest(
                "Edge Case - Minimum Capacity (k=1)",
                implementations,
                Arrays.asList("MyCircularQueue", "isEmpty", "isFull", "enQueue", "isFull",
                        "enQueue", "Front", "Rear", "deQueue", "isEmpty",
                        "deQueue", "enQueue", "Front", "Rear"),
                Arrays.asList(1, null, null, 0, null,
                        5, null, null, null, null,
                        null, 1000, null, null),
                Arrays.asList(null, true, false, true, true,
                        false, 0, 0, true, true,
                        false, true, 1000, 1000)
        );

        // -----------------------------------------------------------------------------------------
        // Test 4: Multiple Full Wrap-Around Cycles (Pointer arithmetic stress for Rear() at index 0)
        // -----------------------------------------------------------------------------------------
        runScriptTest(
                "Edge Case - Multi-Cycle Wrap-Around (k=3)",
                implementations,
                Arrays.asList("MyCircularQueue",
                        "enQueue", "enQueue", "deQueue", "enQueue", "enQueue", // wraps index 0
                        "Front", "Rear", "isFull",
                        "deQueue", "deQueue", "deQueue", "isEmpty",            // full drain
                        "enQueue", "Front", "Rear"),                           // refill post-wrap
                Arrays.asList(3,
                        10, 20, null, 30, 40,
                        null, null, null,
                        null, null, null, null,
                        0, null, null),
                Arrays.asList(null,
                        true, true, true, true, true,
                        20, 40, true,
                        true, true, true, true,
                        true, 0, 0)
        );

        // -----------------------------------------------------------------------------------------
        // Test 5: Randomized Differential Oracle Stress Tests (Max Constraints: up to 3000 calls)
        // -----------------------------------------------------------------------------------------
        runRandomizedOracleStressTest(implementations, 1, 3000, 42L);
        runRandomizedOracleStressTest(implementations, 5, 3000, 1337L);
        runRandomizedOracleStressTest(implementations, 1000, 3000, 2026L);

        System.out.println("\nALL TEST SUITES PASSED ACROSS ALL 4 IMPLEMENTATIONS!");
    }
}
