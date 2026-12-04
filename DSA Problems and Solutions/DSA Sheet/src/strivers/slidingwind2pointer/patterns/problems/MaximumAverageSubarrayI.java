package strivers.slidingwind2pointer.patterns.problems;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * ====================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ====================================================================================================
 *
 * LeetCode 643. Maximum Average Subarray I (Easy)
 *
 * Formal Problem Statement:
 * You are given an integer array nums consisting of n elements, and an integer k.
 * Find a contiguous subarray whose length is equal to k that has the maximum average value
 * and return this value. Any answer with a calculation error less than 10^-5 will be accepted.
 *
 * Input Format:
 * - int[] nums : An array of n integers.
 * - int k      : The exact required length of the contiguous subarray.
 *
 * Output Format:
 * - double     : The maximum average value among all contiguous subarrays of length k.
 *
 * Constraints:
 * - n == nums.length
 * - 1 <= k <= n <= 10^5
 * - -10^4 <= nums[i] <= 10^4
 *   (Note: Max possible window sum is 10^5 * 10^4 = 10^9, and min is -10^9. Both fit safely
 *    within a 32-bit signed int [-2.14 * 10^9, 2.14 * 10^9], though long is used for overflow safety.)
 *
 * Examples:
 * ----------------------------------------------------------------------------------------------------
 * Example 1:
 *   Input:  nums = [1, 12, -5, -6, 50, 3], k = 4
 *   Output: 12.75000
 *   Explanation: Maximum average is (12 - 5 - 6 + 50) / 4 = 51 / 4 = 12.75
 *
 * Example 2:
 *   Input:  nums = [5], k = 1
 *   Output: 5.00000
 *   Explanation: Only one subarray [5] of length 1 exists, with average 5 / 1 = 5.0.
 *
 * Example 3 (All-Negative Edge Case):
 *   Input:  nums = [-1, -12, -5, -6], k = 2
 *   Output: -5.50000
 *   Explanation: Maximum average is (-5 + -6) / 2 = -11 / 2 = -5.5.
 *                (Critical reminder: never initialize maxSum to 0!)
 *
 * Conceptual Visualization (Fixed-Size Sliding Window for Example 1, k = 4):
 * ----------------------------------------------------------------------------------------------------
 *   Index:   0    1    2    3    4    5
 *   nums:  [ 1,  12,  -5,  -6,  50,   3 ]
 *
 *   Window 0 [0..3]: [ 1, 12, -5, -6 ]             -> sum =  2       -> maxSum =  2
 *   Window 1 [1..4]:     [ 12, -5, -6, 50 ]        -> sum =  2 - 1 + 50 = 51  -> maxSum = 51
 *   Window 2 [2..5]:          [ -5, -6, 50,  3 ]   -> sum = 51 - 12 + 3 = 42  -> maxSum = 51
 *
 *   Final Answer = maxSum / (double) k = 51 / 4.0 = 12.75
 *
 *   Key Mathematical Observation:
 *   Since k is strictly positive and constant, maximizing (sum / k) is mathematically
 *   equivalent to maximizing (sum) and performing a single floating-point division at the end.
 *
 * ====================================================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP PROBLEM)
 * ====================================================================================================
 * - Phase 1: Optimal Approach (Fixed-Size Sliding Window)
 * - Phase 2: Brute Force Approach (Nested Loops)
 * - Phase 3: Alternative Approaches (Prefix Sum Array + Java 8 Stream API Implementation)
 */
public class MaximumAverageSubarrayI {

