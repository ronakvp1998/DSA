package strivers.greedyalgorithm.intervals;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 56. Merge Intervals
 * ============================================================================
 *
 * [PROBLEM STATEMENT]
 * Given an array of intervals where intervals[i] = [start_i, end_i], merge all
 * overlapping intervals, and return an array of the non-overlapping intervals
 * that cover all the intervals in the input.
 *
 * [INPUT / OUTPUT FORMAT]
 * - Input:  int[][] intervals (each element is a 2-element array [start, end])
 * - Output: int[][] (array of merged, non-overlapping intervals)
 *
 * [CONSTRAINTS]
 * - 1 <= intervals.length <= 10^4
 * - intervals[i].length == 2
 * - 0 <= start_i <= end_i <= 10^4
 *
 * [EXAMPLES]
 * Example 1:
 *   Input:  intervals = [[1,3],[2,6],[8,10],[15,18]]
 *   Output: [[1,6],[8,10],[15,18]]
 *   Explanation: Since intervals [1,3] and [2,6] overlap, merge them into [1,6].
 *
 * Example 2:
 *   Input:  intervals = [[1,4],[4,5]]
 *   Output: [[1,5]]
 *   Explanation: Intervals [1,4] and [4,5] are considered overlapping.
 *
 * Example 3:
 *   Input:  intervals = [[4,7],[1,4]]
 *   Output: [[1,7]]
 *   Explanation: Intervals [1,4] and [4,7] are considered overlapping.
 *
 * [CORE INSIGHT]
 * Two intervals [s1, e1] and [s2, e2] overlap if and only if:
 *     max(s1, s2) <= min(e1, e2)
 *
 * If we sort all intervals by their start time (`start_i`), any intervals that
 * can be merged MUST appear contiguously in the sorted order. This transforms
 * an all-pairs overlap problem into a single-pass Greedy scan (Non-DP).
 */
public class MergeIntervals {

    /*
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Sort by Start Time + Single-Pass Greedy Merge)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * 1. Sort the intervals in ascending order of `start` time.
     * 2. Maintain a `merged` list initialized with the first interval.
     * 3. For every subsequent interval `curr`:
     *    - Compare `curr[0]` with the end of the last merged interval `last[1]`.
     *    - If `curr[0] <= last[1]`, they overlap (including touching endpoints
     *      like [1,4] and [4,5]). Extend `last[1] = Math.max(last[1], curr[1])`.
     *    - Otherwise, `curr` starts strictly after `last` ends; append `curr`
     *      as a new disjoint interval.
     *
     * Note: We copy the input array before sorting to avoid mutating the caller's
     * data, and use `Integer.compare` to prevent integer overflow.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N log N)
     *   Sorting N intervals takes O(N log N); the linear merge pass takes O(N).
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(log N) (TimSort / Dual-Pivot Quicksort stack)
     *   - Auxiliary Heap Space:  O(N) (defensive copy + `merged` output list)
     */
    public int[][] mergeOptimal(int[][] intervals) {
        int[][] sorted = Arrays.stream(intervals)
                .map(interval -> new int[]{interval[0], interval[1]})
                .sorted(Comparator.comparingInt(a -> a[0]))
                .toArray(int[][]::new);

        List<int[]> merged = new ArrayList<>();
        merged.add(sorted[0]);

        for (int i = 1; i < sorted.length; i++) {
            int[] last = merged.get(merged.size() - 1);
            int[] curr = sorted[i];

            if (curr[0] <= last[1]) {
                last[1] = Math.max(last[1], curr[1]);
            } else {
                merged.add(curr);
            }
        }
        return merged.toArray(new int[0][]);

    }
            /* 1. .toArray(int[][]::new) (Stream API)
Called on a Stream<int[]>.
What it expects: A generator function (IntFunction<A[]>) that takes an int (the number of elements)
and creates a new array of that size.
What int[][]::new means:
It is an array constructor reference—shorthand for the lambda size -> new int[size][].
How it works: Once the stream finishes sorting,
it knows how many elements it has, calls new int[size][] using your reference,
and fills it with the sorted int[] pairs.

// Method reference (what you wrote)
.toArray(int[][]::new)
// Exact equivalent lambda
.toArray(size -> new int[size][])  */

            /* 2. merged.toArray(new int[0][]) (List / Collection API)
Called on a List<int[]>.
What it expects: An existing array instance (T[]), not a function.
Because the Collection API dates back to Java 1.2
(long before lambdas existed), p
assing a dummy array was the only way to tell Java what runtime type (int[][]) to return instead of Object[].
Why 0? When the passed array is too small (0 < merged.size()),
toArray ignores it as storage, reads its type (int[][]),
allocates a fresh int[merged.size()][] of the exact right size, and copies the elements in. */

