package strivers.arrays.easy;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: 268. Missing Number
 * Difficulty: Easy
 * Topics: Array, Hash Table, Math, Binary Search, Bit Manipulation, Sorting
 *
 * Formal Problem Statement:
 * Given an array nums containing n distinct numbers in the range [0, n], return the only number in
 * the range that is missing from the array.
 *
 * Example 1:
 * Input: nums = [3,0,1]
 * Output: 2
 * Explanation:
 * n = 3 since there are 3 numbers, so all numbers are in the range [0,3]. 2 is the missing number
 * in the range since it does not appear in nums.
 *
 * Example 2:
 * Input: nums = [0,1]
 * Output: 2
 * Explanation:
 * n = 2 since there are 2 numbers, so all numbers are in the range [0,2]. 2 is the missing number
 * in the range since it does not appear in nums.
 *
 * Example 3:
 * Input: nums = [9,6,4,2,3,5,7,0,1]
 * Output: 8
 * Explanation:
 * n = 9 since there are 9 numbers, so all numbers are in the range [0,9]. 8 is the missing number
 * in the range since it does not appear in nums.
 *
 * Constraints:
 * - n == nums.length
 * - 1 <= n <= 10^4
 * - 0 <= nums[i] <= n
 * - All the numbers of nums are unique.
 *
 * Follow up: Could you implement a solution using only O(1) extra space complexity and O(n) runtime
 * complexity?
 *
 * Input/Output Formats:
 * - Input: int[] nums (1-D integer array of length n containing unique values in [0, n])
 * - Output: int (The missing integer in the range [0, n])
 *
 * =================================================================================================
 * CONCEPTUAL VISUALIZATION (Non-DP Problem: Bit Manipulation & Mathematical Cancellation)
 * =================================================================================================
 * Since this is a Mathematical / Bit Manipulation / Array problem (Not a Dynamic Programming
 * problem, so Section 2.2 Roadmap is followed), we visualize how the optimal O(n) time and O(1)
 * space cancellations work on Example 1: nums = [3, 0, 1], n = 3.
 *
 * 1. Bitwise XOR Pairing Visualization:
 *    Full Expected Range [0..3] :   0     1     2     3
 *    Array Elements (nums)      :   3     0     1
 *
 *    Using Commutative & Associative laws of XOR (a ^ a = 0, a ^ 0 = a):
 *    Result = 3 ^ (0 ^ 3) ^ (1 ^ 0) ^ (2 ^ 1)
 *           = (0 ^ 0) ^ (1 ^ 1) ^ (3 ^ 3) ^ 2
 *           =    0    ^    0    ^    0    ^ 2
 *           = 2 (Missing Number isolated!)
 *
 * 2. Gauss's Formula (Sum Difference) Visualization:
 *    Expected Sum of [0..3] = n * (n + 1) / 2 = 3 * 4 / 2 = 6
 *    Actual Sum of [3, 0, 1] = 3 + 0 + 1 = 4
 *    Missing Number = Expected Sum (6) - Actual Sum (4) = 2
 * =================================================================================================
 */
public class MissingNumber {

    // =============================================================================================
    // 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (Non-DP Problem)
    // =============================================================================================

    /**
     * =============================================================================================
     * PHASE 1A: OPTIMAL APPROACH (Gauss's Summation Formula - Standard Loop & Java 8 Stream)
     * =============================================================================================
     * Detailed Intuition:
     * To achieve the optimal O(n) time and O(1) extra space directly required by the follow-up,
     * we observe that we know the exact set of numbers that *should* be present: all integers from
     * 0 to n inclusive. Carl Friedrich Gauss's summation formula gives the sum of the first n
     * natural numbers in O(1) time as: n * (n + 1) / 2.
     * Since exactly one number is missing and all other numbers are unique, subtracting the sum
     * of elements present in `nums` from the expected total sum immediately yields the missing
     * number. Note: With n <= 10^4, the maximum sum is ~5 * 10^7, which easily fits within a
     * standard 32-bit signed integer (`Integer.MAX_VALUE` is ~2.14 * 10^9) without overflow.
     *
     * Steps to be performed:
     * 1. Let n be the length of the array `nums`.
     * 2. Compute `expectedSum = n * (n + 1) / 2`.
     * 3. Compute `actualSum` by summing all elements in `nums` (shown via both standard loop and
     *    Java 8 `Arrays.stream(nums).sum()`).
     * 4. Return `expectedSum - actualSum`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n) — We iterate through the array of size n once to compute the sum.
     *   Calculating the expected sum takes O(1) arithmetic operations.
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(1) — No recursion is used.
     *   - Auxiliary Heap Space: O(1) — Only primitive variables are used in the iterative loop
     *     (Note: Java 8 `Arrays.stream(nums).sum()` uses minimal internal stream pipeline overhead,
     *     also O(1) auxiliary space).
     * =============================================================================================
     */
    public static int missingNumberOptimalMath(int[] nums) {
        int n = nums.length;
        int expectedSum = n * (n + 1) / 2;
        int actualSum = 0;
        for (int num : nums) {
            actualSum += num;
        }
        return expectedSum - actualSum;
    }

