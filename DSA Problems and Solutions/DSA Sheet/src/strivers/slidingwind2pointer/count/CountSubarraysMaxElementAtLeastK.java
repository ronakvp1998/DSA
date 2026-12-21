package strivers.slidingwind2pointer.count;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * 2962. Count Subarrays Where Max Element Appears at Least K Times
 * ============================================================================
 *
 * Difficulty: Medium
 * Topics: Array, Sliding Window, Two Pointers
 *
 * ----------------------------------------------------------------------------
 * 1. HEADER & PROBLEM CONTEXT
 * ----------------------------------------------------------------------------
 *
 * Problem Statement:
 * You are given an integer array `nums` and a positive integer `k`.
 * Return the number of subarrays where the maximum element of `nums` appears
 * at least `k` times in that subarray.
 *
 * A subarray is a contiguous sequence of elements within an array.
 *
 * Constraints:
 * - 1 <= nums.length <= 10^5
 * - 1 <= nums[i] <= 10^6
 * - 1 <= k <= 10^5
 *
 * Input / Output Format:
 * - Input:  int[] nums, int k
 * - Output: long (Total number of valid subarrays; must be `long` because for
 *           n = 10^5 and k = 1, the maximum possible answer is n*(n+1)/2 ≈ 5*10^9,
 *           which exceeds Integer.MAX_VALUE).
 *
 * Examples:
 *
 * Example 1:
 *   Input:  nums = [1, 3, 2, 3, 3], k = 2
 *   Output: 6
 *   Explanation: The max element is 3. The subarrays containing 3 at least 2 times are:
 *                [1,3,2,3], [1,3,2,3,3], [3,2,3], [3,2,3,3], [2,3,3], and [3,3].
 *
 * Example 2:
 *   Input:  nums = [1, 4, 2, 1], k = 3
 *   Output: 0
 *   Explanation: The max element is 4. No subarray contains 4 at least 3 times.
 *
 * ----------------------------------------------------------------------------
 * CONCEPTUAL VISUALIZATION (Sliding Window Mechanics)
 * ----------------------------------------------------------------------------
 * For nums = [1, 3, 2, 3, 3], maxElement = 3, k = 2:
 *
 *   r=0 (val=1): [1]             maxCount=0, l=0 -> valid ending at r: 0
 *   r=1 (val=3): [1, 3]          maxCount=1, l=0 -> valid ending at r: 0
 *   r=2 (val=2): [1, 3, 2]       maxCount=1, l=0 -> valid ending at r: 0
 *   r=3 (val=3): [1, 3, 2, 3]    maxCount=2 -> shrink l until maxCount < 2 (l moves to 2)
 *                                Any start index in [0..l-1] = [0..1] forms a valid subarray:
 *                                [1,3,2,3], [3,2,3] -> adds l = 2 (total = 2)
 *   r=4 (val=3): [..., 2, 3, 3]  maxCount=2 -> shrink l until maxCount < 2 (l moves to 4)
 *                                Any start index in [0..l-1] = [0..3] forms a valid subarray:
 *                                [1,3,2,3,3], [3,2,3,3], [2,3,3], [3,3] -> adds l = 4 (total = 6)
 * ============================================================================
 */