    /*
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Connected Components via BFS)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * The "Think it" stage: What if we don't sort the intervals first?
     * Model each interval as a node in an undirected graph where an edge exists
     * between node `i` and node `j` if `intervals[i]` and `intervals[j]` overlap:
     *     intervals[i][0] <= intervals[j][1] && intervals[j][0] <= intervals[i][1]
     *
     * Every connected component in this graph represents a maximal set of
     * transitively overlapping intervals. Its merged representation is simply:
     *     [min(start in component), max(end in component)]
     *
     * We run a BFS from each unvisited interval to discover its entire component
     * without explicitly materializing an O(N^2) adjacency list.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N^2)
     *   For each of the N nodes popped from the BFS queue, we scan all N intervals
     *   to find unvisited overlapping neighbors.
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(1) (iterative BFS)
     *   - Auxiliary Heap Space:  O(N) (`visited` array, BFS `queue`, and result list)
     */
    public int[][] mergeBruteForce(int[][] intervals) {
        int n = intervals.length;
        boolean[] visited = new boolean[n];
        List<int[]> merged = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (visited[i]) {
                continue;
            }

            Queue<Integer> queue = new ArrayDeque<>();
            queue.offer(i);
            visited[i] = true;

            int minStart = intervals[i][0];
            int maxEnd = intervals[i][1];

            while (!queue.isEmpty()) {
                int currIdx = queue.poll();
                int[] curr = intervals[currIdx];
                minStart = Math.min(minStart, curr[0]);
                maxEnd = Math.max(maxEnd, curr[1]);

                for (int j = 0; j < n; j++) {
                    if (!visited[j] && overlaps(curr, intervals[j])) {
                        visited[j] = true;
                        queue.offer(j);
                    }
                }
            }

            merged.add(new int[]{minStart, maxEnd});
        }

