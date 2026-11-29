package strivers.graph.basics.bfs;

import java.util.*;

/**
 * ============================================================================
 * PROBLEM STATEMENT: BFS of Graph Using Adjacency Matrix
 * (GeeksforGeeks / Striver's A2Z DSA Sheet / Similar to LeetCode 547)
 * ============================================================================
 * Given an undirected (or directed) graph with `n` vertices (0-indexed, from
 * 0 to n - 1) represented as an `n x n` adjacency matrix `graph`, where:
 *   - `graph[u][v] == 1` indicates an edge between vertex `u` and vertex `v`.
 *   - `graph[u][v] == 0` indicates no edge between vertex `u` and vertex `v`.
 *
 * Perform a Breadth-First Search (BFS) traversal starting from vertex 0 and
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
 * MAIN APPROACH: Iterative Breadth-First Search on an Adjacency Matrix
 * ============================================================================
 * 1. What the Algorithm Does:
 *    BFS explores the graph level by level starting from vertex 0. For every
 *    dequeued vertex `node`, it scans the entire row `graph[node]` from
 *    column `0` to `n - 1` to find all unvisited neighbors and adds them to
 *    the queue.
 *
 * 2. Why This Approach Works:
 *    - A Queue (FIFO) ensures vertices at distance `d` from vertex 0 are
 *      processed before any vertex at distance `d + 1`.
 *    - Marking `vis[adj] = true` immediately when enqueuing prevents the same
 *      node from being added multiple times—critical in graphs with cycles
 *      (like the 4-node cycle in `main()`).
 *
 * 3. When to Use This Approach:
 *    - When the input is already given as an adjacency matrix (e.g., LeetCode
 *      547: Number of Provinces).
 *    - When the graph is dense (number of edges E is close to V^2).
 *    - When O(1) edge-existence lookup (`graph[u][v] == 1`) is needed.
 *
 * 4. Drawbacks / Limitations:
 *    - Always scans all `n` columns for every vertex, resulting in O(V^2)
 *      time even if the graph is sparse (very few edges).
 *    - The matrix itself requires O(V^2) space, which hits Memory Limit
 *      Exceeded (MLE) if V > 10^4.
 *    - Starting only from vertex 0 will miss vertices in disconnected
 *      components.
 *
 * ============================================================================
 * TRAVERSAL TREE & QUEUE DRY RUN (Note on Recursion / DP)
 * ============================================================================
 * Note: BFS is an ITERATIVE graph traversal algorithm, NOT a recursion or
 * Dynamic Programming (DP) problem. There is no recursion call stack or DP
 * memoization array. Below is the Level-by-Level BFS Traversal Tree, Queue
 * state trace, and final `vis[]` array for the example in `main()`.
 *
 * Example Graph (n = 4, Undirected Cycle / Diamond):
 *         0          <-- Level 0 (Start)
 *        / \
 *       1   2        <-- Level 1
 *        \ /
 *         3          <-- Level 2
 *
 * Adjacency Matrix:
 *       0  1  2  3
 *   0 [ 0, 1, 1, 0 ]  -> neighbors: 1, 2
 *   1 [ 1, 0, 0, 1 ]  -> neighbors: 0, 3
 *   2 [ 1, 0, 0, 1 ]  -> neighbors: 0, 3
 *   3 [ 0, 1, 1, 0 ]  -> neighbors: 1, 2
 *
 * Step-by-Step Queue & State Trace:
 * +------+--------+--------------------------+-----------------+--------------------+
 * | Step | Polled | Row Scan (graph[node][]) | Queue (Front->) | BFS Result List    |
 * +------+--------+--------------------------+-----------------+--------------------+
 * | Init |   -    | Start at 0               | [0]             | []                 |
 * |  1   |   0    | 1 (new), 2 (new)         | [1, 2]          | [0]                |
 * |  2   |   1    | 0 (vis), 3 (new)         | [2, 3]          | [0, 1]             |
 * |  3   |   2    | 0 (vis), 3 (already vis) | [3]             | [0, 1, 2]          |
 * |  4   |   3    | 1 (vis), 2 (vis)         | []              | [0, 1, 2, 3]       |
 * +------+--------+--------------------------+-----------------+--------------------+
 * Note at Step 3: Node 3 was already marked visited when discovered by Node 1
 * at Step 2, so Node 2 does NOT enqueue Node 3 a second time.
 *
 * Final `vis[]` Array State:
 *   Index:   0     1     2     3
 *   vis[]: [true, true, true, true]
 *
 * Final BFS Output: [0, 1, 2, 3]
 *
 * ============================================================================
 * ALTERNATIVE APPROACHES
 * ============================================================================
 * 1. BFS with Adjacency List:
 *    - Stores only existing edges in `List<List<Integer>>`.
 *    - Better when: The graph is sparse (E << V^2).
 *    - Trade-off: O(V + E) time and space instead of O(V^2), but edge lookup
 *      takes O(degree(u)) instead of O(1).
 *
 * 2. Multi-Component BFS (For Disconnected Graphs):
 *    - Wrap the BFS in `for (int i = 0; i < n; i++)` and start a BFS whenever
 *      `!vis[i]`.
 *    - Better when: You need to visit every vertex across all disconnected
 *      components (e.g., counting connected components / provinces).
 *
 * 3. Depth-First Search (DFS on Adjacency Matrix):
 *    - Recursively explores each unvisited neighbor before backtracking.
 *    - Trade-off: Same O(V^2) time, O(V) recursion stack space, but does not
 *      find shortest paths in unweighted graphs.
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(V^2)  (where V = n = graph.length)
 *   - Each vertex is enqueued and dequeued at most once (up to V iterations).
 *   - For each dequeued vertex, the inner loop checks all V columns of its
 *     row in the adjacency matrix: V * V = O(V^2).
 *   - Best Case: O(V) if vertex 0 is isolated (only row 0 is scanned).
 *   - Worst Case: O(V^2) when all V vertices are reachable from vertex 0.
 *
 * - Space Complexity: O(V) (Auxiliary Space, excluding input matrix)
 *   - `vis` array: O(V)
 *   - `q` (Queue): O(V) in the worst case (e.g., vertex 0 connects to all
 *     other V - 1 vertices).
 *   - `bfs` result list: O(V)
 *   - Note: The input `graph` matrix itself occupies O(V^2) space.
 */
