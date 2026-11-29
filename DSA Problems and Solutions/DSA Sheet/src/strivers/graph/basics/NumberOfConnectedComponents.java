package strivers.graph.basics;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * LEETCODE 323: NUMBER OF CONNECTED COMPONENTS IN AN UNDIRECTED GRAPH
 * =================================================================================================
 *
 * 1. FORMAL PROBLEM STATEMENT:
 * ----------------------------
 * You have a graph of `n` nodes. You are given an integer `n` and an array `edges` where
 * `edges[i] = [a_i, b_i]` indicates that there is an undirected edge between `a_i` and `b_i`
 * in the graph.
 *
 * Return the number of connected components in the graph.
 *
 * INPUT / OUTPUT FORMAT:
 * ----------------------
 * - Input:  int n (number of nodes labeled 0 to n - 1), int[][] edges (undirected edge pairs).
 * - Output: int (total count of connected components).
 *
 * CONSTRAINTS:
 * ------------
 * - 1 <= n <= 2000 (Note: We also handle n == 0 safely in our code and test suite)
 * - 0 <= edges.length <= 5000
 * - edges[i].length == 2
 * - 0 <= a_i <= b_i < n
 * - a_i != b_i
 * - There are no repeated edges.
 *
 * EXAMPLES:
 * ---------
 * Example 1:
 *   Input:  n = 5, edges = [[0, 1], [1, 2], [3, 4]]
 *   Output: 2
 *   Visualization:
 *     0 --- 1 --- 2      3 --- 4
 *     (Component 1)     (Component 2)
 *
 * Example 2:
 *   Input:  n = 5, edges = [[0, 1], [1, 2], [2, 3], [3, 4]]
 *   Output: 1
 *   Visualization:
 *     0 --- 1 --- 2 --- 3 --- 4
 *     (Component 1)
 *
 * =================================================================================================
 * IMPLEMENTATION ROADMAP (NON-DP GRAPH PROBLEM):
 * -------------------------------------------------------------------------------------------------
 * - Phase 1 (Optimal):     Disjoint Set Union (Union-Find) -> O(V + E * α(V)) Time | O(V) Space
 * - Phase 2 (Brute Force): DFS & BFS WITHOUT Adjacency List -> O(V * E) Time       | O(V) Space
 * - Phase 3 (Alternative): DFS & BFS WITH Adjacency List    -> O(V + E) Time       | O(V + E) Space
 * =================================================================================================
 */
public class NumberOfConnectedComponents {

    // =============================================================================================
    // PHASE 1: OPTIMAL APPROACH — DISJOINT SET UNION (UNION-FIND)
    // =============================================================================================

    /**
     * PHASE 1: OPTIMAL APPROACH (Disjoint Set Union / Union-Find with Path Compression & Union by Rank)
     *
     * DETAILED INTUITION:
     * -------------------
     * Why is this optimal? Unlike DFS/BFS with an adjacency list (which requires O(V + E) heap space
     * to store the graph), Union-Find processes the `edges` array directly in a single pass.
     * 1. Start by assuming every node is its own isolated component (`components = n`).
     * 2. For every edge [u, v], find the root representatives of `u` and `v`.
     * 3. If they belong to different components (`rootU != rootV`), merge them using Union by Rank
     *    and decrement `components` by 1.
     * 4. Path compression flattens the tree during `find`, making subsequent lookups nearly O(1).
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * - Time Complexity:  O(V + E * α(V)), where V = n, E = edges.length, and α is the Inverse
     *                     Ackermann function (effectively constant, <= 4 for all practical inputs).
     * - Space Complexity: O(V) total.
     *     * Heap Space:            O(V) for the `parent` and `rank` arrays.
     *     * Auxiliary Stack Space: O(α(V)) ~ O(1) due to path compression recursion (or O(1) iteratively).
     */
    public int countComponentsOptimalUnionFind(int n, int[][] edges) {
        if (n <= 0) return 0;

        int[] parent = IntStream.range(0, n).toArray();
        int[] rank = new int[n];
        int components = n;

        for (int[] edge : edges) {
            if (union(edge[0], edge[1], parent, rank)) {
                components--;
            }
        }
        return components;
    }

