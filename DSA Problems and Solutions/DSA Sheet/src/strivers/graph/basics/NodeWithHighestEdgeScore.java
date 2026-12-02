package strivers.graph.basics;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ============================================================================
 *
 * Problem: 2374. Node With Highest Edge Score (LeetCode - Medium)
 *
 * Formal Problem Statement:
 * You are given a directed graph with `n` nodes labeled from `0` to `n - 1`,
 * where each node has exactly one outgoing edge.
 *
 * The graph is represented by a given 0-indexed integer array `edges` of
 * length `n`, where `edges[i]` indicates that there is a directed edge from
 * node `i` to node `edges[i]`.
 *
 * The edge score of a node `i` is defined as the sum of the labels of all the
 * nodes that have an edge pointing to `i`.
 *
 * Return the node with the highest edge score. If multiple nodes have the same
 * edge score, return the node with the smallest index.
 *
 * Input Format:
 * - int[] edges : 0-indexed array of length n where edges[i] is the target
 *                 node of the directed edge originating from node i.
 *
 * Output Format:
 * - int         : The label (index) of the node with the highest edge score
 *                 (smallest index in case of a tie).
 *
 * Constraints:
 * - n == edges.length
 * - 2 <= n <= 10^5
 * - 0 <= edges[i] < n
 * - edges[i] != i
 *
 * Examples:
 *
 * Example 1:
 *   Input:  edges = [1,0,0,0,0,7,7,5]
 *   Output: 7
 *   Explanation:
 *     - Nodes 1, 2, 3, and 4 point to node 0 -> score(0) = 1 + 2 + 3 + 4 = 10
 *     - Node 0 points to node 1              -> score(1) = 0
 *     - Node 7 points to node 5              -> score(5) = 7
 *     - Nodes 5 and 6 point to node 7        -> score(7) = 5 + 6 = 11
 *     Node 7 has the highest edge score (11), so return 7.
 *
 * Example 2:
 *   Input:  edges = [2,0,0,2]
 *   Output: 0
 *   Explanation:
 *     - Nodes 1 and 2 point to node 0 -> score(0) = 1 + 2 = 3
 *     - Nodes 0 and 3 point to node 2 -> score(2) = 0 + 3 = 3
 *     Nodes 0 and 2 tie with score 3. Node 0 has the smaller index, so return 0.
 *
 * ============================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP PROBLEM)
 * ============================================================================
 * - Phase 1: Optimal Approach     -> Direct-addressing `long[]` score array
 *                                    (in-degree sum accumulation) + linear max scan.
 * - Phase 2: Brute Force Approach -> Nested loop computing each node's score
 *                                    independently in O(1) extra space.
 * - Phase 3: Alternative Approach -> Declarative Java 8 Stream API using
 *                                    `Collectors.groupingBy` and `summingLong`.
 */
