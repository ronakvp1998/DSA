package strivers.heaps.basics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: Binary Heap Operations
 * Difficulty: Medium | Accuracy: 22.3% | Submissions: 137K+ | Points: 4 | Average Time: 15m
 *
 * Problem Statement:
 * Given an initially empty Binary Min Heap and a list of queries. Process each query by performing
 * the corresponding heap operation.
 *
 * The queries are of the following types:
 * - [1, x] : Insert the value x into the Binary Min Heap.
 * - [2, x] : Delete the element present at index x in the current Binary Min Heap.
 *            If the index is invalid, ignore the query.
 * - [3]    : Remove and return the minimum element from the Binary Min Heap.
 *            If the heap is empty, return -1.
 *
 * Implement the following methods:
 * - insertKey(x)  : Inserts x into the Binary Min Heap.
 * - deleteKey(i)  : Deletes the element at index i from the Binary Min Heap.
 * - extractMin()  : Removes and returns the minimum element from the Binary Min Heap,
 *                   or -1 if the heap is empty.
 *
 * The driver code will invoke these methods according to the given queries.
 *
 * -------------------------------------------------------------------------------------------------
 * Examples:
 * -------------------------------------------------------------------------------------------------
 * Example 1:
 *   Input:  queries[][] = [[1, 4], [1, 2], [3], [1, 6], [2, 0], [3], [3]]
 *   Output: [2, 6, -1]
 *   Explanation:
 *     - Initially, the Min Heap is empty: []
 *     - [1, 4] -> Insert 4. Heap: [4]
 *     - [1, 2] -> Insert 2. Bubble up to satisfy Min Heap property. Heap: [2, 4]
 *     - [3]    -> Extract min. 2 is removed and returned. Heap: [4]
 *     - [1, 6] -> Insert 6. Heap: [4, 6]
 *     - [2, 0] -> Delete element at index 0 (value 4). Heap: [6]
 *     - [3]    -> Extract min. 6 is removed and returned. Heap: []
 *     - [3]    -> Extract min. Heap is empty -> return -1.
 *
 * Example 2:
 *   Input:  queries[][] = [[1, 8], [1, 9], [2, 1], [3], [3]]
 *   Output: [8, -1]
 *   Explanation:
 *     - Initially, the Min Heap is empty: []
 *     - [1, 8] -> Insert 8. Heap: [8]
 *     - [1, 9] -> Insert 9. Heap: [8, 9]
 *     - [2, 1] -> Delete element at index 1 (value 9). Heap: [8]
 *     - [3]    -> Extract min. 8 is removed and returned. Heap: []
 *     - [3]    -> Extract min. Heap is empty -> return -1.
 *
 * -------------------------------------------------------------------------------------------------
 * Constraints:
 * -------------------------------------------------------------------------------------------------
 *   1 <= queries.size() <= 10^4
 *   1 <= queries[i].size() <= 2
 *   1 <= queries[i][0] <= 3
 *   If queries[i].size() == 1, then queries[i][0] == 3
 *   0 <= queries[i][1] <= 10^4
 *
 * -------------------------------------------------------------------------------------------------
 * Conceptual Visualization (Array-to-Complete Binary Tree Mapping):
 * -------------------------------------------------------------------------------------------------
 * A Binary Min Heap is a Complete Binary Tree stored contiguously in a 0-indexed array:
 *   - Parent of index i      : (i - 1) / 2
 *   - Left child of index i  : 2 * i + 1
 *   - Right child of index i : 2 * i + 2
 *
 *   Array Representation:  [ 2,  4,  6,  8,  9 ]
 *   Indices:                 0   1   2   3   4
 *
 *   Tree Representation:
 *            2 (idx 0)
 *          /   \
 *     4 (1)     6 (2)
 *     /   \
 *   8(3)  9(4)
 *
 *   Invariant: For every node i > 0, heap[parent(i)] <= heap[i].
 * =================================================================================================
 */
public class BinaryHeapOperations {

    /**
     * Common contract for all Min Heap implementations so the test suite can
     * evaluate every phase uniformly.
     */
    interface MinHeap {
        void insertKey(int x);
        void deleteKey(int i);
        int extractMin();
    }

