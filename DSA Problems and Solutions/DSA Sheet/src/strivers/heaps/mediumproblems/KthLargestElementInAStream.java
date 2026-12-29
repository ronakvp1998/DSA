package strivers.heaps.mediumproblems;

import java.util.*;
import java.util.stream.Collectors;

/**
 * =================================================================================================
 * LEETCODE 703: Kth Largest Element in a Stream
 * =================================================================================================
 *
 * 1. FORMAL PROBLEM STATEMENT:
 * ----------------------------
 * You are part of a university admissions office and need to keep track of the kth highest test
 * score from applicants in real-time. This helps to determine cut-off marks for interviews and
 * admissions dynamically as new applicants submit their scores.
 *
 * You are tasked to implement a class which, for a given integer k, maintains a stream of test
 * scores and continuously returns the kth highest test score after a new score has been submitted.
 * More specifically, we are looking for the kth highest score in the sorted list of all scores.
 *
 * Implement the KthLargest class:
 *   - KthLargest(int k, int[] nums): Initializes the object with the integer k and the stream of
 *     test scores nums.
 *   - int add(int val): Adds a new test score val to the stream and returns the element
 *     representing the kth largest element in the pool of test scores so far.
 *
 * CONSTRAINTS:
 * ------------
 * - 0 <= nums.length <= 10^4
 * - 1 <= k <= nums.length + 1
 * - -10^4 <= nums[i] <= 10^4
 * - -10^4 <= val <= 10^4
 * - At most 10^4 calls will be made to add.
 *
 * INPUT / OUTPUT FORMAT:
 * ----------------------
 * - Input:  Constructor parameters (int k, int[] nums) followed by a sequence of add(int val) calls.
 * - Output: Each add(int val) call returns an int representing the current kth largest element.
 *
 * EXAMPLES:
 * ---------
 * Example 1:
 *   Input:
 *     ["KthLargest", "add", "add", "add", "add", "add"]
 *     [[3, [4, 5, 8, 2]], [3], [5], [10], [9], [4]]
 *   Output:
 *     [null, 4, 5, 5, 8, 8]
 *   Explanation:
 *     KthLargest kthLargest = new KthLargest(3, [4, 5, 8, 2]);
 *     kthLargest.add(3);  // stream: [2, 3, 4, 5, 8]         -> 3rd largest is 4
 *     kthLargest.add(5);  // stream: [2, 3, 4, 5, 5, 8]      -> 3rd largest is 5
 *     kthLargest.add(10); // stream: [2, 3, 4, 5, 5, 8, 10]  -> 3rd largest is 5
 *     kthLargest.add(9);  // stream: [2, 3, 4, 5, 5, 8, 9, 10] -> 3rd largest is 8
 *     kthLargest.add(4);  // stream: [2, 3, 4, 4, 5, 5, 8, 9, 10] -> 3rd largest is 8
 *
 * Example 2:
 *   Input:
 *     ["KthLargest", "add", "add", "add", "add"]
 *     [[4, [7, 7, 7, 7, 8, 3]], [2], [10], [9], [9]]
 *   Output:
 *     [null, 7, 7, 7, 8]
 *   Explanation:
 *     KthLargest kthLargest = new KthLargest(4, [7, 7, 7, 7, 8, 3]);
 *     kthLargest.add(2);  // stream: [2, 3, 7, 7, 7, 7, 8]         -> 4th largest is 7
 *     kthLargest.add(10); // stream: [2, 3, 7, 7, 7, 7, 8, 10]     -> 4th largest is 7
 *     kthLargest.add(9);  // stream: [2, 3, 7, 7, 7, 7, 8, 9, 10]  -> 4th largest is 7
 *     kthLargest.add(9);  // stream: [2, 3, 7, 7, 7, 7, 8, 9, 9, 10] -> 4th largest is 8
 *
 * =================================================================================================
 * NOTE: This is a Non-DP (Streaming / Heap / Order Statistics) problem.
 * Following the Non-DP Progressive Implementation Roadmap:
 *   - Phase 1: Optimal Approach (Min-Heap of Size k)
 *   - Phase 2: Brute Force Approach (Dynamic List + Full Sort on Every Add)
 *   - Phase 3: Alternative Approach (Sorted ArrayList + Binary Search Insertion)
 * =================================================================================================
 */
