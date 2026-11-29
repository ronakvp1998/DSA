package strivers.graph.basics.dfs;

import java.util.*;

/**
 * ============================================================================
 * PROBLEM STATEMENT: DFS of Graph (GeeksforGeeks / Striver's A2Z DSA Sheet)
 * ============================================================================
 * Given a connected undirected graph represented by an adjacency list `adj`
 * with `V` vertices (0-indexed, from 0 to V - 1), perform a Depth-First
 * Search (DFS) traversal starting from vertex 0 and return a list containing
 * the DFS traversal of the graph.
 *
 * Note: Traverse neighbors in the exact order they appear in the adjacency list.
 *
 * ----------------------------------------------------------------------------
 * CONSTRAINTS:
 * ----------------------------------------------------------------------------
 * - 1 <= V <= 10^4  (Number of vertices)
 * - 0 <= E <= 10^4  (Number of edges)
 * - 0 <= adj[i][j] < V
 * - Graph may contain cycles.
 * - Assumes the graph is connected (or only the component reachable from node 0
 *   is required).
 *
 * ============================================================================
 * MAIN APPROACH: Recursive Depth-First Search (DFS)
 * ============================================================================
 * 1. What the Algorithm Does:
 *    DFS explores a graph by going as deep as possible along each branch
 *    before backtracking. Starting at vertex 0, it marks the node visited,
 *    records it, and recursively dives into its first unvisited neighbor.
 *    When a node has no unvisited neighbors left, the call returns
 *    (backtracks) to the previous node to explore its remaining neighbors.
 *
 * 2. Why This Approach Works:
 *    - The JVM Call Stack naturally acts as a LIFO (Last-In, First-Out) stack,
 *      remembering the exact path taken so the algorithm can backtrack cleanly.
 *    - The `vis[]` boolean array guarantees every vertex is visited at most
 *      once, preventing infinite recursion in graphs with cycles.
 *
 * 3. When to Use DFS:
 *    - Detecting cycles in directed or undirected graphs.
 *    - Topological sorting (DAGs) and finding Strongly Connected Components.
 *    - Path-finding / backtracking problems (e.g., all paths from source to target).
 *    - Exploring connected components when shortest path is NOT required.
 *
 * 4. Drawbacks / Limitations:
 *    - Does NOT guarantee the shortest path in an unweighted graph (use BFS).
 *    - Risk of `StackOverflowError` on very deep graphs (e.g., a skewed
 *      chain of 10^5 nodes) due to JVM recursion stack limits.
 *    - Starting only from node `0` misses vertices in disconnected components.
 *
 * ============================================================================
 * RECURSION CALL STACK TREE & STATE TRACE
 * ============================================================================
 * Note: DFS is a RECURSIVE graph traversal (not a Dynamic Programming problem,
 * so there is no DP memoization array—instead, `vis[]` acts as the state array
 * tracking visited vertices).
 *
 * Example Graph (V = 5):
 *         0
 *        / \
 *       1   2
 *      /     \
 *     3       4
 *
 * Adjacency List:
 *   0 -> [1, 2]
 *   1 -> [0, 3]
 *   2 -> [0, 4]
 *   3 -> [1]
 *   4 -> [2]
 *
 * Recursion Call Tree (with execution order):
 *
 *   dfs(0)  [vis[0]=T, dfs=[0]]
 *    |
 *    +-- neigh = 1 (unvisited) --> dfs(1)  [vis[1]=T, dfs=[0, 1]]
 *    |                              |
 *    |                              +-- neigh = 0 (already visited -> skip)
 *    |                              |
 *    |                              +-- neigh = 3 (unvisited) --> dfs(3)  [vis[3]=T, dfs=[0, 1, 3]]
 *    |                                                             |
 *    |                                                             +-- neigh = 1 (already visited -> skip)
 *    |                                                             +-- return to dfs(1)
 *    |                              +-- return to dfs(0)
 *    |
 *    +-- neigh = 2 (unvisited) --> dfs(2)  [vis[2]=T, dfs=[0, 1, 3, 2]]
 *                                   |
 *                                   +-- neigh = 0 (already visited -> skip)
 *                                   |
 *                                   +-- neigh = 4 (unvisited) --> dfs(4)  [vis[4]=T, dfs=[0, 1, 3, 2, 4]]
 *                                                                  |
 *                                                                  +-- neigh = 2 (already visited -> skip)
 *                                                                  +-- return to dfs(2)
 *                                   +-- return to dfs(0)
 *    +-- return to dfsOfGraph()
 *
 * Step-by-Step Call Stack Depth Trace:
 *   1. Push dfs(0) -> vis[0]=true, dfs=[0]
 *   2. Push dfs(1) -> vis[1]=true, dfs=[0, 1]
 *   3. Push dfs(3) -> vis[3]=true, dfs=[0, 1, 3]
 *   4. Pop  dfs(3) (no unvisited neighbors)
 *   5. Pop  dfs(1) (no more neighbors)
 *   6. Push dfs(2) -> vis[2]=true, dfs=[0, 1, 3, 2]
 *   7. Push dfs(4) -> vis[4]=true, dfs=[0, 1, 3, 2, 4]
 *   8. Pop  dfs(4) (no unvisited neighbors)
 *   9. Pop  dfs(2) (no more neighbors)
 *  10. Pop  dfs(0) (done)
 *
 * Final `vis[]` Array State:
 *   Index:   0     1     2     3     4
 *   vis[]: [true, true, true, true, true]
 *
 * Final DFS Output: [0, 1, 3, 2, 4]
 *
 * ============================================================================
 * ALTERNATIVE APPROACHES
 * ============================================================================
 * 1. Iterative DFS (Using an Explicit Stack / Deque):
 *    - Push start node onto an `ArrayDeque`, pop it, and push unvisited
 *      neighbors (in reverse order if you want the exact same order as recursive DFS).
 *    - Better when: The graph is very deep (V >= 10^4) and recursion risks
 *      `StackOverflowError`.
 *    - Trade-off: Slightly more verbose code, same O(V + E) time and O(V) space.
 *
 * 2. Multi-Component DFS (For Disconnected Graphs):
 *    - Loop `for (int i = 0; i < V; i++)` in `dfsOfGraph` and call
 *      `dfs(i, adj, vis, dfs)` whenever `!vis[i]`.
 *    - Better when: The graph has multiple disconnected components.
 *
 * 3. Breadth-First Search (BFS):
 *    - Uses a Queue to traverse level by level.
 *    - Better when: You need the shortest path in an unweighted graph.
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(V + 2E) => O(V + E)
 *   - `dfs()` is called at most once per vertex: O(V).
 *   - Across all calls, the `for` loop iterates over every edge twice in an
 *     undirected graph (once from each endpoint): O(2E).
 *   - Best Case: O(1) if vertex 0 is isolated (no edges).
 *   - Worst Case: O(V + E) when all vertices and edges are reachable from 0.
 *
 * - Space Complexity: O(V)
 *   - `vis` array: O(V)
 *   - Recursion call stack: O(H) where H is the maximum depth of the DFS tree.
 *     - Best Case (balanced/star graph): O(1) or O(log V) stack depth.
 *     - Worst Case (skewed/line graph): O(V) stack depth.
 *   - `dfs` result list: O(V) (auxiliary output space).
 *   - Total Auxiliary Space: O(V) (excluding the input adjacency list).
 */
