package strivers.graph.basics.bfs;

import java.util.*;

/**
 * ============================================================================
 * PROBLEM STATEMENT: BFS Traversal on a 2D Grid Matrix
 * (Striver's A2Z DSA Sheet / Foundation for LeetCode 200: Number of Islands,
 *  LeetCode 733: Flood Fill, LeetCode 994: Rotting Oranges)
 * ============================================================================
 * Given an `n x m` 2D binary matrix `grid` where:
 *   - `1` represents a walkable / valid cell (e.g., land or open path).
 *   - `0` represents a blocked / invalid cell (e.g., water or obstacle).
 *
 * Perform a 4-directional Breadth-First Search (BFS) starting from the top-left
 * cell `(0, 0)` (if it is `1`) and print all reachable cells in level-order.
 * You may move Up, Right, Down, or Left from any valid cell.
 *
 * ----------------------------------------------------------------------------
 * CONSTRAINTS:
 * ----------------------------------------------------------------------------
 * - 1 <= n, m <= 10^3  (Grid dimensions: n rows, m columns)
 * - grid[i][j] is either 0 or 1
 * - Movement is restricted to 4 cardinal directions (Up, Right, Down, Left)
 * - Only cells connected to `(0, 0)` via `1`s are visited; disconnected `1`s
 *   are not reached.
 *
 * ============================================================================
 * MAIN APPROACH: Iterative 4-Directional BFS on an Implicit Graph (2D Grid)
 * ============================================================================
 * 1. What the Algorithm Does:
 *    Treats the 2D grid as an implicit graph where each cell `(row, col)` is a
 *    vertex and edges exist between orthogonally adjacent cells with value `1`.
 *    Starting from `(0, 0)`, it explores cells wave-by-wave (increasing
 *    Manhattan / shortest-path distance) using a Queue.
 *
 * 2. Why This Approach Works:
 *    - Direction arrays `drow` and `dcol` cleanly generate all 4 neighbors
 *      without repetitive `if` blocks.
 *    - A FIFO Queue guarantees that all cells at distance `d` from `(0, 0)`
 *      are visited before any cell at distance `d + 1`.
 *    - A 2D `vis[][]` boolean matrix ensures each cell is enqueued at most
 *      once, preventing infinite loops between adjacent cells.
 *
 * 3. When to Use This Approach:
 *    - Finding the shortest path in an unweighted 2D grid / maze.
 *    - Multi-source spreading problems (e.g., Rotting Oranges, 01 Matrix).
 *    - Flood fill or exploring connected regions (islands).
 *
 * 4. Drawbacks / Limitations:
 *    - Uses O(n * m) extra space for the `vis[][]` array and Queue.
 *    - Starting only from `(0, 0)` skips disconnected components (e.g., cell
 *      `(2, 0)` in `main()` is `1` but unreachable from `(0, 0)`).
 *    - Allocating a new `int[]{nrow, ncol}` array per cell creates minor
 *      object overhead in Java compared to encoding coordinates as `row * m + col`.
 *
 * ============================================================================
 * TRAVERSAL TREE & QUEUE DRY RUN (Note on Recursion / DP)
 * ============================================================================
 * Note: Grid BFS is an ITERATIVE graph traversal algorithm, NOT a recursion or
 * Dynamic Programming (DP) problem. There is no recursion call stack or DP
 * memoization array. Below is the Level-by-Level BFS Traversal Tree, Queue
 * state trace, and final `vis[][]` matrix for the example in `main()`.
 *
 * Example Grid (3 x 3):
 *        Col 0  Col 1  Col 2
 * Row 0: [  1,     1,     0 ]
 * Row 1: [  0,     1,     1 ]
 * Row 2: [  1,     0,     1 ]   <-- Note: (2,0) is '1' but disconnected!
 *
 * Level-by-Level Traversal Tree:
 *   Level 0: (0,0)
 *              |
 *   Level 1: (0,1)
 *              |
 *   Level 2: (1,1)
 *              |
 *   Level 3: (1,2)
 *              |
 *   Level 4: (2,2)
 *
 * Step-by-Step Queue & State Trace (Directions checked: Up, Right, Down, Left):
 * +------+--------+------------------------------+-----------------+
 * | Step | Polled | Valid Unvisited Neighbors    | Queue (Front->) |
 * +------+--------+------------------------------+-----------------+
 * | Init |   -    | grid[0][0] == 1 -> start     | [(0,0)]         |
 * |  1   | (0,0)  | Right: (0,1)                 | [(0,1)]         |
 * |  2   | (0,1)  | Down:  (1,1)                 | [(1,1)]         |
 * |  3   | (1,1)  | Right: (1,2)                 | [(1,2)]         |
 * |  4   | (1,2)  | Down:  (2,2)                 | [(2,2)]         |
 * |  5   | (2,2)  | None                         | []              |
 * +------+--------+------------------------------+-----------------+
 *
 * Final `vis[][]` Matrix State:
 *          Col 0   Col 1   Col 2
 * Row 0: [ true,   true,   false ]
 * Row 1: [ false,  true,   true  ]
 * Row 2: [ false,  false,  true  ]  <-- (2,0) stays false (unreachable)
 *
 * ============================================================================
 * ALTERNATIVE APPROACHES
 * ============================================================================
 * 1. In-Place Grid Modification (Space Optimization):
 *    - Instead of a separate `vis[][]` matrix, mark visited cells by changing
 *      `grid[nrow][ncol] = 0` (or `2`).
 *    - Better when: Mutating the input grid is allowed and you want to reduce
 *      auxiliary memory overhead.
 *    - Trade-off: Destroys the original input data.
 *
 * 2. Multi-Component Grid BFS (e.g., LeetCode 200: Number of Islands):
 *    - Loop over every cell `(r, c)` in the grid and start a BFS whenever
 *      `grid[r][c] == 1 && !vis[r][c]`.
 *    - Better when: You need to visit or count all disconnected `1`-regions.
 *
 * 3. Grid DFS (Recursive):
 *    - Recursively explores one direction until hitting a boundary or `0`.
 *    - Trade-off: Simpler code, but risks `StackOverflowError` on large grids
 *      (e.g., 1000 x 1000 snake path) and does NOT find shortest paths.
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(n * m)
 *   - Each of the `n * m` cells is enqueued and dequeued at most once.
 *   - For each dequeued cell, we check at most 4 constant-time neighbors:
 *     O(4 * n * m) = O(n * m).
 *   - Best Case: O(1) if `grid[0][0] == 0` (loop never executes).
 *   - Worst Case: O(n * m) when all cells in the grid are `1`.
 *
 * - Space Complexity: O(n * m)
 *   - `vis` matrix: O(n * m).
 *   - `q` (Queue): O(min(n, m)) for a single-source BFS wave on a grid
 *     (the diagonal frontier holds at most min(n, m) cells), or up to O(n * m)
 *     in multi-source BFS.
 *   - Overall Auxiliary Space: O(n * m) due to `vis[][]`.
 */
