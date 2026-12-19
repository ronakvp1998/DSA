package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 * Problem: 2537. Count the Number of Good Subarrays (LeetCode - Medium)
 * Topics: Array, Hash Table, Sliding Window, Two Pointers
 *
 * Problem Statement:
 * Given an integer array nums and an integer k, return the number of good subarrays of nums.
 *
 * A subarray arr is good if there are at least k pairs of indices (i, j) such that i < j and
 * arr[i] == arr[j].
 *
 * A subarray is a contiguous non-empty sequence of elements within an array.
 *
 * Input Format:
 * - int[] nums: An array of positive integers.
 * - int k: The minimum required number of equal-value index pairs.
 *
 * Output Format:
 * - long: The total count of good contiguous subarrays.
 *   (Note: Must be `long` because for N = 10^5, the maximum possible subarray count is
 *    N * (N + 1) / 2 ≈ 5 * 10^9, which overflows a 32-bit signed `int`.)
 *
 * Constraints:
 * - 1 <= nums.length <= 10^5
 * - 1 <= nums[i], k <= 10^9
 *
 * Examples:
 *
 * Example 1:
 * Input: nums = [1, 1, 1, 1, 1], k = 10
 * Output: 1
 * Explanation: The only good subarray is the array nums itself (5 choose 2 = 10 pairs).
 *
 * Example 2:
 * Input: nums = [3, 1, 4, 3, 2, 2, 4], k = 2
 * Output: 4
 * Explanation: There are 4 different good subarrays:
 * - [3, 1, 4, 3, 2, 2] that has 2 pairs.
 * - [3, 1, 4, 3, 2, 2, 4] that has 3 pairs.
 * - [1, 4, 3, 2, 2, 4] that has 2 pairs.
 * - [4, 3, 2, 2, 4] that has 2 pairs.
 *
 * Note: This is a Non-DP problem. The number of equal pairs in a window is monotonically
 *       non-decreasing as the window expands and non-increasing as it shrinks, enabling an
 *       O(N) Sliding Window + HashMap solution.
 * =================================================================================================
 */