    /**
     * Java 8 Stream API variant of Phase 1A (Optimal Math Summation).
     * Identical O(n) Time and O(1) Space complexity using declarative functional streams.
     */
    public static int missingNumberOptimalMathStream(int[] nums) {
        int n = nums.length;
        return (n * (n + 1) / 2) - Arrays.stream(nums).sum();
    }

    /**
     * =============================================================================================
     * PHASE 1B: OPTIMAL APPROACH (Bit Manipulation - XOR Cancellation)
     * =============================================================================================
     * Detailed Intuition:
     * While Gauss's formula in Phase 1A is optimal, in a strict systems interview setting, an
     * interviewer might ask: "What if n was 10^9 and `n * (n + 1)` overflowed a 64-bit integer?"
     * Transitioning from arithmetic addition to bitwise XOR (`^`) completely eliminates any risk of
     * integer overflow while preserving O(n) time and O(1) space.
     *
     * XOR possesses three foundational properties:
     * 1. Self-Inverse: `x ^ x = 0`
     * 2. Identity: `x ^ 0 = x`
     * 3. Commutative & Associative: Order of operations does not matter (`a ^ b ^ a = (a ^ a) ^ b = b`).
     *
     * In an array of length n, the array indices run from `0` to `n - 1`. If we initialize our
     * accumulator with `n` and XOR it with every index `i` and every element `nums[i]`, every
     * number present in the array will appear twice (once as an index/n, once as a value in `nums`)
     * and cancel out to 0, leaving only the missing number!
     *
     * Steps to be performed:
     * 1. Initialize `xor = nums.length` (to account for the upper bound `n`, since indices only
     *    go up to `n - 1`).
     * 2. Loop `i` from `0` to `n - 1`: set `xor = xor ^ i ^ nums[i]`.
     * 3. Return `xor`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n) — A single pass over the array of length n performing O(1) bitwise
     *   XOR operations per element.
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(1) — Iterative implementation with zero recursion.
     *   - Auxiliary Heap Space: O(1) — Only a single `int` variable (`xor`) is allocated.
     * =============================================================================================
     */
    public static int missingNumberOptimalXOR(int[] nums) {
        int xor = nums.length;
        for (int i = 0; i < nums.length; i++) {
            xor ^= i ^ nums[i];
        }
        return xor;
    }

