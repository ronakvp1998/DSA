package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 * Problem: 2799. Count Complete Subarrays in an Array (LeetCode - Medium)
 * Topics: Array, Hash Table, Sliding Window
 *
 * Problem Statement:
 * You are given an array nums consisting of positive integers.
 *
 * We call a subarray of an array complete if the following condition is satisfied:
 * - The number of distinct elements in the subarray is equal to the number of distinct elements
 *   in the whole array.
 *
 * Return the number of complete subarrays.
 *
 * A subarray is a contiguous non-empty part of an array.
 *
 * Input Format:
 * - int[] nums: An array of positive integers.
 *
 * Output Format:
 * - int: The total count of complete contiguous subarrays.
 *   (Note: Since nums.length <= 1000, the maximum possible subarray count is 1000 * 1001 / 2 =
 *    500,500, which fits comfortably within a 32-bit signed `int`.)
 *
 * Constraints:
 * - 1 <= nums.length <= 1000
 * - 1 <= nums[i] <= 2000
 *
 * Examples:
 *
 * Example 1:
 * Input: nums = [1, 3, 1, 2, 2]
 * Output: 4
 * Explanation: The complete subarrays are the following:
 * [1, 3, 1, 2], [1, 3, 1, 2, 2], [3, 1, 2] and [3, 1, 2, 2].
 *
 * Example 2:
 * Input: nums = [5, 5, 5, 5]
 * Output: 10
 * Explanation: The array consists only of the integer 5, so any subarray is complete.
 * The number of subarrays that we can choose is 10.
 *
 * Note: This is a Non-DP problem. The number of distinct elements in a window is monotonically
 *       non-decreasing as the window expands and non-increasing as it shrinks, enabling an
 *       O(N) Sliding Window solution.
 * =================================================================================================
 */