public class KthLargestElementInAStream {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — Min-Heap (PriorityQueue) of Fixed Capacity k
     * =============================================================================================
     *
     * DETAILED INTUITION:
     * -------------------
     * Notice that elements are ONLY added to the stream—never removed. This means once an element
     * is smaller than the current top `k` largest elements, it can NEVER become the kth largest
     * element in the future. We can safely discard it forever.
     *
     * By maintaining a Min-Heap of size at most `k`:
     *   1. The heap always stores the `k` largest elements seen so far.
     *   2. The root of the Min-Heap (`minHeap.peek()`) is the smallest among those `k` largest
     *      elements—which is, by definition, the exact kth largest element overall!
     *   3. When a new `val` arrives, we insert it into the heap. If the heap size exceeds `k`, we
     *      evict the smallest element (`minHeap.poll()`).
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * Let N = initial length of `nums`, M = number of `add()` calls.
     * - Time Complexity:
     *     - Constructor: O(N log k) — inserting N elements into a heap capped at size k.
     *     - add(val):    O(log k)   — at most one heap insertion and one heap eviction.
     *     - Overall:     O((N + M) log k).
     * - Space Complexity:
     *     - Heap Space:            O(k) — the PriorityQueue stores at most k + 1 elements.
     *     - Auxiliary Stack Space: O(1) — iterative operations only, no recursion.
     */
    static class KthLargestOptimal {
        private final int k;
        private final PriorityQueue<Integer> minHeap;

        public KthLargestOptimal(int k, int[] nums) {
            this.k = k;
            this.minHeap = new PriorityQueue<>(k + 1);
            Arrays.stream(nums).forEach(this::add);
        }

        public int add(int val) {
            minHeap.offer(val);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
            return minHeap.peek();
        }
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Unsorted List + Full Sort on Every add()
     * =============================================================================================
     *
     * DETAILED INTUITION:
     * -------------------
     * Stepping back to the "Think it" stage: the problem directly states we are looking for the
     * "kth highest score in the sorted list of all scores."
     * The most literal translation is to keep every score ever seen in an ArrayList, sort the
     * entire list whenever a new score is added, and index directly to `size - k`.
     *
     * Why is this suboptimal compared to Phase 1?
     *   - It retains all (N + M) elements instead of just the top `k`.
     *   - It re-sorts the entire collection on every single `add()` call, doing redundant work.
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * Let N = initial length of `nums`, M = number of `add()` calls, S = current stream size (N + M).
     * - Time Complexity:
     *     - Constructor: O(N) — copying `nums` into the list.
     *     - add(val):    O(S log S) — TimSort over the entire list on every call.
     *     - Overall:     O(M * (N + M) log(N + M)).
     * - Space Complexity:
     *     - Heap Space:            O(N + M) — stores every element ever added to the stream,
     *                              plus O(N + M) temporary space used by TimSort.
     *     - Auxiliary Stack Space: O(log(N + M)) — internal recursion stack of TimSort.
     */
    static class KthLargestBruteForce {
        private final int k;
        private final List<Integer> stream;

        public KthLargestBruteForce(int k, int[] nums) {
            this.k = k;
            this.stream = Arrays.stream(nums)
                    .boxed()
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        public int add(int val) {
            stream.add(val);
            Collections.sort(stream);
            return stream.get(stream.size() - k);
        }
    }

    /**
     * =============================================================================================
     * PHASE 3: ALTERNATIVE APPROACH — Sorted ArrayList + Binary Search Insertion
     * =============================================================================================
     *
     * DETAILED INTUITION:
     * -------------------
     * Transitioning from Phase 2 (Brute Force): instead of re-sorting the entire list from scratch
     * on every `add()`, we can maintain the list in sorted order as an invariant.
     *   1. In the constructor, sort the initial `nums` once.
     *   2. On each `add(val)`, use Binary Search (`Collections.binarySearch`) to find the exact
     *      insertion index in O(log S) time.
     *   3. Insert `val` at that index and return `stream.get(stream.size() - k)` in O(1).
     *
     * Trade-off vs. Phase 1 (Min-Heap):
     *   - Finding the position is fast (O(log S)), but inserting into an ArrayList requires shifting
     *     subsequent elements right in O(S) time.
     *   - However, if the interviewer adds a follow-up asking for *any* rank (e.g., median or
     *     arbitrary jth largest element), maintaining a sorted structure is more flexible than a
     *     fixed-size Min-Heap.
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * Let N = initial length of `nums`, M = number of `add()` calls, S = current stream size (N + M).
     * - Time Complexity:
     *     - Constructor: O(N log N) — initial sort.
     *     - add(val):    O(S)       — O(log S) binary search + O(S) ArrayList element shifting.
     *     - Overall:     O(N log N + M * (N + M)).
     * - Space Complexity:
     *     - Heap Space:            O(N + M) — stores all elements in the sorted ArrayList.
     *     - Auxiliary Stack Space: O(1)     — iterative binary search.
     */
    static class KthLargestBinarySearch {
        private final int k;
        private final List<Integer> sortedStream;