public class NodeWithHighestEdgeScore {

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Direct-Addressing Score Array)
     * ========================================================================
     *
     * Detailed Intuition:
     * Because node labels are strictly bounded in `[0, n - 1]`, we can use a
     * primitive array `long[] scores = new long[n]` as a zero-overhead hash map.
     *
     * 1. Accumulation Pass: For each source node `i` from `0` to `n - 1`, its
     *    outgoing edge points to `edges[i]`, so we add `i` to `scores[edges[i]]`.
     * 2. CRITICAL INTERVIEW CATCH (Integer Overflow):
     *    With `n = 10^5`, if all nodes `1..99,999` point to node `0`, its edge
     *    score is `99,999 * 100,000 / 2 = 4,999,950,000`, which exceeds
     *    `Integer.MAX_VALUE` (2,147,483,647). Using `long[]` prevents silent
     *    32-bit overflow.
     * 3. Selection Pass: Iterate `i` from `0` to `n - 1` and update `bestNode`
     *    ONLY on a strict inequality (`scores[i] > maxScore`). Strict `>`
     *    naturally preserves the smallest index on ties.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = edges.length (two linear passes).
     * - Space Complexity: O(N) total.
     *                     - Auxiliary Stack Space: O(1) (primitive loop locals).
     *                     - Heap Space: O(N) for the `long[n]` scores array.
     */
    public int edgeScoreOptimal(int[] edges) {
        int n = edges.length;
        long[] scores = new long[n];

        for (int i = 0; i < n; i++) {
            scores[edges[i]] += i;
        }

        int bestNode = 0;
        long maxScore = -1L;

        for (int i = 0; i < n; i++) {
            if (scores[i] > maxScore) {
                maxScore = scores[i];
                bestNode = i;
            }
        }

        return bestNode;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Per-Node Full Scan)
     * ========================================================================
     *
     * Detailed Intuition:
     * The "Think It" approach directly mirrors the problem definition without
     * allocating any auxiliary array: for each candidate `target` node from `0`
     * to `n - 1`, scan the entire `edges` array to sum every source index `src`
     * where `edges[src] == target`.
     *
     * Transition to Optimal (Phase 1):
     * This approach scans the entire `edges` array `N` separate times, doing
     * `O(N^2)` work (which will TLE for `n = 10^5`). Phase 1 trades `O(N)` heap
     * space to accumulate all node scores simultaneously in a single pass.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2), where N = edges.length.
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (fixed primitive locals).
     *                     - Heap Space: O(1) (no dynamic allocations).
     */
    public int edgeScoreBruteForce(int[] edges) {
        int n = edges.length;
        int bestNode = 0;
        long maxScore = -1L;

        for (int target = 0; target < n; target++) {
            long currentScore = 0L;
            for (int src = 0; src < n; src++) {
                if (edges[src] == target) {
                    currentScore += src;
                }
            }

            if (currentScore > maxScore) {
                maxScore = currentScore;
                bestNode = target;
            }
        }

        return bestNode;
    }

    /**
     * ========================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Java 8 Stream API + HashMap Grouping)
     * ========================================================================
     *
     * Detailed Intuition:
     * Transitioning from imperative indexing (Phase 1) to a declarative
     * functional pipeline, we stream all source indices `0..n-1`, group them by
     * their target node `edges[i]`, and sum the source indices as `long` values
     * using `Collectors.summingLong`.
     *
     * Finally, we find the maximum entry using a composite `Comparator`:
     * - Primary key: higher edge score (`Map.Entry.comparingByValue()`)
     * - Tie-breaker: smaller node index (`Comparator.reverseOrder()` on key,
     *   because `.max()` picks the largest element according to the comparator).
     *
     * Note: While cleaner to read in functional codebases, this approach incurs
     * autoboxing (`Integer`, `Long`) and `HashMap` bucket overhead compared to
     * Phase 1's cache-friendly `long[]` array.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N) average, where N = edges.length (HashMap
     *                     grouping + single pass over map entries).
     * - Space Complexity: O(N) total.
     *                     - Auxiliary Stack Space: O(1) (constant stream depth).
     *                     - Heap Space: O(N) for the `Map<Integer, Long>` and
     *                       boxed key/value objects.
     */
    public int edgeScoreStream(int[] edges) {
        return IntStream.range(0, edges.length)
                .boxed()
                .collect(Collectors.groupingBy(
                        i -> edges[i],
                        Collectors.summingLong(Integer::longValue)
                ))
                .entrySet()
                .stream()
                .max(Comparator
                        .comparingLong((Map.Entry<Integer, Long> e) -> e.getValue())
                        .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
                .map(Map.Entry::getKey)
                .orElse(0);
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     * Tests all approaches on standard examples, tie-breaking cases, and a
     * large-scale 32-bit integer overflow stress test (n = 100,000).
     */
    public static void main(String[] args) {
        NodeWithHighestEdgeScore solver = new NodeWithHighestEdgeScore();

        Object[][] testCases = {
                // { Test Name, edges, expectedNode }
                { "Example 1 (Standard)",       new int[]{1, 0, 0, 0, 0, 7, 7, 5}, 7 },
                { "Example 2 (Tie-Breaker)",    new int[]{2, 0, 0, 2},             0 },
                { "Edge: Minimum n = 2",        new int[]{1, 0},                   0 },
                { "Edge: All Point to Last",    new int[]{3, 3, 3, 0},             3 },
                { "Edge: High Index Single",    new int[]{1, 2, 3, 4, 0},          0 }
        };

        System.out.println("Running Test Suite for 2374. Node With Highest Edge Score...\n");

        Arrays.stream(testCases).forEach(tc -> {
            String name = (String) tc[0];
            int[] edges = (int[]) tc[1];
            int expected = (int) tc[2];

            int resOpt = solver.edgeScoreOptimal(edges);
            int resBrute = solver.edgeScoreBruteForce(edges);
            int resStream = solver.edgeScoreStream(edges);

            boolean passed = (resOpt == expected)
                    && (resBrute == expected)
                    && (resStream == expected);

            System.out.printf("[%s] %-26s | Expected: %d | Opt: %d | Brute: %d | Stream: %d%n",
                    passed ? "PASS" : "FAIL", name, expected, resOpt, resBrute, resStream);
        });

        // Stress Test: 32-bit Integer Overflow Case (n = 100,000, max score = 4,999,950,000)
        int n = 100_000;
        int[] overflowEdges = new int[n];
        overflowEdges[0] = 1; // Node 0 points to 1; all nodes 1..99,999 point to 0
        int expectedOverflow = 0;

        int optOverflow = solver.edgeScoreOptimal(overflowEdges);
        int streamOverflow = solver.edgeScoreStream(overflowEdges);
        boolean overflowPassed = (optOverflow == expectedOverflow) && (streamOverflow == expectedOverflow);

        System.out.printf("[%s] %-26s | Expected: %d | Opt: %d | Brute: SKIP | Stream: %d%n",
                overflowPassed ? "PASS" : "FAIL", "Edge: Int Overflow (10^5)",
                expectedOverflow, optOverflow, streamOverflow);
    }
}