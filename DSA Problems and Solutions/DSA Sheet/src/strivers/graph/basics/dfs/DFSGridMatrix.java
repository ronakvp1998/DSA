package strivers.graph.basics.dfs;

/**
 * ============================================================================
 * PROBLEM STATEMENT: DFS Traversal on a 2D Grid Matrix
 * (Striver's A2Z DSA Sheet / Foundation for LeetCode 200: Number of Islands,
 *  LeetCode 733: Flood Fill, LeetCode 695: Max Area of Island)
 * ============================================================================
 * Given an `n x m` 2D binary matrix `grid` where:
 *   - `1` represents a walkable / valid cell (e.g., land or open path).
 *   - `0` represents a blocked / invalid cell (e.g., water or obstacle).
 *
 * Perform a 4-directional Depth-First Search (DFS) starting from the top-left
 * cell `(0, 0)` (if it is `1`) and print all reachable cells in DFS order.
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
 * MAIN APPROACH: Recursive 4-Directional DFS on an Implicit Graph (2D Grid)
 * ============================================================================
 * 1. What the Algorithm Does:
 *    Treats the 2D grid as an implicit graph where each cell `(row, col)` is a
 *    vertex and edges exist between orthogonally adjacent cells with value `1`.
 *    Starting from `(0, 0)`, it marks the cell visited, prints it, and
 *    recursively dives into the first valid unvisited neighbor (checking Up,
 *    Right, Down, Left in order) until hitting a dead end, then backtracks.
 *
 * 2. Why This Approach Works:
 *    - Direction vectors `drow` and `dcol` cleanly generate all 4 orthogonal
 *      neighbors without repetitive `if` statements.
 *    - The JVM Call Stack remembers the current cell and direction index `i`
 *      so execution resumes seamlessly after backtracking.
 *    - The 2D `vis[][]` boolean array guarantees each cell is visited at most
 *      once, preventing infinite recursion between adjacent cells.
 *
 * 3. When to Use This Approach:
 *    - Flood fill, counting islands, or computing the area/perimeter of
 *      connected components in a 2D grid.
 *    - Checking if a path exists between two cells when shortest path is NOT
 *      required.
 *    - Backtracking problems on grids (e.g., Word Search, Rat in a Maze).
 *
 * 4. Drawbacks / Limitations:
 *    - Risk of `StackOverflowError` on large grids (e.g., a 1000 x 1000 grid
 *      forming a snake path has recursion depth up to 10^6).
 *    - Does NOT guarantee the shortest path between two cells (use BFS).
 *    - Starting only from `(0, 0)` skips disconnected `1`-regions (e.g., cell
 *      `(2, 0)` in `main()` is `1` but unreachable from `(0, 0)`).
 *    - Minor overhead: `drow` and `dcol` arrays are re-allocated on every
 *      recursive call (in production/interviews, making them `static final`
 *      avoids repeated allocations).
 *
 * ============================================================================
 * RECURSION CALL STACK TREE & STATE TRACE
 * ============================================================================
 * Note: Grid DFS is a RECURSIVE graph traversal (not a Dynamic Programming
 * problem, so there is no DP memoization array—instead, `vis[][]` acts as the
 * state matrix tracking visited cells).
 *
 * Example Grid (3 x 3):
 *        Col 0  Col 1  Col 2
 * Row 0: [  1,     1,     0 ]
 * Row 1: [  0,     1,     1 ]
 * Row 2: [  1,     0,     1 ]   <-- Note: (2,0) is '1' but disconnected!
 *
 * Recursion Call Tree (Directions checked: Up, Right, Down, Left):
 *
 *   dfs(0,0)  [vis[0][0]=T, Print: (0,0)]
 *    |-- Up    (-1,0): out of bounds
 *    |-- Right (0,1) : valid & unvisited --> dfs(0,1)  [vis[0][1]=T, Print: (0,1)]
 *    |                                        |-- Up    (-1,1): out of bounds
 *    |                                        |-- Right (0,2) : grid==0 (blocked)
 *    |                                        |-- Down  (1,1) : valid & unvisited --> dfs(1,1)  [vis[1][1]=T, Print: (1,1)]
 *    |                                        |                                        |-- Up    (0,1): already visited
 *    |                                        |                                        |-- Right (1,2): valid & unvisited --> dfs(1,2)  [vis[1][2]=T, Print: (1,2)]
 *    |                                        |                                        |                                       |-- Up    (0,2): grid==0
 *    |                                        |                                        |                                       |-- Right (1,3): out of bounds
 *    |                                        |                                        |                                       |-- Down  (2,2): valid & unvisited --> dfs(2,2)  [vis[2][2]=T, Print: (2,2)]
 *    |                                        |                                        |                                       |                                       |-- Up    (1,2): already visited
 *    |                                        |                                        |                                       |                                       |-- Right (2,3): out of bounds
 *    |                                        |                                        |                                       |                                       |-- Down  (3,2): out of bounds
 *    |                                        |                                        |                                       |                                       |-- Left  (2,1): grid==0
 *    |                                        |                                        |                                       |                                       +-- return to dfs(1,2)
 *    |                                        |                                        |                                       |-- Left  (1,1): already visited
 *    |                                        |                                        |                                       +-- return to dfs(1,1)
 *    |                                        |                                        |-- Down  (2,1): grid==0
 *    |                                        |                                        |-- Left  (1,0): grid==0
 *    |                                        |                                        +-- return to dfs(0,1)
 *    |                                        |-- Left  (0,0): already visited
 *    |                                        +-- return to dfs(0,0)
 *    |-- Down  (1,0): grid==0 (blocked)
 *    |-- Left  (0,-1): out of bounds
 *    +-- return to dfsTraversal()
 *
 * Step-by-Step Call Stack Depth Trace:
 *   1. Push dfs(0,0) -> vis[0][0]=true, prints (0,0)
 *   2. Push dfs(0,1) -> vis[0][1]=true, prints (0,1)
 *   3. Push dfs(1,1) -> vis[1][1]=true, prints (1,1)
 *   4. Push dfs(1,2) -> vis[1][2]=true, prints (1,2)
 *   5. Push dfs(2,2) -> vis[2][2]=true, prints (2,2)
 *   6. Pop  dfs(2,2) (dead end)
 *   7. Pop  dfs(1,2) (all 4 directions checked)
 *   8. Pop  dfs(1,1) (all 4 directions checked)
 *   9. Pop  dfs(0,1) (all 4 directions checked)
 *  10. Pop  dfs(0,0) (all 4 directions checked -> done)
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
 *    - Mark visited cells directly in `grid[row][col] = 0` (or `2`) instead of
 *      allocating `vis[][]`.
 *    - Better when: Mutating the input grid is permitted and memory is tight.
 *    - Trade-off: Destroys the original input data.
 *
 * 2. Multi-Component Grid DFS (e.g., LeetCode 200: Number of Islands):
 *    - Iterate over every cell `(r, c)` in `dfsTraversal()` and call
 *      `dfs(r, c, grid, vis)` whenever `grid[r][c] == 1 && !vis[r][c]`.
 *    - Better when: You need to visit or count all disconnected `1`-regions.
 *
 * 3. Iterative DFS (Explicit Stack) or Grid BFS (Queue):
 *    - Replaces recursion with an explicit `ArrayDeque` (Stack or Queue).
 *    - Better when: The grid is large and recursion risks `StackOverflowError`,
 *      or when shortest-path distance is needed (BFS).
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(n * m)
 *   - Each of the `n * m` cells is visited at most once.
 *   - For each visited cell, we check 4 constant-time neighbors:
 *     O(4 * n * m) = O(n * m).
 *   - Best Case: O(1) if `grid[0][0] == 0` (DFS never starts).
 *   - Worst Case: O(n * m) when all cells in the grid are `1`.
 *
 * - Space Complexity: O(n * m)
 *   - `vis[][]` matrix: O(n * m).
 *   - Recursion call stack: O(n * m) in the worst case (when all cells are `1`
 *     and form a single long path).
 *   - Total Auxiliary Space: O(n * m).
 */