        public KthLargestBinarySearch(int k, int[] nums) {
            this.k = k;
            this.sortedStream = Arrays.stream(nums)
                    .sorted()
                    .boxed()
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        public int add(int val) {
            int idx = Collections.binarySearch(sortedStream, val);
            // If not found, binarySearch returns (-(insertion point) - 1)
            if (idx < 0) {
                idx = -(idx + 1);
            }
            sortedStream.add(idx, val);
            return sortedStream.get(sortedStream.size() - k);
        }
    }

    /**
     * =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     * Thoroughly verifies all 3 implementations against:
     *   - Standard LeetCode Examples 1 & 2
     *   - Empty initial array edge case (k = 1, nums = [])
     *   - Zero-value and negative-value edge cases
     *   - All-duplicate values edge case
     */
    public static void main(String[] args) {
        System.out.println("=== Running KthLargestElementInAStream Test Suite ===\n");

        runTestCase(
                "Example 1 (Standard)",
                3,
                new int[]{4, 5, 8, 2},
                new int[]{3, 5, 10, 9, 4},
                new int[]{4, 5, 5, 8, 8}
        );

        runTestCase(
                "Example 2 (Duplicates)",
                4,
                new int[]{7, 7, 7, 7, 8, 3},
                new int[]{2, 10, 9, 9},
                new int[]{7, 7, 7, 8}
        );

        runTestCase(
                "Edge Case 1 (Empty Initial Array, k = 1, Zero & Negatives)",
                1,
                new int[]{},
                new int[]{-3, -2, -4, 0, 4},
                new int[]{-3, -2, -2, 0, 4}
        );

        runTestCase(
                "Edge Case 2 (All Zeros & Negative Boundary)",
                2,
                new int[]{0},
                new int[]{-1, 0, 0, -10000, 10000},
                new int[]{-1, 0, 0, 0, 0}
        );

        runTestCase(
                "Edge Case 3 (k = nums.length + 1)",
                4,
                new int[]{5, -1, 0},
                new int[]{2, 1, -1, 3, 4},
                new int[]{-1, 0, 0, 1, 2}
        );

        System.out.println("\n=== All Test Cases Completed ===");
    }

    private static void runTestCase(String name, int k, int[] nums, int[] adds, int[] expected) {
        KthLargestOptimal optimal = new KthLargestOptimal(k, nums);
        KthLargestBruteForce bruteForce = new KthLargestBruteForce(k, nums);
        KthLargestBinarySearch binarySearch = new KthLargestBinarySearch(k, nums);

        int[] resOptimal = Arrays.stream(adds).map(optimal::add).toArray();
        int[] resBrute = Arrays.stream(adds).map(bruteForce::add).toArray();
        int[] resBinary = Arrays.stream(adds).map(binarySearch::add).toArray();

        boolean passOptimal = Arrays.equals(resOptimal, expected);
        boolean passBrute = Arrays.equals(resBrute, expected);
        boolean passBinary = Arrays.equals(resBinary, expected);

        System.out.printf("Test: %s%n", name);
        System.out.printf("  Expected:      %s%n", Arrays.toString(expected));
        System.out.printf("  Optimal:       %s [%s]%n", Arrays.toString(resOptimal), passOptimal ? "PASS" : "FAIL");
        System.out.printf("  Brute Force:   %s [%s]%n", Arrays.toString(resBrute), passBrute ? "PASS" : "FAIL");
        System.out.printf("  Binary Search: %s [%s]%n%n", Arrays.toString(resBinary), passBinary ? "PASS" : "FAIL");
    }
}

