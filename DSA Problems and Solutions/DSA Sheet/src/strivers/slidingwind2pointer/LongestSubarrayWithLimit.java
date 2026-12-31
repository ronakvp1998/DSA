package strivers.slidingwind2pointer;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 1438. Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit
 * ============================================================================
 *
 * [PROBLEM STATEMENT]
 * You are given an array of integers nums and an integer limit.
 *
 * Return the size of the longest non-empty subarray such that the absolute
 * difference between every pair of elements in this subarray is less than or
 * equal to limit.
 *
 * [INPUT / OUTPUT FORMAT]
 * - Input:  int[] nums (array of integers), int limit (non-negative threshold)
 * - Output: int (length of the longest valid continuous subarray)
 *
 * [CONSTRAINTS]
 * - 1 <= nums.length <= 10^5
 * - 1 <= nums[i] <= 10^9
 * - 0 <= limit <= 10^9
 *
 * [EXAMPLES]
 * Example 1:
 *   Input:  nums = [8, 2, 4, 7], limit = 4
 *   Output: 2
 *   Explanation:
 *     [8]         -> |8 - 8| = 0 <= 4
 *     [8, 2]      -> |8 - 2| = 6 > 4
 *     [2, 4]      -> |4 - 2| = 2 <= 4  (Valid, length 2)
 *     [2, 4, 7]   -> |7 - 2| = 5 > 4   (Pair (2, 7) is non-adjacent but compared)
 *     [4, 7]      -> |7 - 4| = 3 <= 4  (Valid, length 2)
 *     Longest valid subarray length is 2.
 *
 * Example 2:
 *   Input:  nums = [10, 1, 2, 4, 7, 2], limit = 5
 *   Output: 4
 *   Explanation:
 *     The subarray [2, 4, 7, 2] is valid because max(7) - min(2) = 5 <= 5.
 *     Extending left to [1, 2, 4, 7, 2] gives |7 - 1| = 6 > 5.
 *
 * Example 3:
 *   Input:  nums = [4, 2, 2, 2, 4, 4, 2, 2], limit = 0
 *   Output: 3
 *   Explanation:
 *     With limit = 0, every element in the subarray must be identical.
 *     The longest run of identical values is [2, 2, 2] of size 3.
 *
 * [CORE MATHEMATICAL INSIGHT]
 * For any subarray S, the condition:
 *     |a - b| <= limit  for ALL pairs (a, b) in S
 * is mathematically equivalent to:
 *     max(S) - min(S) <= limit
 * Because the maximum possible absolute difference between any two elements in
 * a set is always the difference between its maximum and minimum elements.
 *
 * Furthermore, this property is MONOTONIC with respect to window expansion:
 * if a window [left, right] violates the condition (max - min > limit),
 * expanding `right` further can NEVER fix it. We must shrink from `left`.
 * This makes it a classic Sliding Window problem (Non-DP).
 */
public class LongestSubarrayWithLimit {