    /**
     * ================================================================================================
     * PHASE 1: OPTIMAL APPROACH (Fixed-Size Sliding Window)
     * ================================================================================================
     *
     * Detailed Intuition:
     * Rather than recomputing the sum of every k-length window from scratch, notice that two
     * adjacent windows [i - k .. i - 1] and [i - k + 1 .. i] share (k - 1) identical elements.
     *
     * Steps:
     * 1. Compute the sum of the initial window nums[0 .. k - 1].
     * 2. Initialize maxSum to this initial windowSum (avoiding bugs on all-negative arrays).
     * 3. Slide the window one step right for each index i from k to n - 1:
     *      windowSum = windowSum + nums[i] (entering element) - nums[i - k] (leaving element)
     * 4. Update maxSum = Math.max(maxSum, windowSum).
     * 5. Return maxSum / (double) k (single floating-point division avoids precision drift).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n)
     *     Each element is visited at most twice (once when entering the window, once when leaving).
     * - Space Complexity: O(1)
     *     - Auxiliary Stack Space: O(1) (iterative, no recursion frames).
     *     - Heap Space:            O(1) (only primitive scalar variables; no extra objects allocated).
     */
    public double findMaxAverageOptimal(int[] nums, int k) {
        long windowSum = 0;
        for (int i = 0; i < k; i++) {
            windowSum += nums[i];
        }

        long maxSum = windowSum;
        for (int i = k; i < nums.length; i++) {
            windowSum += nums[i] - nums[i - k];
            if (windowSum > maxSum) {
                maxSum = windowSum;
            }
        }

        return (double) maxSum / k;
    }

    /**
     * ================================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops - The "Think It" Stage)
     * ================================================================================================
     *
     * Detailed Intuition:
     * This is the baseline approach that directly translates the problem statement before we
     * recognize the overlapping-window optimization used in Phase 1.
     *
     * Every valid contiguous subarray of length k starts at an index i in [0, n - k].
     * For each starting index i, we explicitly sum all k elements from i to i + k - 1 and track
     * the largest sum seen.
     *
     * Why it falls short (transition to Phase 1):
     * When n = 10^5 and k = 5 * 10^4, this executes ~2.5 * 10^9 additions (Time Limit Exceeded),
     * because it repeatedly re-sums the same (k - 1) middle elements on every shift.
     *
     * Complexity Analysis:
     * - Time Complexity:  O((n - k + 1) * k) = O(n * k)
     *     In the worst case (k = n / 2), this degrades to O(n^2).
     * - Space Complexity: O(1)
     *     - Auxiliary Stack Space: O(1) (iterative nested loops).
     *     - Heap Space:            O(1) (only primitive scalar variables).
     */
    public double findMaxAverageBruteForce(int[] nums, int k) {
        long maxSum = Long.MIN_VALUE;
        int n = nums.length;

        for (int i = 0; i <= n - k; i++) {
            long currentSum = 0;
            for (int j = i; j < i + k; j++) {
                currentSum += nums[j];
            }
            if (currentSum > maxSum) {
                maxSum = currentSum;
            }
        }

        return (double) maxSum / k;
    }

    /**
     * ================================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Prefix Sum Array + Java 8 Stream API)
     * ================================================================================================
     *
     * Detailed Intuition:
     * Transition from Phase 2 (Brute Force) via Precomputation:
     * Instead of a sliding window, we can eliminate the inner O(k) summation loop by precomputing
     * a prefix sum array where prefix[i] stores the sum of nums[0 .. i - 1] (with prefix[0] = 0).
     *
     * Once built, the sum of ANY subarray of length k ending at index (i - 1) is retrieved in O(1):
     *      subarraySum(i - k .. i - 1) = prefix[i] - prefix[i - k]
     *
     * We then leverage Java 8's IntStream.rangeClosed(k, n) to declaratively map every valid
     * window endpoint to its window sum and extract the maximum without autoboxing (using mapToLong).
     *
     * Trade-off vs. Phase 1:
     * Achieves the same O(n) time complexity, and is ideal if the problem is extended to answer
     * multiple range-sum queries for varying k. However, it costs O(n) extra heap space.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n)
     *     O(n) to build the prefix array + O(n - k + 1) single pass via IntStream.
     * - Space Complexity: O(n)
     *     - Auxiliary Stack Space: O(1) (iterative + sequential stream pipeline).
     *     - Heap Space:            O(n) (for the long[] prefix array of length n + 1).
     */
    public double findMaxAveragePrefixSumStream(int[] nums, int k) {
        int n = nums.length;
        long[] prefix = new long[n + 1];

        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + nums[i];
        }

        long maxSum = IntStream.rangeClosed(k, n)
                .mapToLong(i -> prefix[i] - prefix[i - k])
                .max()
                .orElse(0L);