    /**
     * Java 8 Stream API variant of Phase 1B (Optimal Bitwise XOR).
     * Uses `IntStream.range` and `reduce` to fold index and value XORs in a single stream pipeline.
     */
    public static int missingNumberOptimalXORStream(int[] nums) {
        return IntStream.range(0, nums.length)
                .reduce(nums.length, (acc, i) -> acc ^ i ^ nums[i]);
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Linear Search per Candidate - The "Think it" Stage)
     * =============================================================================================
     * Detailed Intuition:
     * Stepping back to the most fundamental first-principles approach ("Think it" stage): before
     * noticing mathematical or bitwise cancellation tricks, the most direct translation of the
     * problem statement is to check every candidate integer `cand` in the range `[0, n]` one by
     * one, scanning the `nums` array to verify if `cand` exists. The first candidate that fails to
     * appear in `nums` is our answer.
     *
     * Steps to be performed:
     * 1. Iterate `cand` from `0` to `n` inclusive.
     * 2. For each `cand`, scan through `nums` from index `0` to `n - 1`.
     * 3. Maintain a boolean flag `found`. If `nums[j] == cand`, mark `found = true` and break.
     * 4. If the inner scan finishes with `found == false`, return `cand`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n^2) — In the worst case, the outer loop runs `n + 1` times and the
     *   inner loop scans `n` elements, resulting in O(n^2) comparisons.
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(1) — No recursion.
     *   - Auxiliary Heap Space: O(1) — Only loop counters and a boolean flag are used.
     * =============================================================================================
     */
    public static int missingNumberBruteForce(int[] nums) {
        int n = nums.length;
        for (int cand = 0; cand <= n; cand++) {
            boolean found = false;
            for (int num : nums) {
                if (num == cand) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return cand;
            }
        }
        return -1; // Unreachable for valid inputs
    }

    /**
     * Java 8 Stream API variant of Phase 2 (Brute Force).
     * Filters the range [0, n] to find the first candidate where `noneMatch` holds in `nums`.
     */
    public static int missingNumberBruteForceStream(int[] nums) {
        return IntStream.rangeClosed(0, nums.length)
                .filter(cand -> Arrays.stream(nums).noneMatch(num -> num == cand))
                .findFirst()
                .orElse(-1);
    }

    /**
     * =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Hashing / HashSet Lookup)
     * =============================================================================================
     * Detailed Intuition:
     * Transitioning from the O(n^2) Brute Force in Phase 2: the bottleneck in Phase 2 is the O(n)
     * inner linear scan used to check whether `cand` exists in `nums`. By trading O(n) heap space
     * for time, we can load all elements of `nums` into a `HashSet<Integer>` (using Java 8 Streams)
     * in O(n) time. This drops the membership lookup for each candidate in `[0, n]` from O(n) down
     * to O(1) average time, achieving O(n) overall runtime.
     *
     * Steps to be performed:
     * 1. Box and collect all integers from `nums` into a `Set<Integer>` using Java 8 Streams.
     * 2. Stream the range `[0, n]` and find the first integer not contained in the `Set`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n) — Populating the `HashSet` takes O(n) average time, and querying `n + 1`
     *   elements in the set takes O(1) average time per lookup.
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(1) — No recursion.
     *   - Auxiliary Heap Space: O(n) — The `HashSet` stores `n` boxed `Integer` objects on the heap.
     * =============================================================================================
     */
    public static int missingNumberHashing(int[] nums) {
        Set<Integer> numSet = Arrays.stream(nums)
                .boxed()
                .collect(Collectors.toSet());

        return IntStream.rangeClosed(0, nums.length)
                .filter(cand -> !numSet.contains(cand))
                .findFirst()
                .orElse(-1);
    }

    /**
     * =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (Sorting + Binary Search)
     * =============================================================================================
     * Detailed Intuition:
     * What if the input array were already sorted, or we wanted to solve the problem via ordering?
     * If we sort a copy of `nums` in ascending order, every element before the missing number will
     * match its index (`sorted[i] == i`), and every element at or after the missing number will be
     * shifted left by 1 (`sorted[i] > i`, specifically `sorted[i] == i + 1`).
     * Because this predicate (`sorted[mid] > mid`) is monotonic (false, false, ..., true, true),
     * we can apply **Binary Search** to find the first index where `sorted[mid] > mid` in O(log n)
     * time after sorting! (Note: If the input array is given pre-sorted, this approach runs in
     * strictly O(log n) time, which is even faster than O(n)!).
     *
     * Steps to be performed:
     * 1. Create a sorted copy of `nums` using Java 8 `Arrays.stream(nums).sorted().toArray()` so we
     *    do not mutate the caller's original input array.
     * 2. Initialize binary search boundaries: `left = 0`, `right = nums.length`.
     * 3. While `left < right`:
     *    - Compute `mid = left + (right - left) / 2`.
     *    - If `sorted[mid] > mid`, the missing number is at or to the left of `mid`, so set
     *      `right = mid`.
     *    - Otherwise (`sorted[mid] == mid`), the missing number is strictly to the right, so set
     *      `left = mid + 1`.
     * 4. Return `left`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n log n) — Sorting the `n` elements takes O(n log n) via Dual-Pivot
     *   Quicksort, followed by O(log n) for the binary search. (O(log n) if already sorted).
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(log n) — Internal recursion stack of Dual-Pivot Quicksort.
     *   - Auxiliary Heap Space: O(n) — Because we clone/stream-sort into a new array to avoid
     *     mutating the input (or O(1) heap space if sorting `nums` in-place is permitted).
     * =============================================================================================
     */
    public static int missingNumberSortingBinarySearch(int[] nums) {
        int[] sorted = Arrays.stream(nums).sorted().toArray();
        int left = 0;
        int right = sorted.length;

        while (left < right) {
            int mid = left + (right - left) / 2;
            if (sorted[mid] > mid) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }
        return left;
    }

    /**
     * =============================================================================================
     * PHASE 3C: ALTERNATIVE APPROACH (In-Place Cyclic Sort)
     * =============================================================================================
     * Detailed Intuition:
     * Whenever a problem gives an array of length `n` containing numbers in the range `[0, n]`,
     * the **Cyclic Sort** pattern is a natural fit. We can place each number `x` (where `x < n`)
     * directly into its corresponding index `i = x` by swapping `nums[i]` with `nums[nums[i]]`.
     * Once every in-range number is seated at its matching index (`nums[i] == i`), a single scan
     * reveals the index `i` that holds `n` instead of `i`. If all indices `0..n-1` match, then `n`
     * itself is the missing number.
     *
     * Steps to be performed:
     * 1. Clone `nums` to avoid mutating the test suite's original array (in a real interview,
     *    operate on `nums` directly for O(1) space).
     * 2. Use a pointer `i = 0`. While `i < n`:
     *    - Let `correctIdx = arr[i]`.
     *    - If `arr[i] < n` and `arr[i] != arr[correctIdx]`, swap `arr[i]` and `arr[correctIdx]`.
     *    - Otherwise, advance `i++`.
     * 3. Scan `i` from `0` to `n - 1`: if `arr[i] != i`, return `i`.
     * 4. If all indices match, return `n`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(n) — Each swap places at least one element into its final correct index,
     *   resulting in at most `n` swaps across the entire `while` loop, plus an O(n) final scan.
     * - Space Complexity:
     *   - Auxiliary Stack Space: O(1) — Iterative implementation.
     *   - Auxiliary Heap Space: O(1) if modifying `nums` in-place (here we use `nums.clone()` so
     *     subsequent test methods receive the unmodified input array).
     * =============================================================================================
     */
    public static int missingNumberCyclicSort(int[] nums) {
        int[] arr = nums.clone(); // Use `nums` directly in interviews for strict O(1) heap space
        int n = arr.length;
        int i = 0;

        while (i < n) {
            int correctIdx = arr[i];
            if (arr[i] < n && arr[i] != arr[correctIdx]) {
                int temp = arr[i];
                arr[i] = arr[correctIdx];
                arr[correctIdx] = temp;
            } else {
                i++;
            }
        }

        return IntStream.range(0, n)
                .filter(idx -> arr[idx] != idx)
                .findFirst()
                .orElse(n);
    }

    // =============================================================================================
    // 4. TESTING SUITE
    // =============================================================================================
    public static void main(String[] args) {
        System.out.println("=====================================================================");
        System.out.println("          268. MISSING NUMBER - COMPREHENSIVE TEST SUITE             ");
        System.out.println("=====================================================================\n");

        // Define standard examples and critical edge cases (including zero-value edge cases)
        TestCase[] testCases = new TestCase[]{
                new TestCase("Example 1: Standard Unsorted Array", new int[]{3, 0, 1}, 2),
                new TestCase("Example 2: Upper Bound Missing (n = 2)", new int[]{0, 1}, 2),
                new TestCase("Example 3: Larger Unsorted Array (n = 9)", new int[]{9, 6, 4, 2, 3, 5, 7, 0, 1}, 8),
                new TestCase("Edge Case 1: Zero Missing (Single Element [1])", new int[]{1}, 0),
                new TestCase("Edge Case 2: Zero Present, 1 Missing (Single Element [0])", new int[]{0}, 1),
                new TestCase("Edge Case 3: Zero Missing in Multi-Element Array", new int[]{4, 2, 1, 3}, 0),
                new TestCase("Edge Case 4: Already Sorted with Middle Missing", new int[]{0, 1, 2, 3, 5, 6}, 4),
                new TestCase("Edge Case 5: Reverse Sorted with n Missing", new int[]{4, 3, 2, 1, 0}, 5)
        };

        int passed = 0;
        for (int t = 0; t < testCases.length; t++) {
            TestCase tc = testCases[t];
            int r1 = missingNumberOptimalMath(tc.nums);
            int r2 = missingNumberOptimalMathStream(tc.nums);
            int r3 = missingNumberOptimalXOR(tc.nums);
            int r4 = missingNumberOptimalXORStream(tc.nums);
            int r5 = missingNumberBruteForce(tc.nums);
            int r6 = missingNumberBruteForceStream(tc.nums);
            int r7 = missingNumberHashing(tc.nums);
            int r8 = missingNumberSortingBinarySearch(tc.nums);
            int r9 = missingNumberCyclicSort(tc.nums);

            boolean allMatch = (r1 == tc.expected) && (r2 == tc.expected) && (r3 == tc.expected)
                    && (r4 == tc.expected) && (r5 == tc.expected) && (r6 == tc.expected)
                    && (r7 == tc.expected) && (r8 == tc.expected) && (r9 == tc.expected);

            if (allMatch) {
                passed++;
            }

            System.out.printf("Test %d: %s%n", t + 1, tc.name);
            System.out.printf("  Input    : %s%n", Arrays.toString(tc.nums));
            System.out.printf("  Expected : %d%n", tc.expected);
            System.out.printf("  Outputs  : Math=%d | MathStream=%d | XOR=%d | XORStream=%d | Brute=%d | Hash=%d | BinSearch=%d | Cyclic=%d%n",
                    r1, r2, r3, r4, r5, r7, r8, r9);
            System.out.printf("  Status   : %s%n%n", allMatch ? "PASS ✅" : "FAIL ❌");
        }

        System.out.println("=====================================================================");
        System.out.printf("Summary: %d / %d Test Cases Passed.%n", passed, testCases.length);
        System.out.println("=====================================================================");
    }

    /**
     * Helper container for test case definitions.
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
}