public class BFSAdjMatrix {

    /**
     * Performs Breadth-First Search (BFS) on a graph represented by an
     * adjacency matrix, starting from vertex 0.
     *
     * @param graph n x n adjacency matrix where graph[u][v] == 1 means an edge exists.
     * @return      List of vertices in the order they were visited.
     */
    private static List<Integer> bfs(int[][] graph) {
        // Total number of vertices in the graph.
        // Edge case note: Assumes n >= 1 per standard constraints; if graph is empty
        // (n == 0), accessing vis[0] below would throw ArrayIndexOutOfBoundsException.
        int n = graph.length;

        // Tracks which vertices have already been discovered to prevent cycles
        // from causing infinite loops or duplicate entries in the queue.
        boolean[] vis = new boolean[n];

        // FIFO Queue to process vertices level by level.
        Queue<Integer> q = new LinkedList<>();

        // Stores the final BFS traversal order.
        List<Integer> bfs = new ArrayList<>();

        // Step 1: Start BFS from vertex 0.
        q.offer(0);

        // Mark vertex 0 as visited immediately upon enqueuing so no neighbor
        // can enqueue it again.
        vis[0] = true;

        // Step 2: Continue exploring until all reachable vertices are processed.
        while (!q.isEmpty()) {
            // Dequeue the front vertex in the current level.
            int node = q.poll();

            // Add the dequeued vertex to the traversal result.
            bfs.add(node);

            // Step 3: Scan the entire row `graph[node]` to check all possible neighbors (0 to n - 1).
            for (int adj = 0; adj < n; adj++) {
                // Check two conditions:
                // 1. `graph[node][adj] == 1`: An edge exists between `node` and `adj`.
                // 2. `!vis[adj]`: `adj` has not been discovered yet.
                if (graph[node][adj] == 1 && !vis[adj]) {
                    vis[adj] = true; // Mark visited before enqueuing to avoid duplicates
                    q.offer(adj);    // Enqueue for processing in the next level
                }
            }
        }

        // Return the completed BFS traversal list.
        return bfs;
    }

    public static void main(String[] args) {
        // 4-vertex undirected cycle graph: 0-1, 0-2, 1-3, 2-3
        int[][] graph = {
                {0, 1, 1, 0},
                {1, 0, 0, 1},
                {1, 0, 0, 1},
                {0, 1, 1, 0}
        };

        // Expected Output: BFS (Adjacency Matrix): [0, 1, 2, 3]
        System.out.println("BFS (Adjacency Matrix): " + bfs(graph));
    }
}