        return (double) maxSum / k;
    }

    /**
     * ================================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (Two-Pointer Sliding Window with Java 8 Stream Initializer)
     * ================================================================================================
     *
     * Detailed Intuition:
     * An explicit Two-Pointer (left, right) formulation of the sliding window pattern.
     * While Phase 1 uses a single index i with implicit left boundary (i - k), maintaining explicit
     * `left` and `right` pointers makes this template directly transferable to variable-size
     * sliding window problems (e.g., LeetCode 209, 3, 76).
     *
     * Here, we use Java 8's Arrays.stream(nums, 0, k) to cleanly seed the initial window sum,
     * then advance both pointers in lockstep.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n)
     *     O(k) to seed the initial window via Arrays.stream + O(n - k) to slide the pointers.
     * - Space Complexity: O(1)
     *     - Auxiliary Stack Space: O(1).
     *     - Heap Space:            O(1) (constant overhead for the primitive IntStream pipeline).
     */
    public double findMaxAverageTwoPointersStream(int[] nums, int k) {
        long windowSum = Arrays.stream(nums, 0, k).asLongStream().sum();
        long maxSum = windowSum;

        int left = 0;
        for (int right = k; right < nums.length; right++) {
            windowSum += nums[right] - nums[left];
            left++;
            maxSum = Math.max(maxSum, windowSum);
        }

        return (double) maxSum / k;
    }

    /**
     * ================================================================================================
     * 4. TESTING SUITE
     * ================================================================================================
     * Thoroughly verifies all 4 implementations against standard, boundary, zero-value,
     * all-negative, and extreme-constraint test cases within the 10^-5 error tolerance.
     */
    public static void main(String[] args) {
        MaximumAverageSubarrayI solver = new MaximumAverageSubarrayI();

        int[][] testArrays = {
                {1, 12, -5, -6, 50, 3},          // Standard Example 1
                {5},                              // Single Element Example 2 (k == n == 1)
                {0, 0, 0, 0, 0},                  // All-Zero Edge Case
                {0, 4, 0, 3, 2},                  // Mixed Zero & Positive Values
                {-1, -12, -5, -6},                // All-Negative Edge Case (tests maxSum init)
                {-10000, -10000, -10000},         // Min Constraint Values (k == n)
                {10000, 10000, 10000, 10000},     // Max Constraint Values (k == n)
                {4, 2, 1, 3, 3}                   // Max Window at Very End of Array
        };

        int[] testKs = {4, 1, 3, 1, 2, 3, 4, 2};
        double[] expected = {12.75, 5.0, 0.0, 4.0, -5.5, -10000.0, 10000.0, 3.0};
        final double EPSILON = 1e-5;

        System.out.println("Running Test Suite for LeetCode 643: Maximum Average Subarray I");
        System.out.println("====================================================================");

        boolean allPassed = IntStream.range(0, testArrays.length).allMatch(i -> {
            int[] nums = testArrays[i];
            int k = testKs[i];
            double exp = expected[i];

            double resOptimal = solver.findMaxAverageOptimal(nums, k);
            double resBrute = solver.findMaxAverageBruteForce(nums, k);
            double resPrefix = solver.findMaxAveragePrefixSumStream(nums, k);
            double resTwoPtr = solver.findMaxAverageTwoPointersStream(nums, k);

            boolean pass = Math.abs(resOptimal - exp) < EPSILON
                    && Math.abs(resBrute - exp) < EPSILON
                    && Math.abs(resPrefix - exp) < EPSILON
                    && Math.abs(resTwoPtr - exp) < EPSILON;

            System.out.printf(
                    "Test %d [%s] | k=%d | Expected=%.5f | Opt=%.5f, Brute=%.5f, Prefix=%.5f, TwoPtr=%.5f | Input=%s%n",
                    i + 1, pass ? "PASS" : "FAIL", k, exp,
                    resOptimal, resBrute, resPrefix, resTwoPtr, Arrays.toString(nums)
            );
            return pass;
        });

        System.out.println("====================================================================");
        System.out.println("Overall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}