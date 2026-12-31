package strivers.binarysearch.bson2darray;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * LEETCODE 378: KTH SMALLEST ELEMENT IN A SORTED MATRIX
 * =================================================================================================
 *
 * 1. HEADER & PROBLEM CONTEXT
 * -------------------------------------------------------------------------------------------------
 * Problem Statement:
 * Given an n x n matrix where each of the rows and columns is sorted in ascending order, return
 * the kth smallest element in the matrix.
 *
 * Note that it is the kth smallest element in the sorted order, not the kth distinct element.
 *
 * You must find a solution with a memory complexity better than O(n^2).
 *
 * Input Format:
 * - An n x n 2D integer array `matrix` where every row and every column is sorted in
 *   non-decreasing order.
 * - An integer `k` (1-indexed rank of the target smallest element).
 *
 * Output Format:
 * - An integer representing the kth smallest element in the matrix.
 *
 * Constraints:
 * - n == matrix.length == matrix[i].length
 * - 1 <= n <= 300
 * - -10^9 <= matrix[i][j] <= 10^9
 * - All the rows and columns of matrix are guaranteed to be sorted in non-decreasing order.
 * - 1 <= k <= n^2
 *
 * Follow-up Questions:
 * 1. Could you solve the problem with a constant memory (i.e., O(1) memory complexity)?
 *    -> YES! Phase 1 (Binary Search on Value Space + Staircase Count) achieves O(1) space.
 * 2. Could you solve the problem in O(n) time complexity?
 *    -> Theoretically YES via the Frederickson & Johnson (1982) selection algorithm on sorted
 *       matrices (using recursive submatrix sampling and weighted median-of-medians), though
 *       its constant factors and implementation complexity make it impractical for interviews.
 *
 * Examples:
 *
 * Example 1:
 *   Input:  matrix = [[1, 5, 9], [10, 11, 13], [12, 13, 15]], k = 8
 *   Output: 13
 *   Explanation: The elements in the matrix are [1, 5, 9, 10, 11, 12, 13, 13, 15], and the 8th
 *                smallest number is 13.
 *
 * Example 2:
 *   Input:  matrix = [[-5]], k = 1
 *   Output: -5
 *   Explanation: There is only one element in the 1x1 matrix, so the 1st smallest is -5.
 *
 * Conceptual Note (Non-DP Classification):
 * This is a Binary Search on Answer Space / Heap (K-Way Merge) problem rather than a Dynamic
 * Programming problem. Because both rows AND columns are sorted, the matrix exhibits a monotonic
 * property: for any candidate value `mid`, the count of elements <= `mid` can be computed in
 * O(N) time using a staircase traversal starting from the bottom-left (or top-right) corner.
 * =================================================================================================
 */