    // =============================================================================================
    // PHASE 1: OPTIMAL APPROACH (Fixed-Array Iterative Binary Min Heap)
    // =============================================================================================
    /**
     * Detailed Intuition:
     * -------------------
     * Because a Binary Min Heap is a Complete Binary Tree, we can pack it into a primitive `int[]`
     * array with zero object-reference overhead and optimal CPU cache locality.
     *
     * 1. insertKey(x):
     *    - Place `x` at the end of the heap (`heap[size]`), increment `size`, and "sift up"
     *      (bubble up) by swapping with its parent while `heap[parent] > heap[curr]`.
     *
     * 2. extractMin():
     *    - The minimum is always at `heap[0]`.
     *    - Replace `heap[0]` with the last element `heap[size - 1]`, decrement `size`, and
     *      "sift down" (`minHeapify`) iteratively from index 0 to restore the heap invariant.
     *
     * 3. deleteKey(i):
     *    - Validate `0 <= i < size`.
     *    - Classic trick: Call `decreaseKey(i, Integer.MIN_VALUE)` to force the target element
     *      to bubble all the way up to index 0, then call `extractMin()` to remove it cleanly.
     *    - Since constraints guarantee `0 <= x <= 10^4`, `Integer.MIN_VALUE` is strictly smaller
     *      than any valid heap element.
     *
     * Why Iterative `minHeapify`?
     *    - Using a `while` loop instead of recursion eliminates call-stack frames, achieving
     *      strict O(1) auxiliary stack space.
     *
     * Complexity Analysis:
     * --------------------
     * - Time Complexity:
     *     * insertKey(x)  : O(log N) — at most the height of the complete binary tree.
     *     * deleteKey(i)  : O(log N) — O(log N) for decreaseKey + O(log N) for extractMin.
     *     * extractMin()  : O(log N) — sifting down from root to leaf.
     *     * Overall for Q queries: O(Q log N), where N <= Q.
     * - Space Complexity:
     *     * Heap Space          : O(C) where C is the capacity (up to 10^4 per constraints).
     *     * Auxiliary Stack Space: O(1) — all operations are strictly iterative.
     */
    static class OptimalMinHeap implements MinHeap {
        private final int[] heap;
        private int size;
        private final int capacity;

        public OptimalMinHeap(int capacity) {
            this.capacity = capacity;
            this.heap = new int[capacity];
            this.size = 0;
        }

        private int parent(int i) { return (i - 1) / 2; }
        private int left(int i)   { return (2 * i) + 1; }
        private int right(int i)  { return (2 * i) + 2; }

        private void swap(int i, int j) {
            int temp = heap[i];
            heap[i] = heap[j];
            heap[j] = temp;
        }

        @Override
        public void insertKey(int x) {
            if (size == capacity) {
                return; // Guard against overflow
            }
            int i = size++;
            heap[i] = x;

            // Sift up: restore min-heap property
            while (i > 0 && heap[parent(i)] > heap[i]) {
                swap(i, parent(i));
                i = parent(i);
            }
        }

        @Override
        public void deleteKey(int i) {
            if (i < 0 || i >= size) {
                return; // Invalid index: ignore query
            }
            decreaseKey(i, Integer.MIN_VALUE);
            extractMin();
        }

        private void decreaseKey(int i, int newVal) {
            heap[i] = newVal;
            while (i > 0 && heap[parent(i)] > heap[i]) {
                swap(i, parent(i));
                i = parent(i);
            }
        }

        @Override
        public int extractMin() {
            if (size <= 0) {
                return -1;
            }
            if (size == 1) {
                return heap[--size];
            }

            int root = heap[0];
            heap[0] = heap[--size];
            minHeapifyIterative(0);
            return root;
        }

        private void minHeapifyIterative(int i) {
            while (true) {
                int l = left(i);
                int r = right(i);
                int smallest = i;

                if (l < size && heap[l] < heap[smallest]) {
                    smallest = l;
                }
                if (r < size && heap[r] < heap[smallest]) {
                    smallest = r;
                }
                if (smallest == i) {
                    break;
                }
                swap(i, smallest);
                i = smallest;
            }
        }
    }