public class CountCompleteSubarrays {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window + HashMap — Direct "At Least K" Counting)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Let `totalDistinct` be the number of unique elements in the entire array `nums`.
     * Maintain a sliding window `[left, right]` and a frequency map `freq` tracking element counts
     * inside the window (`freq.size()` equals the number of distinct elements in the window).
     *
     * Steps:
     * 1. Compute `totalDistinct` using Java 8 Streams: `(int) Arrays.stream(nums).distinct().count()`.
     * 2. Expand `right` from `0` to `n - 1`, incrementing `freq[nums[right]]`.
     * 3. Whenever `freq.size() == totalDistinct`, the window `[left, right]` is complete.
     *    Because adding more elements to the right can never reduce the number of distinct elements,
     *    EVERY subarray `[left, right]`, `[left, right + 1]`, ..., `[left, n - 1]` is also complete.
     *    There are exactly `(n - right)` such complete subarrays starting at `left`.
     * 4. Add `(n - right)` to `count`, shrink the window by decrementing `freq[nums[left]]`
     *    (removing the key if its count hits 0), and increment `left` until the window is no longer
     *    complete.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — O(N) to compute `totalDistinct`, plus a single sliding window pass
     *   where `left` and `right` each traverse the array at most once with O(1) average HashMap ops.
     * - Space Complexity: O(K) where K is the number of distinct elements (K <= min(N, 2000)).
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(K) (for the `HashMap<Integer, Integer>` storing window frequencies).
     */
    public int countCompleteSubarrays_Optimal(int[] nums) {
        int n = nums.length;
        int totalDistinct = (int) Arrays.stream(nums).distinct().count();

        Map<Integer, Integer> freq = new HashMap<>();
        int count = 0;
        int left = 0;

        for (int right = 0; right < n; right++) {
            freq.merge(nums[right], 1, Integer::sum);

            // While the window is complete, every extension [left .. right..n-1] is also complete
            while (freq.size() == totalDistinct) {
                count += (n - right);

                int leftVal = nums[left];
                int updatedFreq = freq.get(leftVal) - 1;
                if (updatedFreq == 0) {
                    freq.remove(leftVal);
                } else {
                    freq.put(leftVal, updatedFreq);
                }
                left++;
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops + HashSet with Early Termination)
     * =============================================================================================
     *
     * Detailed Intuition:
     * The "Think it" baseline: fix every possible starting index `i` and expand the ending index
     * `j` from `i` to `n - 1`, inserting `nums[j]` into a fresh `HashSet`. As soon as
     * `seen.size() == totalDistinct`, every subsequent ending index in `[j, n - 1]` also forms a
     * complete subarray starting at `i`. We immediately return `(n - j)` for that `i`.
     *
     * Transition to Optimal:
     * In Brute Force, incrementing `i` to `i + 1` discards the `HashSet` and re-scans from `i + 1`.
     * Sliding Window retains the frequency state across iterations, removing `nums[left]` in O(1)
     * while keeping `right` moving strictly forward.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N^2) — In the worst case (e.g., all elements distinct), the inner loop
     *   runs for all N * (N + 1) / 2 pairs of `(i, j)`.
     * - Space Complexity: O(K) where K is the number of distinct elements (K <= min(N, 2000)).
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(K) (for the per-iteration `HashSet<Integer>`).
     */
    public int countCompleteSubarrays_BruteForce(int[] nums) {
        int n = nums.length;
        int totalDistinct = (int) Arrays.stream(nums).distinct().count();

        // Use Java 8 Stream API to sum complete subarrays starting at each index i
        return IntStream.range(0, n)
                .map(i -> {
                    Set<Integer> seen = new HashSet<>();
                    for (int j = i; j < n; j++) {
                        seen.add(nums[j]);
                        if (seen.size() == totalDistinct) {
                            // All subarrays [i..j], [i..j+1], ..., [i..n-1] are complete
                            return n - j;
                        }
                    }
                    return 0;
                })
                .sum();
    }

    /**
     * =============================================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Complementary Counting + Fixed-Size Frequency Array)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Leveraging the problem constraint `1 <= nums[i] <= 2000`, we can replace `HashMap` hashing
     * overhead with a direct-indexed `int[2001]` frequency array.
     *
     * Additionally, instead of counting complete subarrays directly, we use complementary counting:
     *     Complete Subarrays (== totalDistinct) = Total Subarrays - Incomplete Subarrays (< totalDistinct)
     *
     * For each `right`, we shrink `left` while `distinctInWindow == totalDistinct`. Once shrunk,
     * every subarray ending at `right` with start index in `[left, right]` has strictly fewer than
     * `totalDistinct` elements, contributing `(right - left + 1)` to `incompleteCount`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Single sliding window pass with zero hashing overhead.
     * - Space Complexity: O(M) where M = 2001 (the value domain bound), effectively O(1) constant
     *   space under the given constraints.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(M) (fixed `int[2001]` array).
     */
    public int countCompleteSubarrays_ComplementaryArray(int[] nums) {
        int n = nums.length;
        int totalSubarrays = n * (n + 1) / 2;
        int totalDistinct = (int) Arrays.stream(nums).distinct().count();

        int[] freq = new int[2001];
        int distinctInWindow = 0;
        int incompleteCount = 0;
        int left = 0;

        for (int right = 0; right < n; right++) {
            if (freq[nums[right]]++ == 0) {
                distinctInWindow++;
            }

            // Shrink until the window has strictly fewer than totalDistinct elements
            while (distinctInWindow == totalDistinct) {
                if (--freq[nums[left]] == 0) {
                    distinctInWindow--;
                }
                left++;
            }

            // All subarrays ending at 'right' with start index in [left, right] are incomplete
            incompleteCount += (right - left + 1);
        }

        return totalSubarrays - incompleteCount;
    }

    /**
     * =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    private static class TestCase {
        final String name;
        final int[] nums;
        final int expected;

        TestCase(String name, int[] nums, int expected) {
            this.name = name;
            this.nums = nums;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        CountCompleteSubarrays solver = new CountCompleteSubarrays();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (Standard)", new int[]{1, 3, 1, 2, 2}, 4),
                new TestCase("Example 2 (All Identical)", new int[]{5, 5, 5, 5}, 10),
                new TestCase("Single Element Edge Case", new int[]{42}, 1),
                new TestCase("All Distinct Elements", new int[]{1, 2, 3, 4}, 1),
                new TestCase("Two Alternating Elements", new int[]{1, 2, 1, 2}, 6),
                new TestCase("Max Value Boundary (2000)", new int[]{2000, 1, 2000}, 3),
                new TestCase("Distinct Element Only at End", new int[]{1, 1, 1, 2}, 3)
        );

        System.out.println("=== Running Count Complete Subarrays Test Suite ===\n");

        boolean allPassed = testCases.stream().allMatch(tc -> {
            int resOptimal = solver.countCompleteSubarrays_Optimal(tc.nums);
            int resBrute = solver.countCompleteSubarrays_BruteForce(tc.nums);
            int resComp = solver.countCompleteSubarrays_ComplementaryArray(tc.nums);

            boolean passed = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resComp == tc.expected);

            System.out.printf("[%s] %s | nums=%s%n",
                    passed ? "PASS" : "FAIL", tc.name, Arrays.toString(tc.nums));
            System.out.printf("   Expected: %d | Optimal: %d | BruteForce: %d | ComplementaryArray: %d%n",
                    tc.expected, resOptimal, resBrute, resComp);

            return passed;
        });

        System.out.println("\n=== Overall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED") + " ===");
    }
}