    /*
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window + Two Monotonic Deques)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * To maintain the sliding window [left, right] in O(1) amortized time per
     * element, we need instant O(1) access to both the current window's maximum
     * and minimum values as elements enter from the right and leave from the left.
     *
     * We use two Monotonic Deques:
     * 1. `maxDeque` (Monotonically Decreasing):
     *    - The front always holds the maximum value of the current window.
     *    - Before pushing `nums[right]` to the back, we pop all elements strictly
     *      smaller than `nums[right]` from the back (they can never be the max
     *      again while `nums[right]` is in the window).
     * 2. `minDeque` (Monotonically Increasing):
     *    - The front always holds the minimum value of the current window.
     *    - Before pushing `nums[right]` to the back, we pop all elements strictly
     *      greater than `nums[right]` from the back (they can never be the min
     *      again while `nums[right]` is in the window).
     *
     * Note on Duplicates: Using strict inequalities (`<` and `>`) ensures duplicate
     * extrema are preserved in the deques, so popping when `nums[left]` leaves the
     * window only removes one instance at a time.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N)
     *   Each element is pushed onto and popped from `maxDeque` and `minDeque`
     *   at most once. `left` and `right` pointers each traverse the array once.
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(1) (iterative, no recursion)
     *   - Auxiliary Heap Space:  O(N) (in the worst case, e.g., a sorted array,
     *     one of the deques can store up to N elements).
     */
    public int longestSubarrayOptimal(int[] nums, int limit) {
        Deque<Integer> maxDeque = new ArrayDeque<>();
        Deque<Integer> minDeque = new ArrayDeque<>();

        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < nums.length; right++) {
            int current = nums[right];

            // Maintain decreasing order in maxDeque
            while (!maxDeque.isEmpty() && maxDeque.peekLast() < current) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(current);

            // Maintain increasing order in minDeque
            while (!minDeque.isEmpty() && minDeque.peekLast() > current) {
                minDeque.pollLast();
            }
            minDeque.offerLast(current);

            // Shrink window from the left until the invariant is restored
            while (maxDeque.peekFirst() - minDeque.peekFirst() > limit) {
                if (maxDeque.peekFirst() == nums[left]) {
                    maxDeque.pollFirst();
                }
                if (minDeque.peekFirst() == nums[left]) {
                    minDeque.pollFirst();
                }
                left++;
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }

    /*
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops with Early Pruning)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * The "Think it" stage: Before optimizing with monotonic structures, we can
     * directly evaluate every possible subarray starting at index `i` and ending
     * at index `j`.
     *
     * Instead of recomputing min and max for every subarray in O(N^3), we track
     * `currentMin` and `currentMax` incrementally as `j` expands.
     * Early Pruning: Once `currentMax - currentMin > limit`, any further expansion
     * of `j` for the current `i` will only keep the difference the same or make it
     * larger, so we `break` out of the inner loop immediately.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N^2)
     *   In the worst case (e.g., all elements equal or limit >= 10^9), the inner
     *   loop runs to the end for every starting index `i`. Will TLE for N = 10^5.
     * - Space Complexity: O(1)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(1) (only primitive scalar variables used).
     */
    public int longestSubarrayBruteForce(int[] nums, int limit) {
        int n = nums.length;
        int maxLength = 0;

        for (int i = 0; i < n; i++) {
            int currentMin = nums[i];
            int currentMax = nums[i];

            for (int j = i; j < n; j++) {
                currentMin = Math.min(currentMin, nums[j]);
                currentMax = Math.max(currentMax, nums[j]);

                if (currentMax - currentMin <= limit) {
                    maxLength = Math.max(maxLength, j - i + 1);
                } else {
                    // Monotonicity: expanding `j` further cannot reduce the diff
                    break;
                }
            }
        }

        return maxLength;
    }

    /*
     * ========================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Sliding Window + TreeMap / Balanced BST)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * Transition from Brute Force: Instead of restarting from every `i`, we use
     * a Sliding Window. If we don't immediately think of Monotonic Deques, a
     * Balanced BST (`TreeMap<Value, Frequency>`) is a very clean, intuitive tool
     * to maintain a sorted multiset of the current window's elements.
     *
     * - `window.lastKey()` gives the current maximum in O(log K).
     * - `window.firstKey()` gives the current minimum in O(log K).
     * - When shrinking from `left`, we decrement the frequency and remove the key
     *   if its count drops to 0.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N log N)
     *   Each element is inserted and removed from the TreeMap at most once,
     *   costing O(log N) per operation. Passes comfortably for N = 10^5.
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(N) (TreeMap stores up to N distinct entries).
     */
    public int longestSubarrayTreeMap(int[] nums, int limit) {
        TreeMap<Integer, Integer> window = new TreeMap<>();
        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < nums.length; right++) {
            window.merge(nums[right], 1, Integer::sum);

            while (window.lastKey() - window.firstKey() > limit) {
                int leftVal = nums[left];
                window.compute(leftVal, (k, count) -> (count == 1) ? null : count - 1);
                left++;
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }

    /*
     * ========================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (Sliding Window + Two Heaps w/ Lazy Deletion)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * Transition from TreeMap: Another standard way to track dynamic min/max is
     * using two PriorityQueues (a Max-Heap and a Min-Heap). Since Java's
     * `PriorityQueue.remove(obj)` is O(N), we instead store `{value, index}` pairs
     * and perform **Lazy Deletion**:
     * - When `maxHeap.peek()[0] - minHeap.peek()[0] > limit`, we advance `left`
     *   directly past the earlier of the two conflicting extrema:
     *   `left = Math.min(maxHeap.peek()[1], minHeap.peek()[1]) + 1`.
     * - We then discard any heap top whose index is `< left`.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N log N)
     *   Each element is offered once and polled at most once from each heap.
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(N) (both heaps can hold up to N index-value pairs).
     */
    public int longestSubarrayTwoHeaps(int[] nums, int limit) {
        // Each entry is int[]{value, index}
        PriorityQueue<int[]> maxHeap = new PriorityQueue<>((a, b) -> Integer.compare(b[0], a[0]));
        PriorityQueue<int[]> minHeap = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));

        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < nums.length; right++) {
            maxHeap.offer(new int[]{nums[right], right});
            minHeap.offer(new int[]{nums[right], right});

            while (maxHeap.peek()[0] - minHeap.peek()[0] > limit) {
                // Move left pointer past the earlier of the two conflicting extrema
                left = Math.min(maxHeap.peek()[1], minHeap.peek()[1]) + 1;

                // Lazy-delete out-of-window elements from the tops of both heaps
                while (maxHeap.peek()[1] < left) {
                    maxHeap.poll();
                }
                while (minHeap.peek()[1] < left) {
                    minHeap.poll();
                }
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }

    /*
     * ========================================================================
     * TESTING SUITE
     * ========================================================================
     */
    private static class TestCase {
        final String name;
        final int[] nums;
        final int limit;
        final int expected;

        TestCase(String name, int[] nums, int limit, int expected) {
            this.name = name;
            this.nums = nums;
            this.limit = limit;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        LongestSubarrayWithLimit solver = new LongestSubarrayWithLimit();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (Standard)",              new int[]{8, 2, 4, 7},                   4, 2),
                new TestCase("Example 2 (Non-adjacent extrema)",  new int[]{10, 1, 2, 4, 7, 2},            5, 4),
                new TestCase("Example 3 (Zero limit edge case)",  new int[]{4, 2, 2, 2, 4, 4, 2, 2},       0, 3),
                new TestCase("Single element, limit = 0",         new int[]{5},                            0, 1),
                new TestCase("All identical elements, limit = 0", new int[]{7, 7, 7, 7, 7},                0, 5),
                new TestCase("Strictly increasing",               new int[]{1, 2, 3, 4, 5, 6},             2, 3),
                new TestCase("Strictly decreasing",               new int[]{10, 8, 6, 4, 2},               3, 2),
                new TestCase("Large values (10^9 boundary)",      new int[]{1, 1_000_000_000, 1_000_000_000}, 0, 2),
                new TestCase("Limit larger than full range",      new int[]{1, 50, 20, 100, 5},          100, 5)
        );

        System.out.println("Running Test Suite for LeetCode 1438...\n");

        boolean allPassed = IntStream.range(0, testCases.size()).allMatch(idx -> {
            TestCase tc = testCases.get(idx);
            int resOptimal    = solver.longestSubarrayOptimal(tc.nums, tc.limit);
            int resBruteForce = solver.longestSubarrayBruteForce(tc.nums, tc.limit);
            int resTreeMap    = solver.longestSubarrayTreeMap(tc.nums, tc.limit);
            int resTwoHeaps   = solver.longestSubarrayTwoHeaps(tc.nums, tc.limit);

            boolean passed = (resOptimal == tc.expected)
                    && (resBruteForce == tc.expected)
                    && (resTreeMap == tc.expected)
                    && (resTwoHeaps == tc.expected);

            System.out.printf("Test %d [%s]: %s%n", idx + 1, tc.name, passed ? "PASS" : "FAIL");
            if (!passed) {
                System.out.printf("   Expected: %d | Optimal: %d, BruteForce: %d, TreeMap: %d, TwoHeaps: %d%n",
                        tc.expected, resOptimal, resBruteForce, resTreeMap, resTwoHeaps);
            }
            return passed;
        });

        System.out.println("\nOverall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}
