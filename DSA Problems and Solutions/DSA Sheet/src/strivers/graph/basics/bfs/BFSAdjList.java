package strivers.graph.basics.bfs;

import java.util.*;

/**
 * ============================================================================
 * PROBLEM STATEMENT: BFS of Graph (GeeksforGeeks / Striver's A2Z DSA Sheet)
 * ============================================================================
 * Given a connected undirected graph represented by an adjacency list `adj`
 * with `V` vertices (0-indexed, from 0 to V - 1), perform a Breadth-First
 * Search (BFS) traversal starting from vertex 0 and return a list containing
 * the BFS traversal of the graph.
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
 * MAIN APPROACH: Iterative Breadth-First Search (Using a Queue)
 * ============================================================================
 * 1. What the Algorithm Does:
 *    BFS explores a graph level by level. Starting from the source node (0),
 *    it visits all immediate neighbors (distance 1) before moving on to
 *    neighbors of those neighbors (distance 2), and so on.
 *
 * 2. Why This Approach Works:
 *    - A Queue follows FIFO (First-In, First-Out) order. Nodes discovered
 *      earlier are processed before nodes discovered later, naturally
 *      enforcing level-order traversal.
 *    - A `vis` (visited) boolean array ensures each node is enqueued and
 *      processed at most once, preventing infinite loops in graphs with cycles.
 *
 * 3. When to Use BFS:
 *    - Finding the shortest path in an unweighted graph.
 *    - Level-order traversal (trees/graphs).
 *    - Finding all nodes within a given distance `k` from a source.
 *    - Checking bipartiteness or finding connected components.
 *
 * 4. Drawbacks / Limitations:
 *    - Higher memory usage than DFS on wide/dense graphs because the queue
 *      can hold an entire level of nodes at once (up to O(V) space).
 *    - Starting only from node `0` will NOT visit nodes in disconnected
 *      components (see Alternative Approaches below).
 *
 * ============================================================================
 * TRAVERSAL TREE & QUEUE DRY RUN (Note on Recursion / DP)
 * ============================================================================
 * Note: BFS is an ITERATIVE graph traversal algorithm, NOT a recursion or
 * Dynamic Programming (DP) problem. Therefore, there is no recursion call
 * stack or DP memoization array. Instead, below is the Level-by-Level BFS
 * Traversal Tree, Queue state trace, and final `vis[]` array for the example
 * in `main()`.
 *
 * Example Graph (V = 5):
 *         0          <-- Level 0 (Start)
 *        / \
 *       1   2        <-- Level 1
 *      /     \
 *     3       4      <-- Level 2
 *
 * Adjacency List:
 *   0 -> [1, 2]
 *   1 -> [0, 3]
 *   2 -> [0, 4]
 *   3 -> [1]
 *   4 -> [2]
 *
 * Step-by-Step Queue & State Trace:
 * +------+--------+-------------------+-----------------+------------------------+
 * | Step | Polled | Neighbors Checked | Queue (Front->) | BFS Result List        |
 * +------+--------+-------------------+-----------------+------------------------+
 * | Init |   -    | Start at 0        | [0]             | []                     |
 * |  1   |   0    | 1 (new), 2 (new)  | [1, 2]          | [0]                    |
 * |  2   |   1    | 0 (vis), 3 (new)  | [2, 3]          | [0, 1]                 |
 * |  3   |   2    | 0 (vis), 4 (new)  | [3, 4]          | [0, 1, 2]              |
 * |  4   |   3    | 1 (vis)           | [4]             | [0, 1, 2, 3]           |
 * |  5   |   4    | 2 (vis)           | []              | [0, 1, 2, 3, 4]        |
 * +------+--------+-------------------+-----------------+------------------------+
 *
 * Final `vis[]` Array State:
 *   Index:   0     1     2     3     4
 *   vis[]: [true, true, true, true, true]
 *
 * Final BFS Output: [0, 1, 2, 3, 4]
 *
 * ============================================================================
 * ALTERNATIVE APPROACHES
 * ============================================================================
 * 1. Multi-Component BFS (For Disconnected Graphs):
 *    - Wrap the BFS logic inside a loop `for (int i = 0; i < V; i++)` and
 *      trigger BFS whenever `!vis[i]`.
 *    - Better when: The graph has multiple disconnected components and all
 *      vertices must be visited.
 *
 * 2. Depth-First Search (DFS - Recursive or Stack-based):
 *    - Explores as far as possible along each branch before backtracking.
 *    - Better when: Memory is constrained on wide graphs, or when solving
 *      path-finding, cycle detection, or topological sort problems.
 *    - Trade-off: Does NOT guarantee the shortest path in unweighted graphs.
 *
 * 3. BFS with Adjacency Matrix:
 *    - Stores edges in a `V x V` 2D array instead of `List<List<Integer>>`.
 *    - Trade-off: O(V^2) time and space, which is worse for sparse graphs
 *      but offers O(1) edge lookup.
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * - Time Complexity: O(V + 2E) => O(V + E)
 *   - Every vertex is enqueued and dequeued at most once: O(V).
 *   - For each vertex, we iterate over all its adjacent edges. In an
 *     undirected graph, the sum of degrees of all vertices is 2E: O(2E).
 *   - Best Case: O(1) if vertex 0 is isolated (no edges).
 *   - Worst Case: O(V + E) when all vertices and edges are reachable from 0.
 *
 * - Space Complexity: O(V)
 *   - `vis` array: O(V)
 *   - `q` (Queue): O(V) in the worst case (e.g., a star graph where node 0
 *     connects to all V - 1 other nodes).
 *   - `bfs` result list: O(V) (auxiliary output space).
 *   - Total Auxiliary Space: O(V) (excluding the input adjacency list).
 */