public class DFSAdjList {

    /**
     * Recursive helper method to perform Depth-First Search from `node`.
     *
     * @param node Current vertex being visited.
     * @param adj  Adjacency list of the graph.
     * @param vis  Boolean array tracking visited vertices.
     * @param dfs  Result list storing vertices in DFS traversal order.
     */
    private static void dfs(int node, List<List<Integer>> adj, boolean[] vis, List<Integer> dfs) {
        // Step 1: Mark the current node as visited immediately upon entering
        // so recursive calls down the branch cannot revisit it (prevents cycles).
        vis[node] = true;

        // Step 2: Record the current node in the traversal result (pre-order).
        dfs.add(node);

        // Step 3: Explore all adjacent neighbors of `node` in adjacency list order.
        for (int neigh : adj.get(node)) {
            // Only recurse if the neighbor has not been visited yet.
            if (!vis[neigh]) {
                dfs(neigh, adj, vis, dfs);
            }
        }
        // Implicit Base Case: When all neighbors are already visited (or `adj.get(node)`
        // is empty), the loop ends and the function returns (backtracks) to its caller.
    }

    /**
     * Initializes DFS structures and starts traversal from vertex 0.
     *
     * @param V   Total number of vertices (0 to V - 1).
     * @param adj Adjacency list representation of the graph.
     * @return    List of vertices in DFS traversal order.
     */
    private static List<Integer> dfsOfGraph(int V, List<List<Integer>> adj) {
        // Tracks visited vertices; all entries default to `false`.
        // Edge case note: Assumes V >= 1 per standard constraints; if V == 0,
        // calling dfs(0, ...) would throw ArrayIndexOutOfBoundsException.
        boolean[] vis = new boolean[V];

        // Stores the final DFS traversal order.
        List<Integer> dfs = new ArrayList<>();

        // Start recursive DFS from vertex 0.
        dfs(0, adj, vis, dfs);

        return dfs;
    }

    public static void main(String[] args) {
        int V = 5;
        List<List<Integer>> adj = new ArrayList<>();

        // Initialize an empty neighbor list for each vertex (0 to V - 1).
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
        }

        // Construct an undirected graph:
        // Edges: (0-1), (0-2), (1-3), (2-4)
        adj.get(0).add(1);
        adj.get(1).add(0);

        adj.get(0).add(2);
        adj.get(2).add(0);

        adj.get(1).add(3);
        adj.get(3).add(1);

        adj.get(2).add(4);
        adj.get(4).add(2);

        // Expected Output: DFS (Adjacency List): [0, 1, 3, 2, 4]
        System.out.println("DFS (Adjacency List): " + dfsOfGraph(V, adj));
    }
}