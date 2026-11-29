package strivers.graph.basics.dfs;

import java.util.*;

/**
 * ============================================================================
 * PROBLEM STATEMENT: DFS of Graph Using Adjacency Matrix
 * (GeeksforGeeks / Striver's A2Z DSA Sheet / Foundation for LeetCode 547:
 *  Number of Provinces)
 * ============================================================================
 * Given an undirected (or directed) graph with `n` vertices (0-indexed, from
 * 0 to n - 1) represented as an `n x n` adjacency matrix `graph`, where:
 *   - `graph[u][v] == 1` indicates an edge between vertex `u` and vertex `v`.
 *   - `graph[u][v] == 0` indicates no edge between vertex `u` and vertex `v`.
 *
 * Perform a Depth-First Search (DFS) traversal starting from vertex 0 and
 * return a list containing the vertices in the order they are visited.
 *
 * ----------------------------------------------------------------------------
 * CONSTRAINTS:
 * ----------------------------------------------------------------------------
 * - 1 <= n <= 10^3  (Number of vertices; matrix size is n x n)
 * - graph.length == n and graph[i].length == n
 * - graph[i][j] is either 0 or 1
 * - graph[i][i] == 0 (no self-loops, though `vis[]` safely handles them if present)
 * - Assumes the graph is connected (or only the component reachable from node 0
 *   is required).
 *
 * ============================================================================
 * MAIN APPROACH: Recursive Depth-First Search on an Adjacency Matrix
 * ============================================================================
 * 1. What the Algorithm Does:
 *    DFS explores as deep as possible along each branch before backtracking.
 *    Starting from vertex 0, it marks `node` as visited, adds it to the result,
 *    and scans the entire row `graph[node]` from column `0` to `n - 1`. Upon
 *    finding the first unvisited neighbor (`graph[node][adj] == 1 && !vis[adj]`),
 *    it immediately recurses into `adj`.
 *
 * 2. Why This Approach Works:
 *    - The JVM Call Stack remembers the current row-scan index (`adj`) for
 *      each paused vertex, allowing the algorithm to resume checking remaining
 *      neighbors after backtracking.
 *    - The `vis[]` boolean array guarantees every vertex is visited at most
 *      once, preventing infinite recursion in graphs with cycles (such as the
 *      4-node cycle in `main()`).
 *
 * 3. When to Use This Approach:
 *    - When the input is already provided as an adjacency matrix (e.g.,
 *      LeetCode 547: Number of Provinces).
 *    - When the graph is dense (number of edges E is close to V^2).
 *    - When O(1) edge-existence lookup (`graph[u][v] == 1`) is required.
 *
 * 4. Drawbacks / Limitations:
 *    - Scans all `n` columns for every visited vertex, resulting in O(V^2)
 *      time even if the graph is sparse (very few edges).
 *    - The input matrix requires O(V^2) space, which is impractical for
 *      V > 10^4.
 *    - Risk of `StackOverflowError` on very deep graphs due to recursion.
 *    - Starting only from vertex 0 will miss vertices in disconnected
 *      components.
 *
 * ============================================================================
 * RECURSION CALL STACK TREE & STATE TRACE
 * ============================================================================
 * Note: DFS is a RECURSIVE graph traversal (not a Dynamic Programming problem,
 * so there is no DP memoization array—instead, `vis[]` acts as the state array
 * tracking visited vertices).
 *
 * Example Graph (n = 4, Undirected Cycle / Diamond):
 *         0
 *        / \
 *       1   2
 *        \ /
 *         3
 *
 * Adjacency Matrix:
 *       0  1  2  3
 *   0 [ 0, 1, 1, 0 ]  -> neighbors: 1, 2
 *   1 [ 1, 0, 0, 1 ]  -> neighbors: 0, 3
 *   2 [ 1, 0, 0, 1 ]  -> neighbors: 0, 3
 *   3 [ 0, 1, 1, 0 ]  -> neighbors: 1, 2
 *
 * Recursion Call Tree (with execution order):
 *
 *   dfs(0)  [vis[0]=T, dfs=[0]]
 *    |
 *    +-- adj=1 (edge=1, unvisited) --> dfs(1)  [vis[1]=T, dfs=[0, 1]]
 *    |                                  |
 *    |                                  +-- adj=0 (edge=1, visited -> skip)
 *    |                                  +-- adj=3 (edge=1, unvisited) --> dfs(3)  [vis[3]=T, dfs=[0, 1, 3]]
 *    |                                                                     |
 *    |                                                                     +-- adj=1 (edge=1, visited -> skip)
 *    |                                                                     +-- adj=2 (edge=1, unvisited) --> dfs(2)  [vis[2]=T, dfs=[0, 1, 3, 2]]
 *    |                                                                                                        |
 *    |                                                                                                        +-- adj=0 (edge=1, visited -> skip)
 *    |                                                                                                        +-- adj=3 (edge=1, visited -> skip)
 *    |                                                                                                        +-- return to dfs(3)
 *    |                                                                     +-- return to dfs(1)
 *    |                                  +-- return to dfs(0)
 *    |
 *    +-- adj=2 (edge=1, ALREADY visited via 0->1->3->2 -> skip!)
 *    +-- return to dfsOfGraph()
 *
 * Step-by-Step Call Stack Depth Trace:
 *   1. Push dfs(0) -> vis[0]=true, dfs=[0]
 *   2. Push dfs(1) -> vis[1]=true, dfs=[0, 1]
 *   3. Push dfs(3) -> vis[3]=true, dfs=[0, 1, 3]
 *   4. Push dfs(2) -> vis[2]=true, dfs=[0, 1, 3, 2]
 *   5. Pop  dfs(2) (no unvisited neighbors)
 *   6. Pop  dfs(3) (row scan complete)
 *   7. Pop  dfs(1) (row scan complete)
 *   8. Pop  dfs(0) (adj=2 already visited; row scan complete)
 *
 * Final `vis[]` Array State:
 *   Index:   0     1     2     3
 *   vis[]: [true, true, true, true]
 *
 * Final DFS Output: [0, 1, 3, 2]
 * (Compare with BFS on the same matrix, which outputs [0, 1, 2, 3].)
 *
 * ============================================================================
 * ALTERNATIVE APPROACHES
 * ============================================================================
 * 1. DFS with Adjacency List:
 *    - Stores only existing edges in `List<List<Integer>>`.
 *    - Better when: The graph is sparse (E << V^2).
 *    - Trade-off: O(V + E) time and space instead of O(V^2), but checking if a
 *      specific edge (u, v) exists takes O(degree(u)) instead of O(1).
 *
 * 2. Multi-Component DFS (e.g., LeetCode 547: Number of Provinces):
 *    - Wrap the call in `for (int i = 0; i < n; i++)` and invoke `dfs(i, ...)`
 *      whenever `!vis[i]`.
 *    - Better when: The graph may be disconnected and all components must be
 *      visited or counted.
 *
 * 3. Iterative DFS (Using an Explicit Stack / Deque):
 *    - Replaces recursion with an `ArrayDeque<Integer>`.
 *    - Better when: Preventing `StackOverflowError` on deep graphs is critical.
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(V^2)  (where V = n = graph.length)
 *   - `dfs()` is called at most once per vertex (up to V calls).
 *   - Inside each call, the `for` loop always iterates across all V columns
 *     of `graph[node]`: V * V = O(V^2).
 *   - Best Case: O(V) if vertex 0 is isolated (only row 0 is scanned).
 *   - Worst Case: O(V^2) when all V vertices are reachable from vertex 0.
 *
 * - Space Complexity: O(V) (Auxiliary Space, excluding input matrix)
 *   - `vis` array: O(V)
 *   - Recursion call stack: O(H), where H is the maximum depth of the DFS tree
 *     (worst case O(V) for a linear/cycle path like 0 -> 1 -> 3 -> 2).
 *   - `dfs` result list: O(V)
 *   - Note: The input `graph` matrix itself occupies O(V^2) space.
 */
