package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 * Problem: 713. Subarray Product Less Than K (LeetCode - Medium)
 * Topics: Array, Sliding Window, Two Pointers, Binary Search
 *
 * Problem Statement:
 * You are given an array of integers nums and an integer k.
 * Return the number of contiguous subarrays where the product of all the elements in the subarray
 * is strictly less than k.
 *
 * Input Format:
 * - int[] nums: An array of positive integers.
 * - int k: An integer threshold.
 *
 * Output Format:
 * - int: The total count of contiguous subarrays whose product is strictly less than k.
 *
 * Constraints:
 * - 1 <= nums.length <= 3 * 10^4
 * - 1 <= nums[i] <= 1000
 * - 0 <= k <= 10^6
 *
 * Examples:
 *
 * Example 1:
 * Input: nums = [10, 5, 2, 6], k = 100
 * Output: 8
 * Explanation: The 8 subarrays that have product less than 100 are:
 * [10], [5], [2], [6], [10, 5], [5, 2], [2, 6], [5, 2, 6]
 * Note that [10, 5, 2] is not included as the product of 100 is not strictly less than k.
 *
 * Example 2:
 * Input: nums = [1, 2, 3], k = 0
 * Output: 0
 * Explanation: Since all elements are >= 1, no subarray can have a product strictly less than 0.
 *
 * Example 3 (Edge Case):
 * Input: nums = [1, 1, 1], k = 2
 * Output: 6
 * Explanation: All 6 contiguous subarrays have a product of 1, which is strictly less than 2.
 *
 * Note: This is a Non-DP problem (monotonicity of positive products enables Sliding Window).
 * =================================================================================================
 */