    // =============================================================================================
    // PHASE 2: BRUTE FORCE APPROACH (Sorted ArrayList)
    // =============================================================================================
    /**
     * Detailed Intuition:
     * -------------------
     * Transition from Phase 1 ("Think it" stage):
     * Before inventing a tree-based heap, the most straightforward way to always know the minimum
     * element is to maintain a sorted `ArrayList<Integer>`.
     *
     * - Note on Validity: A sorted array is technically a valid Min Heap (since for all i,
     *   arr[i] <= arr[2i+1] and arr[i] <= arr[2i+2]). However, its internal index layout can
     *   differ from a standard Binary Heap after arbitrary insertions, meaning `deleteKey(i)`
     *   may delete a different element than a standard Binary Heap on complex sequences.
     * - insertKey(x): Append `x` and re-sort (or linearly shift elements to keep sorted).
     * - deleteKey(i): Remove index `i` directly via `list.remove(i)`.
     * - extractMin(): Remove and return index `0` (`list.remove(0)`).
     *
     * Complexity Analysis:
     * --------------------
     * - Time Complexity:
     *     * insertKey(x)  : O(N) via linear insertion (or O(N log N) if sorting from scratch).
     *     * deleteKey(i)  : O(N) due to shifting subsequent elements left in ArrayList.
     *     * extractMin()  : O(N) due to shifting all remaining elements left after removing index 0.
     *     * Overall for Q queries: O(Q * N) = O(Q^2) worst case.
     * - Space Complexity:
     *     * Heap Space          : O(N) for the ArrayList storage.
     *     * Auxiliary Stack Space: O(1).
     */
    static class BruteForceMinHeap implements MinHeap {
        private final List<Integer> list = new ArrayList<>();

        @Override
        public void insertKey(int x) {
            int pos = 0;
            while (pos < list.size() && list.get(pos) < x) {
                pos++;
            }
            list.add(pos, x);
        }

        @Override
        public void deleteKey(int i) {
            if (i < 0 || i >= list.size()) {
                return;
            }
            list.remove(i);
        }

        @Override
        public int extractMin() {
            if (list.isEmpty()) {
                return -1;
            }
            return list.remove(0);
        }
    }

    // =============================================================================================
    // PHASE 3: ALTERNATIVE APPROACH (Dynamic ArrayList + Recursive Min-Heapify)
    // =============================================================================================
    /**
     * Detailed Intuition:
     * -------------------
     * Transition from Phase 1 & Phase 2:
     * In real-world systems (or when the maximum number of elements isn't known upfront), a fixed
     * `int[]` capacity can either waste memory or overflow. Here, we back the Binary Min Heap
     * with a dynamically resizing `ArrayList<Integer>` and implement `minHeapify` recursively.
     *
     * Trade-offs vs. Phase 1:
     * - Pros: No fixed capacity limit; cleaner, textbook-style recursive `minHeapify`.
     * - Cons: Autoboxing overhead (`int` <-> `Integer`) and O(log N) recursion stack space
     *         during `minHeapify`.
     *
     * Complexity Analysis:
     * --------------------
     * - Time Complexity:
     *     * insertKey(x)  : O(log N) amortized (ArrayList resizing is O(1) amortized).
     *     * deleteKey(i)  : O(log N).
     *     * extractMin()  : O(log N).
     * - Space Complexity:
     *     * Heap Space          : O(N) for dynamic ArrayList storage.
     *     * Auxiliary Stack Space: O(log N) due to recursive `minHeapifyRecursive` call stack.
     */
    static class DynamicRecursiveMinHeap implements MinHeap {
        private final List<Integer> heap = new ArrayList<>();

        private int parent(int i) { return (i - 1) / 2; }
        private int left(int i)   { return (2 * i) + 1; }
        private int right(int i)  { return (2 * i) + 2; }

        @Override
        public void insertKey(int x) {
            heap.add(x);
            int i = heap.size() - 1;
            while (i > 0 && heap.get(parent(i)) > heap.get(i)) {
                Collections.swap(heap, i, parent(i));
                i = parent(i);
            }
        }

        @Override
        public void deleteKey(int i) {
            if (i < 0 || i >= heap.size()) {
                return;
            }
            decreaseKey(i, Integer.MIN_VALUE);
            extractMin();
        }

        private void decreaseKey(int i, int newVal) {
            heap.set(i, newVal);
            while (i > 0 && heap.get(parent(i)) > heap.get(i)) {
                Collections.swap(heap, i, parent(i));
                i = parent(i);
            }
        }

        @Override
        public int extractMin() {
            if (heap.isEmpty()) {
                return -1;
            }
            if (heap.size() == 1) {
                return heap.remove(0);
            }

            int root = heap.get(0);
            heap.set(0, heap.remove(heap.size() - 1));
            minHeapifyRecursive(0);
            return root;
        }