public class CountSubarraysMaxElementAtLeastK {

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window / Two Pointers)
     * ========================================================================
     *
     * Detailed Intuition:
     * 1. First, find the global maximum element (`maxElement`) in the array using
     *    Java 8 Streams.
     * 2. Maintain a sliding window `[l, r]` and track `maxCount` (frequency of
     *    `maxElement` inside the current window).
     * 3. As `r` expands to the right, whenever `maxCount == k`, shrink the window
     *    from the left (`l++`) until `maxCount` drops to `k - 1`.
     * 4. At this point, `l` is positioned just past the leftmost `maxElement`
     *    needed to keep `k` occurrences. Therefore, EVERY subarray starting at
     *    indices `0, 1, ..., l - 1` and ending at `r` contains at least `k`
     *    occurrences of `maxElement`.
     * 5. Adding `l` to `totalSubarrays` at each step `r` counts all valid subarrays
     *    ending at `r` in O(1) amortized time.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = nums.length. Finding `maxElement` takes O(N),
     *                     and both pointers `l` and `r` traverse the array at most once.
     * - Space Complexity: O(1) auxiliary heap space and O(1) call stack space.
     */
    public static long countSubarraysOptimal(int[] nums, int k) {
        if (nums == null || nums.length == 0 || k <= 0) {
            return 0L;
        }
        int maxElement = Arrays.stream(nums).max().orElse(Integer.MIN_VALUE);
        long totalSubarrays = 0L;
        int maxCount = 0;
        int l = 0,r=0,n=nums.length;
        while (r < n) {
            if (nums[r] == maxElement) {
                maxCount++;
            }
            // Shrink window until it has fewer than k occurrences of maxElement
            while (maxCount == k) {
                if (nums[l] == maxElement) {
                    maxCount--;
                }
                l++;
            }
            // All starting indices from 0 to (l - 1) form valid subarrays ending at r
            totalSubarrays += l;
            r++;
        }
        return totalSubarrays;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops)
     * ========================================================================
     *
     * Detailed Intuition:
     * - The "Think it" baseline: enumerate every possible subarray `[i, j]`.
     * - For each starting index `i`, expand `j` from `i` to `n - 1`, counting
     *   occurrences of `maxElement`.
     * - Once `maxCount >= k`, every subsequent extension of `j` (from `j` to `n - 1`)
     *   is also valid, so we can either increment one-by-one or add `(n - j)` and
     *   break early. Even with early termination, worst-case (e.g., when valid
     *   subarrays don't exist) still checks all O(N^2) pairs.
     * - Transition to Phase 1: Instead of resetting `maxCount` for every `i`,
     *   Phase 1 reuses the count by sliding `l` forward monotonically.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2) in the worst case (e.g., k > total occurrences of maxElement).
     * - Space Complexity: O(1) auxiliary heap space and O(1) call stack space.
     */
    public static long countSubarraysBruteForce(int[] nums, int k) {
        if (nums == null || nums.length == 0 || k <= 0) {
            return 0L;
        }

        int maxElement = Arrays.stream(nums).max().orElse(Integer.MIN_VALUE);
        int n = nums.length;
        long totalSubarrays = 0L;

        for (int i = 0; i < n; i++) {
            int maxCount = 0;
            for (int j = i; j < n; j++) {
                if (nums[j] == maxElement) {
                    maxCount++;
                }
                if (maxCount >= k) {
                    // All subarrays [i..j], [i..j+1], ..., [i..n-1] are valid
                    totalSubarrays += (n - j);
                    break;
                }
            }
        }

        return totalSubarrays;
    }

    /**
     * ========================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Index Tracking)
     * ========================================================================
     *
     * Detailed Intuition:
     * - Transition from Phase 1: Instead of physically moving a left pointer `l`
     *   step-by-step across non-max elements, we can directly record the indices
     *   where `maxElement` appears in a list `maxIndices`.
     * - At any index `r`, if we have seen at least `k` occurrences of `maxElement`,
     *   the `k`-th most recent occurrence is at `kthLastIndex = maxIndices.get(size - k)`.
     * - Any subarray starting at `0, 1, ..., kthLastIndex` and ending at `r`
     *   contains at least `k` occurrences of `maxElement`.
     * - Thus, we directly add `kthLastIndex + 1` to the answer without an inner loop.
     * - Trade-off: Eliminates the inner `while` loop, at the cost of O(N) extra heap space.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), single pass after finding `maxElement`.
     * - Space Complexity: O(N) auxiliary heap space (for `maxIndices` in the worst case
     *                     when all elements are equal) and O(1) call stack space.
     */
    public static long countSubarraysIndexTracking(int[] nums, int k) {
        if (nums == null || nums.length == 0 || k <= 0) {
            return 0L;
        }

        int maxElement = Arrays.stream(nums).max().orElse(Integer.MIN_VALUE);
        List<Integer> maxIndices = new ArrayList<>();
        long totalSubarrays = 0L;

        for (int r = 0; r < nums.length; r++) {
            if (nums[r] == maxElement) {
                maxIndices.add(r);
            }

            int freq = maxIndices.size();
            if (freq >= k) {
                // Index of the k-th most recent maxElement
                int kthLastIndex = maxIndices.get(freq - k);
                totalSubarrays += (kthLastIndex + 1);
            }
        }

        return totalSubarrays;
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     */
    public static void main(String[] args) {
        runTest("Example 1 (Standard)", new int[]{1, 3, 2, 3, 3}, 2, 6L);
        runTest("Example 2 (No Valid Subarrays)", new int[]{1, 4, 2, 1}, 3, 0L);
        runTest("Edge Case: k = 1 (All Singletons + Extensions)", new int[]{1, 2, 1}, 1, 4L);
        runTest("Edge Case: All Elements Equal", new int[]{5, 5, 5, 5}, 2, 6L);
        runTest("Edge Case: Single Element, k = 1", new int[]{7}, 1, 1L);
        runTest("Edge Case: k > Array Length", new int[]{1, 2, 3}, 5, 0L);
        runTest("Edge Case: Empty Array", new int[]{}, 1, 0L);

        // Large input test to verify 64-bit long overflow safety (n = 100,000, k = 1)
        // Expected: n * (n + 1) / 2 = 5,000,050,000
        int n = 100_000;
        int[] largeAllMax = new int[n];
        Arrays.fill(largeAllMax, 1_000_000);
        long expectedLarge = (long) n * (n + 1) / 2;
        long optimalLarge = countSubarraysOptimal(largeAllMax, 1);
        long indexLarge = countSubarraysIndexTracking(largeAllMax, 1);

        System.out.println("Large Overflow Test (n=100,000, k=1):");
        System.out.printf("  Expected: %d | Optimal: %d | IndexTracking: %d | Status: %s%n",
                expectedLarge, optimalLarge, indexLarge,
                (optimalLarge == expectedLarge && indexLarge == expectedLarge) ? "PASS" : "FAIL");
    }

    private static void runTest(String testName, int[] nums, int k, long expected) {
        long resOptimal = countSubarraysOptimal(nums, k);
        long resBrute = countSubarraysBruteForce(nums, k);
        long resIndex = countSubarraysIndexTracking(nums, k);

        boolean passed = (resOptimal == expected) && (resBrute == expected) && (resIndex == expected);
        System.out.printf("[%s] %s | Expected: %d | Optimal: %d | Brute: %d | IndexTracking: %d%n",
                passed ? "PASS" : "FAIL", testName, expected, resOptimal, resBrute, resIndex);
    }
}