        // Sort final output by start time for deterministic comparison
        merged.sort(Comparator.comparingInt(a -> a[0]));
        return merged.toArray(new int[0][]);
    }

    private boolean overlaps(int[] a, int[] b) {
        return a[0] <= b[1] && b[0] <= a[1];
    }

    /*
     * ========================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Line Sweep / Scaled Difference Array)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * Transition from Optimal: Notice the constraint `0 <= start_i <= end_i <= 10^4`.
     * When the coordinate domain K is small, we can eliminate O(N log N) sorting
     * entirely using a **Difference Array** (Counting Sort / Line Sweep).
     *
     * Subtle Edge Case & 2x Scaling Trick:
     * On integer coordinates, [1, 2] and [3, 4] are adjacent integers (2 and 3)
     * that must NOT merge, while [0, 0] is a zero-length point interval that must
     * still be preserved.
     * By scaling every coordinate by 2:
     *   - Interval [s, e] marks the inclusive range [2*s, 2*e].
     *   - We apply `diff[2*s]++` and `diff[2*e + 1]--`.
     *   - [1, 2] -> [2, 4] and [3, 4] -> [6, 8] leave index 5 with active count 0!
     *   - [1, 4] -> [2, 8] and [4, 5] -> [8, 10] overlap at index 8 and merge!
     *   - [0, 0] -> [0, 0] has active count > 0 at index 0, then drops at index 1.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N + K)
     *   Where K is the maximum end coordinate (<= 10^4). Strictly linear when K = O(N).
     * - Space Complexity: O(K)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(K) (difference array of size 2 * maxEnd + 2)
     */
    public int[][] mergeLineSweep(int[][] intervals) {
        int maxEnd = Arrays.stream(intervals)
                .mapToInt(interval -> interval[1])
                .max()
                .orElse(0);

        int[] diff = new int[2 * maxEnd + 2];
        for (int[] interval : intervals) {
            diff[2 * interval[0]]++;
            diff[2 * interval[1] + 1]--;
        }

        List<int[]> merged = new ArrayList<>();
        int activeCount = 0;
        int start = -1;

        for (int pos = 0; pos < diff.length; pos++) {
            int prevCount = activeCount;
            activeCount += diff[pos];

            if (prevCount == 0 && activeCount > 0) {
                start = pos / 2;
            } else if (prevCount > 0 && activeCount == 0) {
                merged.add(new int[]{start, (pos - 1) / 2});
            }
        }

        return merged.toArray(new int[0][]);
    }

    /*
     * ========================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (Min-Heap / PriorityQueue Streaming Merge)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * Transition from Optimal: Instead of sorting an array upfront, we can feed
     * intervals into a Min-Heap ordered by `start` time. This pattern is useful
     * when intervals arrive from multiple sorted streams (k-way merge) or when
     * you want to process intervals lazily in chronological order.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N log N)
     *   Inserting N intervals and polling N intervals from the heap each take O(log N).
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(N) (PriorityQueue + merged result list)
     */
    public int[][] mergeMinHeap(int[][] intervals) {
        PriorityQueue<int[]> minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        for (int[] interval : intervals) {
            minHeap.offer(new int[]{interval[0], interval[1]});
        }

        List<int[]> merged = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            int[] curr = minHeap.poll();
            if (merged.isEmpty() || merged.get(merged.size() - 1)[1] < curr[0]) {
                merged.add(curr);
            } else {
                int[] last = merged.get(merged.size() - 1);
                last[1] = Math.max(last[1], curr[1]);
            }
        }

        return merged.toArray(new int[0][]);
    }

    /*
     * ========================================================================
     * TESTING SUITE
     * ========================================================================
     */
    private static class TestCase {
        final String name;
        final int[][] input;
        final int[][] expected;

        TestCase(String name, int[][] input, int[][] expected) {
            this.name = name;
            this.input = input;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        MergeIntervals solver = new MergeIntervals();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (Standard overlaps)",
                        new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}},
                        new int[][]{{1, 6}, {8, 10}, {15, 18}}),
                new TestCase("Example 2 (Touching endpoints)",
                        new int[][]{{1, 4}, {4, 5}},
                        new int[][]{{1, 5}}),
                new TestCase("Example 3 (Unsorted touching)",
                        new int[][]{{4, 7}, {1, 4}},
                        new int[][]{{1, 7}}),
                new TestCase("Zero-value point interval [0,0]",
                        new int[][]{{0, 0}},
                        new int[][]{{0, 0}}),
                new TestCase("Zero-value + adjacent non-overlapping",
                        new int[][]{{0, 0}, {1, 2}, {3, 4}},
                        new int[][]{{0, 0}, {1, 2}, {3, 4}}),
                new TestCase("Nested intervals (one swallows all)",
                        new int[][]{{1, 10}, {2, 3}, {4, 5}, {6, 9}},
                        new int[][]{{1, 10}}),
                new TestCase("Duplicate identical intervals",
                        new int[][]{{2, 5}, {2, 5}, {2, 5}},
                        new int[][]{{2, 5}}),
                new TestCase("Reverse-sorted chain merge",
                        new int[][]{{5, 6}, {3, 5}, {1, 3}, {0, 1}},
                        new int[][]{{0, 6}}),
                new TestCase("Max constraint boundary (10^4)",
                        new int[][]{{9998, 10000}, {0, 0}, {9995, 9998}},
                        new int[][]{{0, 0}, {9995, 10000}})
        );

        System.out.println("Running Test Suite for LeetCode 56...\n");

        boolean allPassed = IntStream.range(0, testCases.size()).allMatch(idx -> {
            TestCase tc = testCases.get(idx);
            int[][] resOptimal    = solver.mergeOptimal(tc.input);
            int[][] resBruteForce = solver.mergeBruteForce(tc.input);
            int[][] resLineSweep  = solver.mergeLineSweep(tc.input);
            int[][] resMinHeap    = solver.mergeMinHeap(tc.input);

            boolean passed = Arrays.deepEquals(resOptimal, tc.expected)
                    && Arrays.deepEquals(resBruteForce, tc.expected)
                    && Arrays.deepEquals(resLineSweep, tc.expected)
                    && Arrays.deepEquals(resMinHeap, tc.expected);

            System.out.printf("Test %2d [%s]: %s%n", idx + 1, tc.name, passed ? "PASS" : "FAIL");
            if (!passed) {
                System.out.printf("   Expected:   %s%n", Arrays.deepToString(tc.expected));
                System.out.printf("   Optimal:    %s%n", Arrays.deepToString(resOptimal));
                System.out.printf("   BruteForce: %s%n", Arrays.deepToString(resBruteForce));
                System.out.printf("   LineSweep:  %s%n", Arrays.deepToString(resLineSweep));
                System.out.printf("   MinHeap:    %s%n", Arrays.deepToString(resMinHeap));
            }
            return passed;
        });

        System.out.println("\nOverall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}
