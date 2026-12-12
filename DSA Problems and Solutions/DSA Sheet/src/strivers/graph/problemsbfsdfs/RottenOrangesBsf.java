package strivers.graph.problemsbfsdfs;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ============================================================================
 *
 * Problem: 994. Rotting Oranges (LeetCode - Medium)
 *
 * Formal Problem Statement:
 * You are given an m x n grid where each cell can have one of three values:
 *   - 0 representing an empty cell,
 *   - 1 representing a fresh orange, or
 *   - 2 representing a rotten orange.
 *
 * Every minute, any fresh orange that is 4-directionally adjacent to a rotten
 * orange becomes rotten.
 *
 * Return the minimum number of minutes that must elapse until no cell has a
 * fresh orange. If this is impossible, return -1.
 *
 * Constraints:
 *   - m == grid.length
 *   - n == grid[i].length
 *   - 1 <= m, n <= 10
 *   - grid[i][j] is 0, 1, or 2.
 *
 * Input / Output Format:
 *   - Input:  int[][] grid (2D matrix of 0s, 1s, and 2s)
 *   - Output: int (minimum minutes to rot all fresh oranges, or -1 if impossible)
 *
 * Examples:
 *   Example 1:
 *     Input:  grid = [[2,1,1],[1,1,0],[0,1,1]]
 *     Output: 4
 *     Explanation:
 *       Minute 0: [[2,1,1],[1,1,0],[0,1,1]]
 *       Minute 1: [[2,2,1],[2,1,0],[0,1,1]]
 *       Minute 2: [[2,2,2],[2,2,0],[0,1,1]]
 *       Minute 3: [[2,2,2],[2,2,0],[0,2,1]]
 *       Minute 4: [[2,2,2],[2,2,0],[0,2,2]]
 *
 *   Example 2:
 *     Input:  grid = [[2,1,1],[0,1,1],[1,0,1]]
 *     Output: -1
 *     Explanation: The orange in the bottom left corner (row 2, col 0) is never
 *     rotten, because rotting only happens 4-directionally.
 *
 *   Example 3:
 *     Input:  grid = [[0,2]]
 *     Output: 0
 *     Explanation: Since there are already no fresh oranges at minute 0, the
 *     answer is just 0.
 *
 * ============================================================================
 * EVALUATION OF PROVIDED CODE
 * ============================================================================
 * Verdict: OPTIMAL (Asymptotically)
 *
 * The provided Multi-Source BFS implementation (`orangeRotting`) is the
 * optimal approach for this problem:
 *   - Time Complexity:  O(N * M) — every cell is visited at most once.
 *   - Space Complexity: O(N * M) — for the BFS queue and visited matrix.
 *   - Interview Bonus:  Because it uses a separate `vis` matrix instead of
 *     mutating `grid` in-place, it preserves input immutability (often
 *     preferred in production and senior-level interviews).
 *   - Minor Micro-Optimization: In Phase 3, we also demonstrate an In-Place
 *     BFS variant (eliminating the `vis` matrix) and a Multi-Source DFS
 *     alternative for completeness.
 * ============================================================================
 */
public class RottenOrangesBsf {

    /**
     * Helper class to store:
     * - row index (nRow)
     * - column index (nCol)
     * - time at which this orange became rotten (time)
     */
    static class Pair {
        int nRow;
        int nCol;
        int time;

        public Pair(int nRow, int nCol, int time) {
            this.nRow = nRow;
            this.nCol = nCol;
            this.time = time;
        }
    }