public class CountGoodSubarrays {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window + HashMap — Direct "At Least K" Counting)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Maintain a sliding window `[left, right]` with a frequency map `freq` and a running `pairs`
     * count.
     * - When adding `val = nums[right]` to the window: if `val` already appears `c` times in the
     *   window, this new occurrence forms `c` new equal pairs with the existing `c` occurrences.
     *   Thus, `pairs += c` and `freq[val] = c + 1`.
     * - When removing `val = nums[left]` from the window: decrement its frequency to `c - 1`.
     *   Removing this element destroys `c - 1` pairs. Thus, `pairs -= (c - 1)`.
     *
     * Key Counting Insight:
     * As soon as the window `[left, right]` has `pairs >= k`, ANY extension of this window to the
     * right—i.e., `[left, right]`, `[left, right + 1]`, ..., `[left, n - 1]`—is also guaranteed to
     * have at least `k` pairs. There are exactly `(n - right)` such good subarrays starting at
     * `left`. We add `(n - right)` to `goodCount` and shrink `left` until `pairs < k`.
     *
     * Overflow Check:
     * For N = 10^5 all-identical elements, max `pairs` = N * (N - 1) / 2 ≈ 5 * 10^9, so `pairs`
     * MUST be a 64-bit `long`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Both `left` and `right` pointers traverse the array at most once,
     *   with O(1) average-case HashMap operations per step.
     * - Space Complexity: O(N) — Linear space in the worst case (all elements distinct).
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(N) (for the `HashMap<Integer, Integer>` storing window frequencies).
     */
    public long countGood_Optimal(int[] nums, int k) {
        int n = nums.length;
        Map<Integer, Integer> freq = new HashMap<>();
        long goodCount = 0L;
        long pairs = 0L;
        int left = 0;

        for (int right = 0; right < n; right++) {
            int rightVal = nums[right];
            int currentFreq = freq.getOrDefault(rightVal, 0);

            // Adding rightVal creates 'currentFreq' new pairs with existing occurrences
            pairs += currentFreq;
            freq.put(rightVal, currentFreq + 1);

            // While the window is good, every subarray [left .. right..n-1] is also good
            while (pairs >= k) {
                goodCount += (n - right);

                int leftVal = nums[left];
                int updatedFreq = freq.get(leftVal) - 1;
                freq.put(leftVal, updatedFreq);
                // Removing leftVal destroys 'updatedFreq' pairs
                pairs -= updatedFreq;
                left++;
            }
        }

        return goodCount;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops + HashMap with Early Termination)
     * =============================================================================================
     *
     * Detailed Intuition:
     * The "Think it" baseline: fix every possible starting index `i` and expand the ending index
     * `j` from `i` to `n - 1`, maintaining a fresh frequency map and running `pairs` count.
     * As soon as `pairs >= k` at index `j`, every subsequent ending index in `[j, n - 1]` will
     * also form a good subarray starting at `i`. We add `(n - j)` and break out of the inner loop.
     *
     * Transition to Optimal:
     * In Brute Force, incrementing `i` to `i + 1` discards the entire frequency map and re-scans
     * from `i + 1`. Sliding Window retains the frequency map and `pairs` count, simply removing
     * `nums[left]` in O(1) while keeping `right` moving strictly forward.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N^2) — In the worst case (e.g., all elements distinct, so `pairs` never
     *   reaches `k`), the inner loop runs for all N * (N + 1) / 2 pairs of `(i, j)`.
     * - Space Complexity: O(N) — Linear space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(N) (for the per-iteration `HashMap` of up to N distinct elements).
     */
    public long countGood_BruteForce(int[] nums, int k) {
        int n = nums.length;

        // Use Java 8 Stream API to sum good subarrays starting at each index i
        return IntStream.range(0, n)
                .mapToLong(i -> {
                    Map<Integer, Integer> freq = new HashMap<>();
                    long pairs = 0L;
                    for (int j = i; j < n; j++) {
                        int val = nums[j];
                        int currentFreq = freq.getOrDefault(val, 0);
                        pairs += currentFreq;
                        freq.put(val, currentFreq + 1);

                        if (pairs >= k) {
                            // All subarrays [i..j], [i..j+1], ..., [i..n-1] are good
                            return n - j;
                        }
                    }
                    return 0L;
                })
                .sum();
    }

    /**
     * =============================================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Complementary Counting: Total - Subarrays with < K Pairs)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Instead of counting subarrays with `at least k` pairs directly, we use the complement:
     *     Good Subarrays (>= k pairs) = Total Subarrays - Bad Subarrays (< k pairs)
     *
     * Total non-empty subarrays in an array of length `n` is `n * (n + 1) / 2`.
     * To count Bad Subarrays (`pairs < k`), we apply the standard "strictly less than K" sliding
     * window template: expand `right`, shrink `left` while `pairs >= k`, and add `(right - left + 1)`
     * to `badCount`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Single sliding window pass with O(1) average HashMap operations.
     * - Space Complexity: O(N) — Linear space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(N) (for the `HashMap<Integer, Integer>`).
     */
    public long countGood_Complementary(int[] nums, int k) {
        int n = nums.length;
        long totalSubarrays = (long) n * (n + 1) / 2;

        Map<Integer, Integer> freq = new HashMap<>();
        long badCount = 0L;
        long pairs = 0L;
        int left = 0;

        for (int right = 0; right < n; right++) {
            int rightVal = nums[right];
            int currentFreq = freq.getOrDefault(rightVal, 0);
            pairs += currentFreq;
            freq.put(rightVal, currentFreq + 1);

            while (pairs >= k) {
                int leftVal = nums[left];
                int updatedFreq = freq.get(leftVal) - 1;
                freq.put(leftVal, updatedFreq);
                pairs -= updatedFreq;
                left++;
            }

            // All subarrays ending at 'right' with start index in [left, right] have < k pairs
            badCount += (right - left + 1);
        }

        return totalSubarrays - badCount;
    }

    /**
     * =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    private static class TestCase {
        final String name;
        final int[] nums;
        final int k;
        final long expected;

        TestCase(String name, int[] nums, int k, long expected) {
            this.name = name;
            this.nums = nums;
            this.k = k;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        CountGoodSubarrays solver = new CountGoodSubarrays();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (All Identical, Exact k)", new int[]{1, 1, 1, 1, 1}, 10, 1L),
                new TestCase("Example 2 (Mixed Duplicates)", new int[]{3, 1, 4, 3, 2, 2, 4}, 2, 4L),
                new TestCase("Single Element Edge Case", new int[]{5}, 1, 0L),
                new TestCase("All Distinct Elements", new int[]{1, 2, 3, 4, 5}, 1, 0L),
                new TestCase("Minimal Good Subarray", new int[]{1, 1}, 1, 1L),
                new TestCase("Impossible k (Exceeds Max Pairs)", new int[]{1, 1, 1}, 4, 0L),
                new TestCase("Two Disjoint Duplicate Pairs", new int[]{1, 1, 2, 2}, 2, 1L),
                new TestCase("k = 1 With Three Identical", new int[]{2, 2, 2}, 1, 3L) // [2,2], [2,2], [2,2,2]
        );

        System.out.println("=== Running Count the Number of Good Subarrays Test Suite ===\n");

        boolean allPassed = testCases.stream().allMatch(tc -> {
            long resOptimal = solver.countGood_Optimal(tc.nums, tc.k);
            long resBrute = solver.countGood_BruteForce(tc.nums, tc.k);
            long resComp = solver.countGood_Complementary(tc.nums, tc.k);

            boolean passed = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resComp == tc.expected);

            System.out.printf("[%s] %s | nums=%s, k=%d%n",
                    passed ? "PASS" : "FAIL", tc.name, Arrays.toString(tc.nums), tc.k);
            System.out.printf("   Expected: %d | Optimal: %d | BruteForce: %d | Complementary: %d%n",
                    tc.expected, resOptimal, resBrute, resComp);

            return passed;
        });

        System.out.println("\n=== Overall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED") + " ===");
    }
}