public class KthSmallestInSortedMatrix {

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Binary Search on Value Space + O(N) Staircase Counting)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Instead of binary searching on array indices, we binary search on the **value range**
     * [matrix[0][0], matrix[n - 1][n - 1]] — the guaranteed minimum and maximum values in the matrix.
     *
     * For any candidate value `mid`, define `countLessOrEqual(mid)` as the number of elements in
     * the matrix that are <= `mid`:
     *   - If `countLessOrEqual(mid) < k`: `mid` is strictly too small; the kth smallest must be
     *     in `[mid + 1, high]`.
     *   - If `countLessOrEqual(mid) >= k`: `mid` could be the answer (or larger than it); we
     *     narrow our search to `[low, mid]` to find the smallest value with at least `k` elements <= it.
     *
     * Why is the final converged `low` guaranteed to exist inside the matrix?
     *   Proof by contradiction: Suppose the converged value `x` is NOT in the matrix. Since `x` is
     *   absent, no element equals `x`, which means `countLessOrEqual(x - 1) == countLessOrEqual(x) >= k`.
     *   Because binary search finds the MINIMUM integer satisfying `count >= k`, it would have
     *   shrunk `high` to `x - 1` or lower, contradicting that it converged at `x`.
     *
     * How `countLessOrEqual(mid)` runs in O(N) time (Staircase Search):
     *   Start at the bottom-left corner `(row = n - 1, col = 0)`:
     *   - If `matrix[row][col] <= mid`, then EVERY element above it in column `col` (rows `0..row`)
     *     is also <= `mid` (columns are sorted). Add `(row + 1)` to `count` and step right (`col++`).
     *   - Otherwise (`matrix[row][col] > mid`), step up (`row--`) to smaller values.
     *   Each step eliminates either an entire row or an entire column, taking at most 2N steps.
     *
     * Overflow & Negative Midpoint Safeguard:
     *   Using `int mid = (int) (low + ((long) high - low) / 2);` prevents both integer overflow
     *   (when values span [-10^9, 10^9]) and infinite loops with negative numbers (since Java's
     *   `(low + high) / 2` truncates toward zero instead of floor, causing `mid == high` when
     *   `low = -5, high = -4`).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * log(max - min)), where N = matrix.length, min = matrix[0][0],
     *                     and max = matrix[N - 1][N - 1]. Since max - min <= 2 * 10^9,
     *                     log2(2 * 10^9) <= 31 iterations, making this effectively <= 31 * 2N steps.
     * - Space Complexity: O(1) total (satisfies the O(1) memory follow-up!).
     *     * Auxiliary Stack Space: O(1) (iterative binary search and staircase helper).
     *     * Heap Space:            O(1) (no extra data structures allocated).
     */
    public static int kthSmallestOptimal(int[][] matrix, int k) {
        int n = matrix.length;
        int low = matrix[0][0];
        int high = matrix[n - 1][n - 1];

        while (low < high) {
            // Safe floor midpoint that avoids both 32-bit overflow and negative truncation bugs
            int mid = (int) (low + ((long) high - low) / 2);

            if (countLessOrEqual(matrix, mid) < k) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }

        return low;
    }

    /**
     * Helper for Phase 1: Counts elements <= target in O(N) time using bottom-left staircase scan.
     */
    private static int countLessOrEqual(int[][] matrix, int target) {
        int n = matrix.length;
        int row = n - 1;
        int col = 0;
        int count = 0;

        while (row >= 0 && col < n) {
            if (matrix[row][col] <= target) {
                // Entire vertical segment matrix[0..row][col] is <= target
                count += (row + 1);
                col++;
            } else {
                row--;
            }
        }

        return count;
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (The "Think It" Stage - Flatten & Sort via Java 8 Streams)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Completely ignoring the row-wise and column-wise sorted properties, the most straightforward
     * way to find the kth smallest element is to flatten all N^2 matrix entries into a single
     * 1D sequence, sort them in ascending order, and pick the element at index (k - 1).
     *
     * Java 8 Stream API makes this remarkably concise via `flatMapToInt(Arrays::stream)`.
     *
     * Why this is suboptimal:
     * 1. It wastes the pre-sorted structure of the matrix, incurring an O(N^2 log N) sort cost.
     * 2. It buffers all N^2 elements in memory to perform the sort, violating the problem's
     *    explicit requirement for memory complexity strictly better than O(N^2).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2 * log(N^2)) = O(N^2 * log N), where N = matrix.length.
     * - Space Complexity: O(N^2) total.
     *     * Auxiliary Stack Space: O(log N) (Dual-Pivot Quicksort recursion inside IntStream.sorted()).
     *     * Heap Space:            O(N^2) (internal primitive buffer holding all N^2 elements).
     */
    public static int kthSmallestBruteForce(int[][] matrix, int k) {
        return Arrays.stream(matrix)
                .flatMapToInt(Arrays::stream)
                .sorted()
                .skip(k - 1L)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid matrix or k: " + k));
    }

    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH 1 (Min-Heap / K-Way Merge of Sorted Rows)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Transitioning from Brute Force: Instead of ignoring the sorted structure, notice that each
     * row is an independently sorted array. Finding the kth smallest element is identical to the
     * classic "Merge K Sorted Lists" problem (LeetCode 23), stopping early after the kth pop!
     *
     * Optimization using column sorting:
     * Because column 0 is also sorted, the kth smallest element can NEVER come from a row with
     * index >= k. Therefore, we only seed the Min-Heap with the first `Math.min(n, k)` rows.
     *
     * Steps:
     * 1. Seed a Min-Heap with tuples `{value, row, col}` for the first element of rows `0..min(n, k) - 1`.
     * 2. Repeat `k - 1` times:
     *    - Poll the smallest element `{val, r, c}`.
     *    - If row `r` has a next column (`c + 1 < n`), push `{matrix[r][c + 1], r, c + 1}`.
     * 3. The element at the top of the Min-Heap is the kth smallest element.
     *
     * Comparison to Phase 1 (Optimal):
     * - Satisfies the "better than O(N^2) memory" requirement with O(min(N, k)) space.
     * - Can outperform Phase 1 when `k` is very small relative to `N` (e.g., k = 5 on a 300x300 matrix),
     *   because its runtime depends on `k` rather than `N * log(valueRange)`.
     * - However, when `k` is close to `N^2`, time degrades to O(N^2 log N).
     *
     * Complexity Analysis:
     * - Let M = min(N, k).
     * - Time Complexity:  O(M * log M + k * log M) = O((M + k) * log(min(N, k))).
     * - Space Complexity: O(min(N, k)) total.
     *     * Auxiliary Stack Space: O(1) (iterative heap operations).
     *     * Heap Space:            O(min(N, k)) (PriorityQueue holds at most M 3-element int arrays).
     */
    public static int kthSmallestMinHeap(int[][] matrix, int k) {
        int n = matrix.length;
        int initialRows = Math.min(n, k);

        // Store {value, row, col}; use Comparator.comparingInt to avoid subtraction overflow
        PriorityQueue<int[]> minHeap = new PriorityQueue<>(
                initialRows,
                Comparator.comparingInt(cell -> cell[0])
        );

        // Java 8 Stream API: seed the first element of each candidate row
        IntStream.range(0, initialRows)
                .forEach(r -> minHeap.offer(new int[]{matrix[r][0], r, 0}));

        // Extract the smallest element (k - 1) times, advancing along the popped element's row
        for (int step = 0; step < k - 1; step++) {
            int[] current = minHeap.poll();
            int r = current[1];
            int c = current[2];

            if (c + 1 < n) {
                minHeap.offer(new int[]{matrix[r][c + 1], r, c + 1});
            }
        }

        return minHeap.peek()[0];
    }

    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH 2 (Max-Heap of Size K with Row-Level Pruning)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Another common interview pattern for "Kth Smallest" problems is maintaining a bounded
     * Max-Heap of size `k`. As we scan the matrix, we push elements into the heap; whenever the
     * heap exceeds size `k`, we evict the largest element. After scanning, the root of the
     * Max-Heap is the kth smallest element.
     *
     * Pruning Enhancement:
     * Because each row is sorted, once the heap reaches size `k`, if `matrix[r][c] >= maxHeap.peek()`,
     * no remaining element to the right in row `r` can possibly enter the top-k smallest set, so
     * we immediately `break` out of the inner loop.
     *
     * Trade-off / Interview Evaluation:
     * - Simple to code and works well when `k` is very small.
     * - CAUTION: Its heap space is O(k). When `k = N^2`, space becomes O(N^2), which violates the
     *   problem's strict "< O(N^2) memory" constraint in the worst case. Always prefer Phase 1
     *   (O(1) space) or Phase 3A (O(min(N, k)) space) in interviews!
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2 * log k) in the worst case (when pruning rarely triggers).
     * - Space Complexity: O(k) total (up to O(N^2) when k == N^2).
     *     * Auxiliary Stack Space: O(1) (iterative).
     *     * Heap Space:            O(k) (PriorityQueue storing up to k boxed Integer objects).
     */
    public static int kthSmallestMaxHeap(int[][] matrix, int k) {
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(k + 1, Comparator.reverseOrder());

        for (int[] row : matrix) {
            for (int val : row) {
                // Early row pruning: sorted row guarantees subsequent elements are also >= peek
                if (maxHeap.size() == k && val >= maxHeap.peek()) {
                    break;
                }
                maxHeap.offer(val);
                if (maxHeap.size() > k) {
                    maxHeap.poll();
                }
            }
        }

        return maxHeap.peek();
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        record TestCase(String name, int[][] matrix, int k, int expected) {}

        TestCase[] testCases = {
                new TestCase(
                        "Example 1 (Standard 3x3 with duplicates)",
                        new int[][]{{1, 5, 9}, {10, 11, 13}, {12, 13, 15}},
                        8, 13
                ),
                new TestCase(
                        "Example 2 (Single negative 1x1)",
                        new int[][]{{-5}},
                        1, -5
                ),
                new TestCase(
                        "Edge Case: All Zeros",
                        new int[][]{{0, 0}, {0, 0}},
                        3, 0
                ),
                new TestCase(
                        "Edge Case: Negatives, Zeros & Positives",
                        new int[][]{{-10, -5, 0}, {-4, 0, 2}, {0, 3, 7}},
                        5, 0
                ),
                new TestCase(
                        "Edge Case: k = 1 (Global Minimum)",
                        new int[][]{{1, 2}, {1, 3}},
                        1, 1
                ),
                new TestCase(
                        "Edge Case: k = N^2 (Global Maximum)",
                        new int[][]{{1, 2}, {1, 3}},
                        4, 3
                ),
                new TestCase(
                        "Edge Case: Heavy Duplicates",
                        new int[][]{{1, 2, 2}, {2, 2, 3}, {2, 3, 4}},
                        5, 2
                ),
                new TestCase(
                        "Edge Case: Extreme Bounds (-10^9 to 10^9)",
                        new int[][]{{-1_000_000_000, 0}, {0, 1_000_000_000}},
                        2, 0
                ),
                new TestCase(
                        "Edge Case: All Negative Values (Midpoint Floor Check)",
                        new int[][]{{-10, -8}, {-9, -7}},
                        2, -9
                ),
                new TestCase(
                        "Standard 4x4 Matrix",
                        new int[][]{
                                {1,  4,  7,  11},
                                {2,  5,  8,  12},
                                {3,  6,  9,  16},
                                {10, 13, 14, 17}
                        },
                        10, 10
                )
        };

        System.out.println("Running Test Suite for LeetCode 378: Kth Smallest Element in a Sorted Matrix...\n");

        boolean allPassed = IntStream.range(0, testCases.length).allMatch(i -> {
            TestCase tc = testCases[i];

            int resOptimal = kthSmallestOptimal(tc.matrix(), tc.k());
            int resBrute   = kthSmallestBruteForce(tc.matrix(), tc.k());
            int resMinHeap = kthSmallestMinHeap(tc.matrix(), tc.k());
            int resMaxHeap = kthSmallestMaxHeap(tc.matrix(), tc.k());

            boolean passed = (resOptimal == tc.expected())
                    && (resBrute == tc.expected())
                    && (resMinHeap == tc.expected())
                    && (resMaxHeap == tc.expected());

            System.out.printf(
                    "Test %2d | %-52s | k=%2d | Exp: %3d | Opt: %3d | Brute: %3d | MinH: %3d | MaxH: %3d | %s%n",
                    i + 1, tc.name(), tc.k(), tc.expected(),
                    resOptimal, resBrute, resMinHeap, resMaxHeap,
                    passed ? "PASS" : "FAIL"
            );

            return passed;
        });

        System.out.println("\nOverall Test Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}