public class BFSAdjList {

    /**
     * Performs Breadth-First Search (BFS) starting from vertex 0.
     *
     * @param V   Total number of vertices in the graph (0 to V - 1).
     * @param adj Adjacency list representation of the graph.
     * @return    List of vertices in the order they were visited.
     */
    private static List<Integer> bfs(int V, List<List<Integer>> adj) {
        // Tracks visited vertices to avoid reprocessing nodes and infinite loops in cycles.
        // Edge case note: Assumes V >= 1 per standard constraints; if V == 0, accessing vis[0]
        // would throw ArrayIndexOutOfBoundsException.
        boolean[] vis = new boolean[V];

        // FIFO Queue to maintain the frontier of nodes to explore level by level.
        Queue<Integer> q = new LinkedList<>();

        // Stores the final BFS traversal order.
        List<Integer> bfs = new ArrayList<>();

        // Step 1: Seed the traversal with the starting node (vertex 0).
        q.offer(0);

        // Mark vertex 0 as visited IMMEDIATELY upon enqueuing (not upon polling)
        // to prevent duplicate insertions into the queue.
        vis[0] = true;

        // Step 2: Process nodes until all reachable vertices have been explored.
        while (!q.isEmpty()) {
            // Dequeue the front node (earliest discovered node in the current level).
            int node = q.poll();

            // Record the node in the traversal result.
            bfs.add(node);

            // Step 3: Explore all direct neighbors of the current node.
            for (int neigh : adj.get(node)) {
                // Only enqueue neighbors that have not been visited yet.
                // This handles cycles and avoids redundant work.
                if (!vis[neigh]) {
                    vis[neigh] = true; // Mark visited before enqueuing to avoid duplicates
                    q.offer(neigh);    // Add to the back of the queue for the next level
                }
            }
        }

        // Return the completed level-order traversal.
        return bfs;
    }

    public static void main(String[] args) {
        int V = 5;
        List<List<Integer>> adj = new ArrayList<>();

        // Initialize an empty adjacency list for each vertex (0 to V - 1).
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
        }

        // Construct an undirected graph:
        // For every edge (u, v), add v to u's list and u to v's list.
        adj.get(0).add(1);
        adj.get(1).add(0);

        adj.get(0).add(2);
        adj.get(2).add(0);

        adj.get(1).add(3);
        adj.get(3).add(1);

        adj.get(2).add(4);
        adj.get(4).add(2);

        // Expected Output: BFS (Adjacency List): [0, 1, 2, 3, 4]
        System.out.println("BFS (Adjacency List): " + bfs(V, adj));
    }
}