public class DFSGridMatrix {

    /**
     * Recursive helper method to perform 4-directional Depth-First Search
     * starting from cell (row, col).
     *
     * @param row  Current row index.
     * @param col  Current column index.
     * @param grid n x m binary matrix (1 = walkable, 0 = blocked).
     * @param vis  n x m boolean matrix tracking visited cells.
     */
    private static void dfs(int row, int col, int[][] grid, boolean[][] vis) {
        int n = grid.length;
        int m = grid[0].length;

        // Step 1: Mark the current cell as visited immediately upon entering
        // to prevent infinite recursion between adjacent cells.
        vis[row][col] = true;

        // Step 2: Process the current cell (pre-order traversal).
        System.out.println("Visited: (" + row + "," + col + ")");

        // Step 3: Direction vectors for 4-directional movement:
        // Index 0: Up    (-1,  0)
        // Index 1: Right ( 0, +1)
        // Index 2: Down  (+1,  0)
        // Index 3: Left  ( 0, -1)
        int[] drow = {-1, 0, 1, 0};
        int[] dcol = {0, 1, 0, -1};

        // Step 4: Explore all 4 orthogonal neighbors.
        for (int i = 0; i < 4; i++) {
            int nrow = row + drow[i];
            int ncol = col + dcol[i];

            // Validate neighbor before recursing:
            // 1. nrow >= 0 && nrow < n : Within vertical grid bounds.
            // 2. ncol >= 0 && ncol < m : Within horizontal grid bounds.
            // 3. grid[nrow][ncol] == 1 : Cell is walkable (not blocked).
            // 4. !vis[nrow][ncol]      : Cell has not been visited yet.
            if (nrow >= 0 && nrow < n &&
                    ncol >= 0 && ncol < m &&
                    grid[nrow][ncol] == 1 &&
                    !vis[nrow][ncol]) {

                dfs(nrow, ncol, grid, vis);
            }
        }
        // Implicit Base Case: Once all 4 directions are checked, the method
        // returns (backtracks) to the previous cell on the call stack.
    }

    /**
     * Initializes the visited matrix and starts DFS from top-left cell (0, 0).
     *
     * @param grid n x m binary matrix.
     */
    private static void dfsTraversal(int[][] grid) {
        // Edge case note: Assumes n >= 1 and m >= 1 per standard constraints.
        int n = grid.length;
        int m = grid[0].length;

        // Tracks visited cells; all entries default to `false`.
        boolean[][] vis = new boolean[n][m];

        // Edge Case Check: Only start DFS if the starting cell (0, 0) is walkable (1).
        if (grid[0][0] == 1) {
            dfs(0, 0, grid, vis);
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
        // DFS (Grid Traversal):
        // Visited: (0,0)
        // Visited: (0,1)
        // Visited: (1,1)
        // Visited: (1,2)
        // Visited: (2,2)
        System.out.println("DFS (Grid Traversal):");
        dfsTraversal(grid);
    }
}