    private int find(int node, int[] parent) {
        if (parent[node] != node) {
            parent[node] = find(parent[node], parent); // Path compression
        }
        return parent[node];
    }

    private boolean union(int u, int v, int[] parent, int[] rank) {
        int rootU = find(u, parent);
        int rootV = find(v, parent);
        if (rootU == rootV) return false;

        // Union by rank
        if (rank[rootU] < rank[rootV]) {
            parent[rootU] = rootV;
        } else if (rank[rootU] > rank[rootV]) {
            parent[rootV] = rootU;
        } else {
            parent[rootV] = rootU;
            rank[rootU]++;
        }
        return true;
    }

    // =============================================================================================
    // PHASE 2: BRUTE FORCE APPROACHES — DFS & BFS WITHOUT ADJACENCY LIST CREATION
    // =============================================================================================

    /**
     * PHASE 2A: BRUTE FORCE — DFS WITHOUT ADJACENCY LIST
     *
     * DETAILED INTUITION:
     * -------------------
     * Transition from Phase 1: If we want to use classic Depth-First Search (DFS) without allocating
     * O(V + E) memory for an adjacency list, we can scan the raw `edges` array at every node visit
     * to discover its neighbors.
     * 1. Maintain a `visited` boolean array of size `n`.
     * 2. Iterate through every node `0` to `n - 1`. If unvisited, increment `components` and launch DFS.
     * 3. Inside DFS for `curr`, loop through ALL edges in `edges[][]`. If an edge connects `curr` to
     *    an unvisited neighbor, mark it visited and recurse.
     *
     * Trade-off: Saves O(E) heap space by skipping the adjacency list, at the severe cost of scanning
     * all E edges for every single vertex (O(V * E) time).
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * - Time Complexity:  O(V * E), because DFS visits each of the V nodes once, and at each node
     *                     it scans all E edges to find adjacent neighbors.
     * - Space Complexity: O(V) total.
     *     * Heap Space:            O(V) for the `visited` array.
     *     * Auxiliary Stack Space: O(V) worst-case recursion depth (e.g., a straight line graph).
     */
    public int countComponentsDfsWithoutAdjList(int n, int[][] edges) {
        if (n <= 0) return 0;

        boolean[] visited = new boolean[n];
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                components++;
                dfsWithoutAdjList(i, edges, visited);
            }
        }
        return components;
    }

    private void dfsWithoutAdjList(int curr, int[][] edges, boolean[] visited) {
        visited[curr] = true;

        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];

            if (u == curr && !visited[v]) {
                dfsWithoutAdjList(v, edges, visited);
            } else if (v == curr && !visited[u]) {
                dfsWithoutAdjList(u, edges, visited);
            }
        }
    }

    /**
     * PHASE 2B: BRUTE FORCE — BFS WITHOUT ADJACENCY LIST
     *
     * DETAILED INTUITION:
     * -------------------
     * Transition from Phase 2A: To avoid recursion stack overflow risks on deep graphs (where V is large)
     * while still avoiding adjacency list creation, we replace the recursive DFS call stack with an
     * explicit FIFO Queue (`ArrayDeque`).
     * 1. For each unvisited node `i`, mark it visited, enqueue it, and increment `components`.
     * 2. While the queue is not empty, poll `curr` and scan the entire `edges[][]` array to find
     *    unvisited neighbors, marking them visited and adding them to the queue.
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * - Time Complexity:  O(V * E), as each of the V nodes is dequeued once and triggers a full
     *                     O(E) scan of the `edges` array.
     * - Space Complexity: O(V) total.
     *     * Heap Space:            O(V) for the `visited` array + O(V) for the BFS Queue.
     *     * Auxiliary Stack Space: O(1) (purely iterative).
     */
    public int countComponentsBfsWithoutAdjList(int n, int[][] edges) {
        if (n <= 0) return 0;

        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new ArrayDeque<>();
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                components++;
                visited[i] = true;
                queue.offer(i);

                while (!queue.isEmpty()) {
                    int curr = queue.poll();

                    for (int[] edge : edges) {
                        int u = edge[0];
                        int v = edge[1];

                        if (u == curr && !visited[v]) {
                            visited[v] = true;
                            queue.offer(v);
                        } else if (v == curr && !visited[u]) {
                            visited[u] = true;
                            queue.offer(u);
                        }
                    }
                }
            }
        }
        return components;
    }

    // =============================================================================================
    // PHASE 3: ALTERNATIVE APPROACHES — DFS & BFS WITH ADJACENCY LIST CREATION
    // =============================================================================================

    /**
     * PHASE 3A: ALTERNATIVE — DFS WITH ADJACENCY LIST
     *
     * DETAILED INTUITION:
     * -------------------
     * Transition from Phase 2A: The bottleneck in Phase 2 was scanning all E edges at every node.
     * By pre-processing `edges[][]` into an Adjacency List (`List<List<Integer>>`) in O(V + E) time,
     * each node can look up only its direct neighbors in O(degree(u)) time.
     * 1. Build the undirected adjacency list using Java 8 Streams for clean initialization.
     * 2. Iterate through nodes `0` to `n - 1`. For each unvisited node, increment `components` and
     *    recursively traverse its connected component via DFS.
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * - Time Complexity:  O(V + E). Building the adjacency list takes O(V + E). Each vertex is
     *                     visited once, and each undirected edge is traversed twice (once from each end).
     * - Space Complexity: O(V + E) total.
     *     * Heap Space:            O(V + E) for the adjacency list + O(V) for the `visited` array.
     *     * Auxiliary Stack Space: O(V) worst-case recursion stack depth.
     */
    public int countComponentsDfsWithAdjList(int n, int[][] edges) {
        if (n <= 0) return 0;

        List<List<Integer>> adjList = buildAdjacencyList(n, edges);
        boolean[] visited = new boolean[n];
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                components++;
                dfsWithAdjList(i, adjList, visited);
            }
        }
        return components;
    }

    private void dfsWithAdjList(int curr, List<List<Integer>> adjList, boolean[] visited) {
        visited[curr] = true;
        for (int neighbor : adjList.get(curr)) {
            if (!visited[neighbor]) {
                dfsWithAdjList(neighbor, adjList, visited);
            }
        }
    }

    /**
     * PHASE 3B: ALTERNATIVE — BFS WITH ADJACENCY LIST
     *
     * DETAILED INTUITION:
     * -------------------
     * Transition from Phase 3A: Combines the O(V + E) linear time complexity of the Adjacency List
     * with the iterative safety (O(1) call stack) of Breadth-First Search.
     * 1. Build the undirected adjacency list.
     * 2. For each unvisited node, increment `components`, mark visited, enqueue it, and iteratively
     *    explore all reachable neighbors level by level.
     *
     * COMPLEXITY ANALYSIS:
     * --------------------
     * - Time Complexity:  O(V + E). Adjacency list construction is O(V + E), and BFS visits each
     *                     node once and inspects each edge twice.
     * - Space Complexity: O(V + E) total.
     *     * Heap Space:            O(V + E) for the adjacency list + O(V) for `visited` + O(V) for Queue.
     *     * Auxiliary Stack Space: O(1) (purely iterative).
     */
    public int countComponentsBfsWithAdjList(int n, int[][] edges) {
        if (n <= 0) return 0;

        List<List<Integer>> adjList = buildAdjacencyList(n, edges);
        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new ArrayDeque<>();
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                components++;
                visited[i] = true;
                queue.offer(i);

                while (!queue.isEmpty()) {
                    int curr = queue.poll();
                    for (int neighbor : adjList.get(curr)) {
                        if (!visited[neighbor]) {
                            visited[neighbor] = true;
                            queue.offer(neighbor);
                        }
                    }
                }
            }
        }
        return components;
    }

    /**
     * Helper method to build an undirected adjacency list using Java 8 Stream API.
     */
    private List<List<Integer>> buildAdjacencyList(int n, int[][] edges) {
        List<List<Integer>> adjList = IntStream.range(0, n)
                .mapToObj(i -> new ArrayList<Integer>())
                .collect(Collectors.toList());

        for (int[] edge : edges) {
            adjList.get(edge[0]).add(edge[1]);
            adjList.get(edge[1]).add(edge[0]);
        }
        return adjList;
    }

    // =============================================================================================
    // 4. TESTING SUITE
    // =============================================================================================

    public static void main(String[] args) {
        NumberOfConnectedComponents solver = new NumberOfConnectedComponents();

        // Test Case Structure: { description, n, edges, expected }
        Object[][] testCases = {
                {"Example 1 (Two components)", 5, new int[][]{{0, 1}, {1, 2}, {3, 4}}, 2},
                {"Example 2 (Single connected chain)", 5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}, 1},
                {"Edge Case: Zero nodes", 0, new int[][]{}, 0},
                {"Edge Case: Single isolated node", 1, new int[][]{}, 1},
                {"Edge Case: All isolated nodes (no edges)", 4, new int[][]{}, 4},
                {"Graph with cycles", 6, new int[][]{{0, 1}, {1, 2}, {2, 0}, {3, 4}, {4, 5}, {5, 3}}, 2},
                {"Single component with isolated node", 4, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 2}
        };

        System.out.println("=========================================================================");
        System.out.println("Running LeetCode 323 Test Suite Across All 5 Implementations");
        System.out.println("=========================================================================");

        boolean allPassed = true;

        for (Object[] tc : testCases) {
            String desc = (String) tc[0];
            int n = (int) tc[1];
            int[][] edges = (int[][]) tc[2];
            int expected = (int) tc[3];

            int r1 = solver.countComponentsOptimalUnionFind(n, edges);
            int r2 = solver.countComponentsDfsWithoutAdjList(n, edges);
            int r3 = solver.countComponentsBfsWithoutAdjList(n, edges);
            int r4 = solver.countComponentsDfsWithAdjList(n, edges);
            int r5 = solver.countComponentsBfsWithAdjList(n, edges);

            boolean passed = IntStream.of(r1, r2, r3, r4, r5).allMatch(res -> res == expected);
            if (!passed) allPassed = false;

            System.out.printf("%-40s | Expected: %d | UF:%d DFS-NoAdj:%d BFS-NoAdj:%d DFS-Adj:%d BFS-Adj:%d | %s%n",
                    desc, expected, r1, r2, r3, r4, r5, passed ? "PASS" : "FAIL");
        }

        System.out.println("=========================================================================");
        System.out.println(allPassed ? "ALL TESTS PASSED!" : "SOME TESTS FAILED!");
    }
}