public class SubarrayProductLessThanK {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window / Two Pointers)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Because all elements in `nums` are strictly positive (nums[i] >= 1), the product of a
     * contiguous subarray is monotonically non-decreasing as we expand to the right, and
     * monotonically non-increasing as we shrink from the left.
     *
     * Steps:
     * 1. Handle the edge case: If k <= 1, no product of positive integers (>= 1) can be strictly
     *    less than k, so return 0 immediately.
     * 2. Maintain a sliding window `[left, right]` with a running `product`.
     * 3. Expand `right` from `0` to `n - 1`, multiplying `product` by `nums[right]`.
     * 4. While `product >= k`, shrink the window from the left by dividing `product` by `nums[left]`
     *    and incrementing `left`.
     * 5. Once `product < k`, every contiguous subarray ending at `right` and starting anywhere from
     *    `left` to `right` is guaranteed to have a product strictly less than `k`.
     *    There are exactly `(right - left + 1)` such subarrays. Add this to `count`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Both `left` and `right` pointers traverse the array at most once
     *   (each element is multiplied once and divided at most once).
     * - Space Complexity: O(1) — Constant space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(1) (only primitive scalar variables used).
     */
    public int numSubarrayProductLessThanK_Optimal(int[] nums, int k) {
        if (k <= 1) {
            return 0;
        }
        int count = 0;
        long product = 1; // Use long to prevent intermediate overflow (max product < k * 1000 <= 10^9, safe in int, but long is defensive)
        int left = 0, right = 0,n = nums.length;
        while (right < n) {
            product *= nums[right];
            while (product >= k) {
                product /= nums[left];
                left++;
            }
            // All subarrays ending at 'right' with start index in [left, right] are valid
            count += (right - left + 1);
            right++;
        }
        return count;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops with Early Termination)
     * =============================================================================================
     *
     * Detailed Intuition:
     * The "Think it" baseline before noticing the sliding window monotonicity. We fix every
     * possible starting index `i` and expand the ending index `j` to the right, maintaining a
     * running product. As soon as `product >= k`, we break out of the inner loop because
     * multiplying by further positive integers (>= 1) can never bring the product back below `k`.
     *
     * Transition to Optimal:
     * In Brute Force, when `i` increments to `i + 1`, we discard the accumulated product and
     * recompute from scratch. Sliding Window eliminates this redundant work by simply dividing out
     * `nums[left]` and keeping `right` moving forward.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N^2) — In the worst case (e.g., all 1s and k > 1), the inner loop runs
     *   for every pair `(i, j)` with `i <= j`, totaling N * (N + 1) / 2 iterations.
     * - Space Complexity: O(1) — Constant space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(1) (only primitive scalar variables used).
     */
    public int numSubarrayProductLessThanK_BruteForce(int[] nums, int k) {
        if (k <= 1) {
            return 0;
        }

        int count = 0;
        int n = nums.length;

        for (int i = 0; i < n; i++) {
            long product = 1;
            for (int j = i; j < n; j++) {
                product *= nums[j];
                if (product < k) {
                    count++;
                } else {
                    // Since nums[j] >= 1, further elements cannot reduce the product
                    break;
                }
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Logarithmic Prefix Sums + Binary Search)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Products can easily overflow 64-bit integers if we tried to build a standard prefix-product
     * array. However, using the mathematical identity:
     *     log(a * b * c) = log(a) + log(b) + log(c)
     * we can transform the product condition `product(i..j) < k` into a sum condition:
     *     prefix[j + 1] - prefix[i] < log(k)
     *
     * Since `nums[i] >= 1`, `log(nums[i]) >= 0`, meaning the `prefix` array is monotonically
     * non-decreasing. For each starting index `i`, we can use Binary Search to find the largest
     * index `lo` such that `prefix[lo] < prefix[i] + log(k) - EPSILON`.
     * (An epsilon of 1e-9 is subtracted to guard against IEEE 754 floating-point rounding errors,
     * such as `log(10) + log(5) + log(2)` evaluating to slightly less than `log(100)`).
     *
     * Complexity Analysis:
     * - Time Complexity: O(N log N) — O(N) to build the logarithmic prefix sum array, followed by
     *   N binary searches taking O(log N) each.
     * - Space Complexity: O(N) — Linear space.
     *   - Auxiliary Stack Space: O(1) (iterative binary search).
     *   - Heap Space: O(N) (for the `double[] prefix` array of length `N + 1`).
     */
    public int numSubarrayProductLessThanK_BinarySearch(int[] nums, int k) {
        if (k <= 1) {
            return 0;
        }

        int n = nums.length;
        double logK = Math.log(k);
        double epsilon = 1e-9;

        double[] prefix = new double[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + Math.log(nums[i]);
        }

        // Use Java 8 Stream API to sum the valid subarray counts for each starting index i
        return IntStream.range(0, n)
                .map(i -> {
                    double target = prefix[i] + logK - epsilon;
                    int lo = i + 1;
                    int hi = n + 1;

                    // Binary search for the first index where prefix[mid] >= target
                    while (lo < hi) {
                        int mid = lo + (hi - lo) / 2;
                        if (prefix[mid] < target) {
                            lo = mid + 1;
                        } else {
                            hi = mid;
                        }
                    }
                    // Valid ending indices are [i + 1, lo - 1]
                    return lo - i - 1;
                })
                .sum();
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
        final int expected;

        TestCase(String name, int[] nums, int k, int expected) {
            this.name = name;
            this.nums = nums;
            this.k = k;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        SubarrayProductLessThanK solver = new SubarrayProductLessThanK();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (Standard)", new int[]{10, 5, 2, 6}, 100, 8),
                new TestCase("Example 2 (k = 0 Edge Case)", new int[]{1, 2, 3}, 0, 0),
                new TestCase("k = 1 Edge Case (Strictly Less)", new int[]{1, 1, 1}, 1, 0),
                new TestCase("All Ones (All Subarrays Valid)", new int[]{1, 1, 1}, 2, 6),
                new TestCase("Single Element Valid", new int[]{5}, 10, 1),
                new TestCase("Single Element Equal to k", new int[]{10}, 10, 0),
                new TestCase("All Elements Greater Than k", new int[]{100, 200, 300}, 50, 0),
                new TestCase("Exact Product Boundary", new int[]{2, 5, 10}, 100, 5) // [2],[5],[10],[2,5],[5,10]
        );

        System.out.println("=== Running Subarray Product Less Than K Test Suite ===\n");

        boolean allPassed = testCases.stream().allMatch(tc -> {
            int resOptimal = solver.numSubarrayProductLessThanK_Optimal(tc.nums, tc.k);
            int resBrute = solver.numSubarrayProductLessThanK_BruteForce(tc.nums, tc.k);
            int resBinary = solver.numSubarrayProductLessThanK_BinarySearch(tc.nums, tc.k);

            boolean passed = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resBinary == tc.expected);

            System.out.printf("[%s] %s | nums=%s, k=%d%n",
                    passed ? "PASS" : "FAIL", tc.name, Arrays.toString(tc.nums), tc.k);
            System.out.printf("   Expected: %d | Optimal: %d | BruteForce: %d | BinarySearch: %d%n",
                    tc.expected, resOptimal, resBrute, resBinary);

            return passed;
        });

        System.out.println("\n=== Overall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED") + " ===");
    }
}