public class BFSGridMatrix {

    /**
     * Performs 4-directional Breadth-First Search on a 2D binary grid
     * starting from cell (0, 0).
     *
     * @param grid n x m binary matrix where 1 is walkable and 0 is blocked.
     */
    private static void bfs(int[][] grid) {
        // Dimensions of the grid: n rows, m columns.
        // Edge case note: Assumes n >= 1 and m >= 1 per standard constraints.
        int n = grid.length;
        int m = grid[0].length;

        // 2D visited matrix to ensure each cell is processed at most once.
        boolean[][] vis = new boolean[n][m];

        // FIFO Queue storing cell coordinates as 2-element arrays: {row, col}.
        Queue<int[]> q = new LinkedList<>();

        // Edge Case Check: Only start BFS if the starting cell (0, 0) is walkable (1).
        if (grid[0][0] == 1) {
            q.offer(new int[]{0, 0});
            vis[0][0] = true; // Mark visited immediately upon enqueuing
        }

        // Direction vectors for 4-directional movement:
        // Index 0: Up    (-1,  0)
        // Index 1: Right ( 0, +1)
        // Index 2: Down  (+1,  0)
        // Index 3: Left  ( 0, -1)
        int[] drow = {-1, 0, 1, 0};
        int[] dcol = {0, 1, 0, -1};

        // Process cells wave by wave until no reachable cells remain.
        while (!q.isEmpty()) {
            // Dequeue the front cell coordinates.
            int[] cell = q.poll();
            int row = cell[0];
            int col = cell[1];

            // Process the current cell (print its coordinates).
            System.out.println("Visited: (" + row + "," + col + ")");

            // Explore all 4 orthogonal neighbors of (row, col).
            for (int i = 0; i < 4; i++) {
                int nrow = row + drow[i];
                int ncol = col + dcol[i];

                // Validate the neighbor before enqueuing:
                // 1. nrow >= 0 && nrow < n : Within vertical grid bounds.
                // 2. ncol >= 0 && ncol < m : Within horizontal grid bounds.
                // 3. grid[nrow][ncol] == 1 : Cell is walkable (not blocked).
                // 4. !vis[nrow][ncol]      : Cell has not been visited yet.
                if (nrow >= 0 && nrow < n &&
                        ncol >= 0 && ncol < m &&
                        grid[nrow][ncol] == 1 &&
                        !vis[nrow][ncol]) {

                    vis[nrow][ncol] = true;        // Mark visited to prevent duplicates
                    q.offer(new int[]{nrow, ncol}); // Enqueue for the next BFS level
                }
            }
        }
    }

    public static void main(String[] args) {
        // 3x3 binary grid; note that (2, 0) is '1' but isolated from (0, 0).
        int[][] grid = {
                {1, 1, 0},
                {0, 1, 1},
                {1, 0, 1}
        };

        // Expected Output:
        // BFS (Grid Traversal):
        // Visited: (0,0)
        // Visited: (0,1)
        // Visited: (1,1)
        // Visited: (1,2)
        // Visited: (2,2)
        System.out.println("BFS (Grid Traversal):");
        bfs(grid);
    }
}