//
//import java.util.*;
//
///**
// * ============================================================================
// * PROBLEM STATEMENT: Connected Components in an Undirected Graph
// * (GeeksforGeeks / Striver's A2Z DSA Sheet / Similar to LeetCode 323:
// *  Number of Connected Components in an Undirected Graph)
// * ============================================================================
// * Given an undirected graph with `V` vertices (0-indexed, from 0 to V - 1)
// * represented by an adjacency list `adj`, find all connected components of
// * the graph and return them as a list of lists, where each inner list
// * contains the vertices belonging to one connected component.
// *
// * A connected component is a maximal subgraph in which every pair of vertices
// * is connected to each other by a path, and no vertex in the component is
// * connected to any vertex outside it.
// *
// * ----------------------------------------------------------------------------
// * CONSTRAINTS:
// * ----------------------------------------------------------------------------
// * - 1 <= V <= 10^5  (Number of vertices)
// * - 0 <= E <= 10^5  (Number of edges)
// * - 0 <= adj[i][j] < V
// * - Graph may be disconnected, contain cycles, or have isolated vertices
// *   (a single vertex with no edges forms its own connected component).
// *
// * ============================================================================
// * MAIN APPROACH: Multi-Component Recursive Depth-First Search (DFS)
// * ============================================================================
// * 1. What the Algorithm Does:
// *    Iterates through every vertex `i` from `0` to `V - 1`. Whenever an
// *    unvisited vertex is found, it starts a new DFS from `i` to discover
// *    all vertices reachable from `i`, collecting them into a single
// *    `component` list. Once that DFS finishes, the completed component is
// *    added to the `components` result list.
// *
// * 2. Why This Approach Works:
// *    - A single DFS from vertex `i` visits EVERY vertex in `i`'s connected
// *      component and marks them all `visited[node] = true`.
// *    - The outer `for` loop ensures that even if the graph is disconnected,
// *      every remaining unvisited component will eventually be discovered.
// *    - Each outer-loop trigger (`if (!visited[i])`) corresponds to exactly
// *      one distinct connected component.
// *
// * 3. When to Use This Approach:
// *    - Counting or listing all connected components in a static graph.
// *    - Checking if a graph is fully connected (`components.size() == 1`).
// *    - Grouping related entities (e.g., friend circles, network clusters).
// *
// * 4. Drawbacks / Limitations:
// *    - Risk of `StackOverflowError` on very deep components (e.g., a chain
// *      of 10^5 vertices) due to JVM recursion stack limits.
// *    - Not ideal for dynamic graphs where edges are added on the fly (use
// *      Disjoint Set Union / Union-Find instead).
// *
// * ============================================================================
// * RECURSION CALL STACK TREE & STATE TRACE
// * ============================================================================
// * Note: This is a RECURSIVE graph traversal problem (not a Dynamic Programming
// * problem, so there is no DP memoization array—instead, `visited[]` acts as
// * the state array tracking visited vertices across all components).
// *
// * Example Graph (V = 7, 3 Disconnected Components):
// *   Component 1:  0 --- 1
// *   Component 2:  2 --- 3
// *   Component 3:  4 --- 5 --- 6
// *
// * Adjacency List:
// *   0 -> [1]       1 -> [0]
// *   2 -> [3]       3 -> [2]
// *   4 -> [5]       5 -> [4, 6]     6 -> [5]
// *
// * Outer Loop & Recursion Call Trees:
// *
// * --- Outer Loop: i = 0 (!visited[0] is true) -> New Component ---
// *   dfs(0)  [visited[0]=T, component=[0]]
// *    +-- neighbor = 1 (unvisited) --> dfs(1)  [visited[1]=T, component=[0, 1]]
// *    |                                 +-- neighbor = 0 (visited -> skip)
// *    |                                 +-- return to dfs(0)
// *    +-- return -> components.add([0, 1])
// *
// * --- Outer Loop: i = 1 (visited[1] is true -> skip) ---
// *
// * --- Outer Loop: i = 2 (!visited[2] is true) -> New Component ---
// *   dfs(2)  [visited[2]=T, component=[2]]
// *    +-- neighbor = 3 (unvisited) --> dfs(3)  [visited[3]=T, component=[2, 3]]
// *    |                                 +-- neighbor = 2 (visited -> skip)
// *    |                                 +-- return to dfs(2)
// *    +-- return -> components.add([2, 3])
// *
// * --- Outer Loop: i = 3 (visited[3] is true -> skip) ---
// *
// * --- Outer Loop: i = 4 (!visited[4] is true) -> New Component ---
// *   dfs(4)  [visited[4]=T, component=[4]]
// *    +-- neighbor = 5 (unvisited) --> dfs(5)  [visited[5]=T, component=[4, 5]]
// *    |                                 |-- neighbor = 4 (visited -> skip)
// *    |                                 |-- neighbor = 6 (unvisited) --> dfs(6)  [visited[6]=T, component=[4, 5, 6]]
// *    |                                 |                                 +-- neighbor = 5 (visited -> skip)
// *    |                                 |                                 +-- return to dfs(5)
// *    |                                 +-- return to dfs(4)
// *    +-- return -> components.add([4, 5, 6])
// *
// * --- Outer Loop: i = 5, 6 (both already visited -> skip) ---
// *
// * Final `visited[]` Array State:
// *   Index:      0     1     2     3     4     5     6
// *   visited[]: [true, true, true, true, true, true, true]
// *
// * Final Output: [[0, 1], [2, 3], [4, 5, 6]]
// *
// * ============================================================================
// * ALTERNATIVE APPROACHES
// * ============================================================================
// * 1. Multi-Component BFS (Using a Queue):
// *    - Replace the recursive `dfs(...)` call with an iterative BFS using a Queue.
// *    - Better when: Components can be very deep and you want to avoid
// *      `StackOverflowError`.
// *    - Trade-off: Same O(V + E) time and O(V) space.
// *
// * 2. Disjoint Set Union (DSU / Union-Find with Path Compression & Union by Rank):
// *    - Union endpoints of every edge `(u, v)`, then group vertices by their
// *      ultimate parent (`find(i)`).
// *    - Better when: Edges arrive dynamically as a stream, or when you only
// *      need the *count* of connected components (LeetCode 323).
// *    - Trade-off: O(V + E * α(V)) time (nearly linear), O(V) space; slightly
// *      more code to group actual vertex lists than DFS/BFS.
// *
// * 3. Iterative DFS (Using an Explicit Stack):
// *    - Uses `ArrayDeque<Integer>` instead of recursion.
// *    - Better when: You want DFS behavior without recursion depth limits.
// *
// * ============================================================================
// * TIME & SPACE COMPLEXITY
// * ============================================================================
// * - Time Complexity: O(V + 2E) => O(V + E)
// *   - The outer `for` loop runs V times: O(V).
// *   - Because of `visited[]`, `dfs()` is called exactly once per vertex
// *     across the entire execution (NOT V times per vertex): O(V).
// *   - Across all `dfs()` calls combined, every undirected edge is inspected
// *     twice (once from each endpoint): O(2E).
// *   - Best & Worst Case: Always O(V + E), since every vertex and edge must
// *     be checked to find all components.
// *
// * - Space Complexity: O(V) (Auxiliary Space, excluding input & output)
// *   - `visited` array: O(V).
// *   - Recursion call stack: O(H), where H is the size of the largest
// *     component's DFS depth (worst case O(V) if all nodes form a single chain).
// *   - `components` output list: O(V) total elements stored across all inner lists.
// */
//public class ConnectedComponents {
//
//    /**
//     * Finds all connected components in an undirected graph.
//     *
//     * @param V   Total number of vertices (0 to V - 1).
//     * @param adj Adjacency list representation of the graph.
//     * @return    List of connected components, each represented as a List of vertices.
//     */
//    public static List<List<Integer>> connectedComponents(int V, List<List<Integer>> adj) {
//        // Tracks visited vertices across all components; defaults to `false`.
//        // Edge case: If V == 0, the loop doesn't run and an empty list is safely returned.
//        boolean[] visited = new boolean[V];
//
//        // Stores all discovered connected components.
//        List<List<Integer>> components = new ArrayList<>();
//
//        // Check every vertex to ensure disconnected components and isolated
//        // vertices (degree 0) are all discovered.
//        for (int i = 0; i < V; i++) {
//            // An unvisited vertex indicates the start of a brand-new component.
//            if (!visited[i]) {
//                List<Integer> component = new ArrayList<>();
//
//                // Traverse and collect all vertices reachable from vertex `i`.
//                dfs(i, adj, visited, component);
//
//                // Save the completed component to the final result.
//                components.add(component);
//            }
//        }
//        return components;
//    }
//
//    /**
//     * Recursive DFS helper that explores an entire connected component
//     * starting from `node`.
//     *
//     * @param node      Current vertex being visited.
//     * @param adj       Adjacency list of the graph.
//     * @param visited   Shared visited array across all components.
//     * @param component List collecting all vertices in the current component.
//     */
//    private static void dfs(int node, List<List<Integer>> adj,
//                            boolean[] visited, List<Integer> component) {
//
//        // Step 1: Mark current node visited immediately to prevent cycles
//        // from causing infinite recursion.
//        visited[node] = true;
//
//        // Step 2: Add current node to the active component list.
//        component.add(node);
//
//        // Step 3: Recursively visit all unvisited neighbors.
//        for (int neighbor : adj.get(node)) {
//            if (!visited[neighbor]) {
//                dfs(neighbor, adj, visited, component);
//            }
//        }
//        // Implicit Base Case: Returns when all neighbors of `node` are visited.
//    }
//
//    public static void main(String[] args) {
//        int V = 7;
//        List<List<Integer>> adj = new ArrayList<>();
//
//        // Initialize an empty neighbor list for each vertex (0 to V - 1).
//        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
//
//        // Component 1: 0 -- 1
//        adj.get(0).add(1);
//        adj.get(1).add(0);
//
//        // Component 2: 2 -- 3
//        adj.get(2).add(3);
//        adj.get(3).add(2);
//
//        // Component 3: 4 -- 5 -- 6
//        adj.get(4).add(5);
//        adj.get(5).add(4);
//        adj.get(5).add(6);
//        adj.get(6).add(5);
//
//        // Expected Output: [[0, 1], [2, 3], [4, 5, 6]]
//        System.out.println(connectedComponents(V, adj));
//    }
//
//    static class Solution {
//        public int countComponents(int n, int[][] edges) {
//            // 1. Build the undirected adjacency list
//            List<List<Integer>> adj = new ArrayList<>();
//            for (int i = 0; i < n; i++) {
//                adj.add(new ArrayList<>());
//            }
//            for (int[] edge : edges) {
//                adj.get(edge[0]).add(edge[1]);
//                adj.get(edge[1]).add(edge[0]);
//            }
//
//            // 2. Count connected components using your BFS logic
//            boolean[] vis = new boolean[n];
//            int count = 0;
//
//            for (int i = 0; i < n; i++) {
//                if (!vis[i]) {
//                    bfs(i, adj, vis);
//                    count++;
//                }
//            }
//            return count;
//        }
//
//        private void bfs(int start, List<List<Integer>> adj, boolean[] vis) {
//            Queue<Integer> queue = new LinkedList<>();
//            queue.offer(start);
//            vis[start] = true;
//
//            while (!queue.isEmpty()) {
//                int node = queue.poll();
//                for (int neighbor : adj.get(node)) {
//                    if (!vis[neighbor]) {
//                        vis[neighbor] = true;
//                        queue.offer(neighbor);
//                    }
//                }
//            }
//        }
//    }
//
//    static class Solution2 {
//        public int countComponents(int n, int[][] edges) {
//            boolean[] vis = new boolean[n];
//            int count = 0;
//
//            for (int i = 0; i < n; i++) {
//                if (!vis[i]) {
//                    bfs(i, edges, vis);
//                    count++;
//                }
//            }
//            return count;
//        }
//
//        private void bfs(int start, int[][] edges, boolean[] vis) {
//            Queue<Integer> queue = new LinkedList<>();
//            queue.offer(start);
//            vis[start] = true;
//
//            while (!queue.isEmpty()) {
//                int node = queue.poll();
//                for (int[] edge : edges) {
//                    if (edge[0] == node && !vis[edge[1]]) {
//                        vis[edge[1]] = true;
//                        queue.offer(edge[1]);
//                    } else if (edge[1] == node && !vis[edge[0]]) {
//                        vis[edge[0]] = true;
//                        queue.offer(edge[0]);
//                    }
//                }
//            }
//        }
//    }
//}