    // 4-directional movement vectors: Up, Right, Down, Left
    private static final int[] D_ROW = {-1, 0, 1, 0};
    private static final int[] D_COL = {0, 1, 0, -1};

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH — Multi-Source BFS (Provided Code)
     * ========================================================================
     *
     * Detailed Intuition:
     * Because rotting spreads simultaneously from ALL initially rotten oranges
     * at a uniform rate (1 unit of distance = 1 minute), this is a classic
     * unweighted shortest-path problem on a grid.
     *
     * Pushing all initially rotten oranges (value == 2) into the queue at
     * time = 0 lets Breadth-First Search explore the grid level by level.
     * The first time a fresh orange is reached, it is guaranteed to be via
     * the shortest possible time. Tracking `cnt` (rotted fresh oranges) against
     * `cntFresh` (initial fresh oranges) lets us detect unreachable oranges in
     * O(1) time at the end without rescanning the grid.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * M)
     *     Initial grid scan takes O(N * M). Each cell is enqueued and dequeued
     *     at most once, checking 4 neighbors in O(1) time.
     * - Space Complexity: O(N * M)
     *     * Auxiliary Stack Space: O(1) (iterative, no recursion).
     *     * Heap Space: O(N * M) for the `vis` matrix + O(N * M) worst-case
     *       for the BFS `queue` (e.g., if all cells are initially rotten).
     */
    private static int orangeRotting(int[][] grid) {

        int n = grid.length;        // Total rows
        int m = grid[0].length;     // Total columns

        Queue<Pair> queue = new LinkedList<>();

        int[][] vis = new int[n][m];    // Visited matrix to mark rotten oranges
        int cntFresh = 0;               // Count of fresh oranges

        // STEP 1: Initialize the queue with all initial rotten oranges
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {

                if (grid[i][j] == 2) {
                    queue.add(new Pair(i, j, 0));   // Push rotten orange with time 0
                    vis[i][j] = 2;                  // Mark visited as rotten
                } else {
                    vis[i][j] = 0;                  // Mark as not visited yet
                }

                if (grid[i][j] == 1) {
                    cntFresh++;                     // Count fresh oranges
                }
            }
        }

        int time = 0;                 // Stores total time required
        int cnt = 0;                  // Count how many oranges actually became rotten

        // Directions array for 4-directional traversal
        int[] dRow = {-1, 0, 1, 0};
        int[] dCol = {0, 1, 0, -1};

        // STEP 2: BFS traversal
        while (!queue.isEmpty()) {

            int r = queue.peek().nRow;
            int c = queue.peek().nCol;
            int t = queue.peek().time;
            queue.remove();

            time = Math.max(time, t); // Track max time level reached

            // Explore all 4 neighbours
            for (int i = 0; i < 4; i++) {
                int nRow = r + dRow[i];
                int nCol = c + dCol[i];

                // Check valid index + not visited + fresh orange
                if (nRow >= 0 && nRow < n && nCol >= 0 && nCol < m &&
                        vis[nRow][nCol] == 0 && grid[nRow][nCol] == 1) {
                    queue.add(new Pair(nRow, nCol, t + 1)); // Rot it at next time
                    vis[nRow][nCol] = 2;                    // Mark rotten
                    cnt++;                                  // Count rotted fresh orange
                }
            }
        }

        // STEP 3: If not all fresh oranges rotted -> impossible
        if (cnt != cntFresh) return -1;

        return time;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Minute-by-Minute Grid Simulation
     * ========================================================================
     *
     * Detailed Intuition:
     * Before recognizing Multi-Source BFS, the most direct way to "think it"
     * is to simulate the process literally minute by minute:
     *   - Start with `timestamp = 2` (representing minute 0's rotten oranges).
     *   - In each pass over the entire grid, find every cell equal to the
     *     current `timestamp` and mark its 4-directional fresh neighbors as
     *     `timestamp + 1` (so newly rotted oranges don't chain-rot in the
     *     same minute).
     *   - Repeat until a full scan produces zero new rotten oranges.
     *   - Finally, check if any fresh orange (`1`) remains.
     *
     * Logical Transition to Phase 1:
     * Brute force rescans the entire N x M grid every single minute, even
     * cells that are empty or already processed. Phase 1 eliminates this
     * redundant scanning by using a Queue to visit only the active frontier
     * of newly rotted oranges.
     *
     * Complexity Analysis:
     * - Time Complexity:  O((N * M)^2)
     *     In the worst case (a snake-like path of fresh oranges), the process
     *     takes up to N * M minutes, and each minute scans all N * M cells.
     * - Space Complexity: O(N * M)
     *     * Auxiliary Stack Space: O(1).
     *     * Heap Space: O(N * M) to copy the grid so we do not mutate the
     *       caller's input (O(1) if in-place mutation is permitted).
     */
    private static int orangeRottingBruteForce(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        int[][] copy = deepCopy(grid);

        int timestamp = 2; // 2 corresponds to minute 0
        boolean rottedThisMinute;

        do {
            rottedThisMinute = false;
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < m; c++) {
                    if (copy[r][c] == timestamp) {
                        for (int d = 0; d < 4; d++) {
                            int nr = r + D_ROW[d];
                            int nc = c + D_COL[d];
                            if (nr >= 0 && nr < n && nc >= 0 && nc < m && copy[nr][nc] == 1) {
                                copy[nr][nc] = timestamp + 1;
                                rottedThisMinute = true;
                            }
                        }
                    }
                }
            }
            if (rottedThisMinute) {
                timestamp++;
            }
        } while (rottedThisMinute);

        // Check via Java 8 Stream API if any fresh orange (1) survived
        boolean hasFresh = Arrays.stream(copy)
                .flatMapToInt(Arrays::stream)
                .anyMatch(val -> val == 1);

        return hasFresh ? -1 : (timestamp - 2);
    }

    /**
     * ========================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — In-Place BFS (No Visited Matrix)
     * ========================================================================
     *
     * Detailed Intuition:
     * Building on Phase 1, if mutating the input grid is allowed, we can
     * eliminate the `vis` matrix and the `Pair` wrapper class by:
     *   1. Storing encoded 1D coordinates `r * m + c` in the queue.
     *   2. Marking fresh oranges as `2` directly in `grid` upon enqueueing.
     *   3. Processing the queue level-by-level (`int size = queue.size()`).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * M) — each cell is visited at most once.
     * - Space Complexity: O(N * M)
     *     * Auxiliary Stack Space: O(1).
     *     * Heap Space: O(N * M) worst-case for the BFS queue (halves constant
     *       memory factor compared to Phase 1 by dropping `vis[][]`).
     */
    private static int orangeRottingInPlaceBfs(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        int[][] workGrid = deepCopy(grid); // Copy to keep test runner pure

        Queue<Integer> queue = new LinkedList<>();
        int freshCount = 0;

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                if (workGrid[r][c] == 2) {
                    queue.offer(r * m + c);
                } else if (workGrid[r][c] == 1) {
                    freshCount++;
                }
            }
        }

        if (freshCount == 0) return 0;

        int minutes = 0;
        while (!queue.isEmpty() && freshCount > 0) {
            int levelSize = queue.size();
            minutes++;

            for (int i = 0; i < levelSize; i++) {
                int encoded = queue.poll();
                int r = encoded / m;
                int c = encoded % m;

                for (int d = 0; d < 4; d++) {
                    int nr = r + D_ROW[d];
                    int nc = c + D_COL[d];
                    if (nr >= 0 && nr < n && nc >= 0 && nc < m && workGrid[nr][nc] == 1) {
                        workGrid[nr][nc] = 2;
                        freshCount--;
                        queue.offer(nr * m + nc);
                    }
                }
            }
        }

        return freshCount == 0 ? minutes : -1;
    }

    /**
     * ========================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — Multi-Source DFS (Min-Time Propagation)
     * ========================================================================
     *
     * Detailed Intuition:
     * Unlike BFS, DFS does not explore level by level, so the first time DFS
     * reaches a fresh orange it may NOT be via the shortest path. However, we
     * can still solve the problem with DFS by storing the earliest arrival
     * timestamp (`time >= 2`) directly in the cell and only recursing into a
     * neighbor if we find a strictly smaller timestamp (`copy[nr][nc] > time`).
     *
     * Note: Because constraints are small (m, n <= 10), DFS passes easily,
     * though BFS remains strictly superior in worst-case time complexity.
     *
     * Complexity Analysis:
     * - Time Complexity:  O((N * M)^2) worst-case (cells may be revisited
     *     multiple times if shorter paths are discovered later).
     * - Space Complexity: O(N * M)
     *     * Auxiliary Stack Space: O(N * M) worst-case recursion depth.
     *     * Heap Space: O(N * M) for the working grid copy.
     */
    private static int orangeRottingDfs(int[][] grid) {
        int n = grid.length;
        int m = grid[0].length;
        int[][] copy = deepCopy(grid);

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                if (copy[r][c] == 2) {
                    dfsRot(copy, r, c, 2);
                }
            }
        }

        int maxTimestamp = 2;
        for (int[] row : copy) {
            for (int val : row) {
                if (val == 1) return -1; // Unreachable fresh orange
                maxTimestamp = Math.max(maxTimestamp, val);
            }
        }

        return maxTimestamp - 2;
    }

    private static void dfsRot(int[][] grid, int r, int c, int timestamp) {
        int n = grid.length;
        int m = grid[0].length;

        // Out of bounds, empty cell, or already reached in an equal/shorter time
        if (r < 0 || r >= n || c < 0 || c >= m || grid[r][c] == 0
                || (grid[r][c] > 1 && grid[r][c] < timestamp)) {
            return;
        }

        grid[r][c] = timestamp;
        for (int d = 0; d < 4; d++) {
            dfsRot(grid, r + D_ROW[d], c + D_COL[d], timestamp + 1);
        }
    }

    /**
     * Utility: Deep-copy a 2D int array using Java 8 Stream API.
     */
    private static int[][] deepCopy(int[][] grid) {
        return Arrays.stream(grid)
                .map(int[]::clone)
                .toArray(int[][]::new);
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     */
    private static void runTest(String name, int[][] grid, int expected) {
        int resOptimal = orangeRotting(grid);
        int resBrute = orangeRottingBruteForce(grid);
        int resInPlace = orangeRottingInPlaceBfs(grid);
        int resDfs = orangeRottingDfs(grid);

        boolean allPassed = IntStream.of(resOptimal, resBrute, resInPlace, resDfs)
                .allMatch(res -> res == expected);

        System.out.printf("%-32s | Expected: %2d | BFS: %2d | Brute: %2d | InPlace: %2d | DFS: %2d | %s%n",
                name, expected, resOptimal, resBrute, resInPlace, resDfs,
                allPassed ? "PASS" : "FAIL");
    }

    public static void main(String[] args) {
        System.out.println("==============================================================================================");
        System.out.println("994. Rotting Oranges — Multi-Approach Verification Suite");
        System.out.println("==============================================================================================");

        // Standard LeetCode Examples
        runTest("Example 1 (Standard)", new int[][]{
                {2, 1, 1},
                {1, 1, 0},
                {0, 1, 1}
        }, 4);

        runTest("Example 2 (Unreachable)", new int[][]{
                {2, 1, 1},
                {0, 1, 1},
                {1, 0, 1}
        }, -1);

        runTest("Example 3 (No Fresh)", new int[][]{
                {0, 2}
        }, 0);

        // Edge Cases (Zero-value, single-cell, multi-source)
        runTest("Edge: All Empty (Zeros)", new int[][]{
                {0, 0},
                {0, 0}
        }, 0);

        runTest("Edge: Single Empty Cell", new int[][]{
                {0}
        }, 0);

        runTest("Edge: Single Fresh Cell", new int[][]{
                {1}
        }, -1);

        runTest("Edge: Single Rotten Cell", new int[][]{
                {2}
        }, 0);

        runTest("Edge: Multiple Rotten Sources", new int[][]{
                {2, 1, 1, 1, 2}
        }, 2);
    }
}