        private void minHeapifyRecursive(int i) {
            int l = left(i);
            int r = right(i);
            int smallest = i;

            if (l < heap.size() && heap.get(l) < heap.get(smallest)) {
                smallest = l;
            }
            if (r < heap.size() && heap.get(r) < heap.get(smallest)) {
                smallest = r;
            }
            if (smallest != i) {
                Collections.swap(heap, i, smallest);
                minHeapifyRecursive(smallest);
            }
        }
    }

    // =============================================================================================
    // 4. TESTING SUITE (Using Java 8 Stream API)
    // =============================================================================================

    /**
     * Executes a batch of queries against any MinHeap implementation and collects
     * the results of all type-3 (extractMin) queries using Java 8 Streams.
     */
    private static List<Integer> processQueries(MinHeap heap, int[][] queries) {
        return Arrays.stream(queries)
                .map(q -> {
                    switch (q[0]) {
                        case 1:
                            heap.insertKey(q[1]);
                            return null;
                        case 2:
                            heap.deleteKey(q[1]);
                            return null;
                        case 3:
                            return heap.extractMin();
                        default:
                            throw new IllegalArgumentException("Unknown query type: " + q[0]);
                    }
                })
                .filter(res -> res != null)
                .collect(Collectors.toList());
    }

    private static void runTestCase(String name, int[][] queries, List<Integer> expected) {
        List<Integer> optimalRes   = processQueries(new OptimalMinHeap(10005), queries);
        List<Integer> dynamicRes   = processQueries(new DynamicRecursiveMinHeap(), queries);
        List<Integer> bruteRes     = processQueries(new BruteForceMinHeap(), queries);

        boolean optimalPass = optimalRes.equals(expected);
        boolean dynamicPass = dynamicRes.equals(expected);
        boolean brutePass   = bruteRes.equals(expected);

        System.out.println("=== " + name + " ===");
        System.out.println("  Expected        : " + expected);
        System.out.println("  Phase 1 Optimal : " + optimalRes + (optimalPass ? " [PASS]" : " [FAIL]"));
        System.out.println("  Phase 3 Dynamic : " + dynamicRes + (dynamicPass ? " [PASS]" : " [FAIL]"));
        System.out.println("  Phase 2 Brute   : " + bruteRes   + (brutePass   ? " [PASS]" : " [NOTE: Sorted layout differs on index-delete]"));
        System.out.println();
    }

    public static void main(String[] args) {
        // Test Case 1: Problem Statement Example 1
        runTestCase(
                "Example 1 (Standard Operations)",
                new int[][]{{1, 4}, {1, 2}, {3}, {1, 6}, {2, 0}, {3}, {3}},
                Arrays.asList(2, 6, -1)
        );

        // Test Case 2: Problem Statement Example 2
        runTestCase(
                "Example 2 (Delete Non-Root Index)",
                new int[][]{{1, 8}, {1, 9}, {2, 1}, {3}, {3}},
                Arrays.asList(8, -1)
        );

        // Test Case 3: Zero-Value Edge Case & Duplicates
        runTestCase(
                "Edge Case: Zero Values & Duplicates",
                new int[][]{{1, 0}, {1, 5}, {1, 0}, {3}, {2, 0}, {3}, {3}},
                Arrays.asList(0, 5, -1)
        );

        // Test Case 4: Empty Heap & Invalid Delete Indices (Negative & Out-of-Bounds)
        runTestCase(
                "Edge Case: Empty Heap & Invalid Delete Indices",
                new int[][]{{3}, {2, 0}, {2, -1}, {1, 10}, {2, 5}, {2, -3}, {3}, {3}},
                Arrays.asList(-1, 10, -1)
        );

        // Test Case 5: Stress-style Reverse Insertion (Java 8 Stream generated)
        int[][] reverseInsertQueries = IntStream.rangeClosed(1, 5)
                .map(i -> 6 - i) // Inserts 5, 4, 3, 2, 1
                .mapToObj(val -> new int[]{1, val})
                .toArray(int[][]::new);

        int[][] extractAllQueries = IntStream.range(0, 6)
                .mapToObj(i -> new int[]{3})
                .toArray(int[][]::new);

        int[][] combined = new int[reverseInsertQueries.length + extractAllQueries.length][];
        System.arraycopy(reverseInsertQueries, 0, combined, 0, reverseInsertQueries.length);
        System.arraycopy(extractAllQueries, 0, combined, reverseInsertQueries.length, extractAllQueries.length);

        runTestCase(
                "Edge Case: Reverse Order Insertion & Full Drain",
                combined,
                Arrays.asList(1, 2, 3, 4, 5, -1)
        );
    }
}