public class DFSAdjMatrix {

    /**
     * Recursive helper method to perform Depth-First Search on an adjacency matrix.
     *
     * @param node  Current vertex being visited.
     * @param graph n x n adjacency matrix where graph[u][v] == 1 means an edge exists.
     * @param vis   Boolean array tracking visited vertices.
     * @param dfs   Result list storing vertices in DFS traversal order.
     */
    private static void dfs(int node, int[][] graph, boolean[] vis, List<Integer> dfs) {
        // Step 1: Mark the current vertex as visited immediately upon entering
        // to prevent cycles from causing infinite recursion.
        vis[node] = true;

        // Step 2: Record the vertex in the traversal result (pre-order).
        dfs.add(node);

        // Step 3: Scan the entire row `graph[node]` to check all possible neighbors (0 to n - 1).
        for (int adj = 0; adj < graph.length; adj++) {
            // Recurse only if:
            // 1. `graph[node][adj] == 1`: An edge exists between `node` and `adj`.
            // 2. `!vis[adj]`: `adj` has not been visited yet.
            if (graph[node][adj] == 1 && !vis[adj]) {
                dfs(adj, graph, vis, dfs);
            }
        }
        // Implicit Base Case: Once all columns `0..n-1` are checked, the method
        // returns (backtracks) to the caller.
    }

    /**
     * Initializes DFS structures and starts traversal from vertex 0.
     *
     * @param graph n x n adjacency matrix representation of the graph.
     * @return      List of vertices in DFS traversal order.
     */
    private static List<Integer> dfsOfGraph(int[][] graph) {
        // Total number of vertices in the graph.
        // Edge case note: Assumes n >= 1 per standard constraints; if graph is empty
        // (n == 0), calling dfs(0, ...) would throw ArrayIndexOutOfBoundsException.
        int n = graph.length;

        // Tracks visited vertices; all entries default to `false`.
        boolean[] vis = new boolean[n];

        // Stores the final DFS traversal order.
        List<Integer> dfs = new ArrayList<>();

        // Start recursive DFS from vertex 0.
        dfs(0, graph, vis, dfs);

        return dfs;
    }

    public static void main(String[] args) {
        // 4-vertex undirected cycle graph: 0-1, 0-2, 1-3, 2-3
        int[][] graph = {
                {0, 1, 1, 0},
                {1, 0, 0, 1},
                {1, 0, 0, 1},
                {0, 1, 1, 0}
        };

        // Expected Output: DFS (Adjacency Matrix): [0, 1, 3, 2]
        System.out.println("DFS (Adjacency Matrix): " + dfsOfGraph(graph));
    }
}