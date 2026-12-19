package strivers.graph.basics;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * ============================================================================
 * PROBLEM STATEMENT: Graph Representation in Java
 * (Striver's A2Z DSA Sheet / GeeksforGeeks: Print Adjacency List)
 * ============================================================================
 * Given `n` vertices (1-indexed, from 1 to n) and `m` edges, read the graph
 * from standard input and represent it using three foundational structures:
 *   1. Adjacency Matrix (Undirected Graph)
 *   2. Adjacency List (Directed Graph)
 *   3. Adjacency List (Undirected Graph)
 *
 * Input Format:
 *   First line:  Choice (1, 2, or 3)
 *   Second line: n m (number of nodes and edges)
 *   Next m lines: u v (an edge between u and v)
 *
 * ----------------------------------------------------------------------------
 * CONSTRAINTS:
 * ----------------------------------------------------------------------------
 * - 1 <= n <= 10^3  (for Adjacency Matrix; up to 10^5 for Adjacency List)
 * - 0 <= m <= min(10^5, n * (n - 1) / 2) for simple undirected graphs
 * - 1 <= u, v <= n  (1-based node indexing)
 * - No parallel edges assumed for Adjacency Matrix (matrix overwrites `1`),
 *   though Adjacency List naturally supports parallel edges.
 * - Self-loops (u == v) are supported if entered.
 *
 * ============================================================================
 * BUG FIX NOTE (Scanner Buffering Issue)
 * ============================================================================
 * Original code created a `new Scanner(System.in)` inside `main()` AND another
 * `new Scanner(System.in)` inside each helper method. When input is pasted or
 * piped all at once, the first Scanner buffers the entire input stream, causing
 * the second Scanner to throw `NoSuchElementException`.
 *
 * Fix: Pass the single `Scanner sc` instance from `main()` into each helper
 * method so all reads share the same input buffer cleanly.
 *
 * ============================================================================
 * MAIN APPROACHES EXPLAINED
 * ============================================================================
 * 1. Adjacency Matrix (`int[n + 1][n + 1]`):
 *    - What it does: Uses a 2D grid where `adj[u][v] = 1` indicates an edge
 *      between `u` and `v`, and `0` indicates no edge.
 *    - Why it works: Direct array indexing maps any node pair `(u, v)` to a
 *      memory cell in O(1) time.
 *    - When to use: Dense graphs (m ≈ n^2) or when O(1) edge lookup is needed.
 *    - Drawbacks: Allocates O(n^2) memory regardless of how few edges exist;
 *      causes Memory Limit Exceeded (MLE) when n > 10^4.
 *
 * 2. Adjacency List - Directed (`List<List<Integer>>`):
 *    - What it does: Maintains a list of outgoing neighbors for each vertex `u`.
 *      For a directed edge `u -> v`, only `v` is added to `adj.get(u)`.
 *    - Why it works: Stores only edges that actually exist, skipping all `0`s.
 *    - When to use: Sparse directed graphs (DAGs, Topological Sort, Dijkstra).
 *    - Drawbacks: Checking if a specific edge `(u, v)` exists takes O(out-degree(u)).
 *
 * 3. Adjacency List - Undirected (`List<List<Integer>>`):
 *    - What it does: For every undirected edge `u -- v`, stores both `v` in
 *      `adj.get(u)` and `u` in `adj.get(v)`.
 *    - Why it works: Reflects symmetric reachability in both directions while
 *      still using memory proportional to the actual number of edges.
 *    - When to use: Default choice for almost all sparse undirected graph
 *      problems (BFS, DFS, Connected Components, MST).
 *    - Drawbacks: Uses 2x the edge entries of a directed list; no O(1) edge check.
 *
 * ============================================================================
 * DRY RUN / VISUAL REPRESENTATION (Note on Recursion / DP)
 * ============================================================================
 * Note: Graph Representation is a DATA STRUCTURE CONSTRUCTION problem, NOT a
 * recursion or Dynamic Programming (DP) problem. Therefore, there is no
 * recursion call stack or DP memoization array. Below is the exact resulting
 * structure for the sample input:
 *
 * Sample Input:
 *   n = 5, m = 6
 *   Edges: (1,2), (1,3), (2,4), (3,4), (2,5), (4,5)
 *
 * Graph Visual (Undirected):
 *        1
 *       / \
 *      2---5
 *      |  /
 *      4--
 *      |
 *      3 (connected to 1 and 4)
 *
 * 1) Adjacency Matrix Output (1-based, rows/cols 1..5):
 *         1 2 3 4 5
 *      1: 0 1 1 0 0
 *      2: 1 0 0 1 1
 *      3: 1 0 0 1 0
 *      4: 0 1 1 0 1
 *      5: 0 1 0 1 0
 *
 * 2) Directed Adjacency List Output (u -> v only):
 *      1 -> [2, 3]
 *      2 -> [4, 5]
 *      3 -> [4]
 *      4 -> [5]
 *      5 -> []
 *
 * 3) Undirected Adjacency List Output (u -- v both ways):
 *      1 -> [2, 3]
 *      2 -> [1, 4, 5]
 *      3 -> [1, 4]
 *      4 -> [2, 3, 5]
 *      5 -> [2, 4]
 *
 * ============================================================================
 * ALTERNATIVE REPRESENTATIONS
 * ============================================================================
 * 1. Edge List (`List<int[]>` or `int[m][2]`):
 *    - Stores raw `(u, v)` pairs without grouping by vertex.
 *    - Better when: Sorting edges by weight (Kruskal's MST) or relaxing all
 *      edges repeatedly (Bellman-Ford).
 *    - Trade-off: O(m) time to find neighbors of a single vertex.
 *
 * 2. Weighted Graph Representation (`List<List<int[]>>` or `List<List<Pair>>`):
 *    - Stores `{neighbor, weight}` pairs in the adjacency list (or `adj[u][v] = weight`
 *      in an adjacency matrix).
 *    - Better when: Edges carry costs/distances (Dijkstra, Prim's).
 *
 * 3. HashMap-Based Adjacency List (`Map<String, List<String>>`):
 *    - Maps arbitrary node labels (strings, negative IDs, non-contiguous IDs)
 *      to their neighbor lists.
 *    - Better when: Vertices are not 0..n-1 or 1..n integers (e.g., city names).
 *
 * ============================================================================
 * TIME & SPACE COMPLEXITY
 * ============================================================================
 * 1. Adjacency Matrix:
 *    - Build Time  : O(n^2 + m) -> O(n^2) to allocate/zero-init the matrix,
 *                    plus O(1) per edge for `m` edges.
 *    - Print Time  : O(n^2) to iterate all rows and columns.
 *    - Edge Lookup : O(1) (`adj[u][v] == 1`).
 *    - Space       : O(n^2) (always, even if m = 0).
 *
 * 2. Adjacency List (Directed):
 *    - Build Time  : O(n + m) -> O(n) to initialize `n + 1` empty lists,
 *                    plus O(1) amortized per `add()` for `m` edges.
 *    - Print Time  : O(n + m).
 *    - Edge Lookup : O(out-degree(u)), worst case O(n).
 *    - Space       : O(n + m).
 *
 * 3. Adjacency List (Undirected):
 *    - Build Time  : O(n + 2m) => O(n + m).
 *    - Print Time  : O(n + 2m) => O(n + m).
 *    - Edge Lookup : O(degree(u)), worst case O(n).
 *    - Space       : O(n + 2m) => O(n + m).
 */
public class GraphRepresentation {

    /**
     * Entry point for interactively testing all three graph representations.
     */
    public static void main(String[] args) {
        System.out.println("Choose Representation:");
        System.out.println("1 -> Adjacency Matrix");
        System.out.println("2 -> Adjacency List (Directed)");
        System.out.println("3 -> Adjacency List (Undirected)");

        // Single Scanner instance shared across helper methods to avoid
        // System.in buffering bugs (NoSuchElementException).
        Scanner sc = new Scanner(System.in);
        int choice = sc.nextInt();

        switch (choice) {
            case 1 -> using2dArray(sc);
            case 2 -> adjacencyListDirected(sc);
            case 3 -> adjacencyListUndirected(sc);
            default -> System.out.println("Invalid Choice");
        }

        sc.close();
    }

    /**
     * 1. Builds and prints an Undirected Graph using an Adjacency Matrix.
     *
     * @param sc Shared Scanner for reading n, m, and m edges.
     */
    public static void using2dArray(Scanner sc) {
        // Read number of nodes (n) and edges (m).
        int n = sc.nextInt();
        int m = sc.nextInt();

        // Allocate (n + 1) x (n + 1) matrix so 1-based node indices (1..n)
        // can be used directly without subtracting 1. Index 0 is unused.
        // All entries default to 0 (no edge).
        int[][] adj = new int[n + 1][n + 1];

        // Read each of the `m` edges and mark them in the matrix.
        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();

            // Edge u -> v exists.
            adj[u][v] = 1;

            // Since the graph is undirected, also mark the symmetric edge v -> u.
            // (Remove this line if representing a directed graph.)
            adj[v][u] = 1;
        }

        // Print the 1-based n x n matrix (skipping unused row 0 and col 0).
        System.out.println("Adjacency Matrix:");
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                System.out.print(adj[i][j] + " ");
            }
            System.out.println();
        }
    }

    /**
     * 2. Builds and prints a Directed Graph using an Adjacency List.
     *
     * @param sc Shared Scanner for reading n, m, and m directed edges.
     */
    private static void adjacencyListDirected(Scanner sc) {
        int n = sc.nextInt(); // Number of nodes
        int m = sc.nextInt(); // Number of edges

        // Outer list holds one neighbor list per vertex.
        List<List<Integer>> adj = new ArrayList<>();

        // Initialize `n + 1` empty lists (indices 0..n) to support 1-based indexing.
        // Index 0 remains an unused empty list.
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        // Read `m` directed edges (u -> v): only add `v` to `u`'s neighbor list.
        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();

            adj.get(u).add(v);
        }

        // Print each vertex (1..n) and its list of outgoing neighbors.
        System.out.println("Directed Graph Adjacency List:");
        for (int i = 1; i <= n; i++) {
            System.out.print(i + " -> ");
            System.out.println(adj.get(i));
        }
    }

    /**
     * 3. Builds and prints an Undirected Graph using an Adjacency List.
     *
     * @param sc Shared Scanner for reading n, m, and m undirected edges.
     */
    private static void adjacencyListUndirected(Scanner sc) {
        int n = sc.nextInt(); // Number of nodes
        int m = sc.nextInt(); // Number of edges

        // Outer list holds one neighbor list per vertex.
        List<List<Integer>> adj = new ArrayList<>();

        // Initialize `n + 1` empty lists (indices 0..n) for 1-based indexing.
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        // Read `m` undirected edges (u -- v): add both directions so each
        // endpoint knows about the other.
        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();

            adj.get(u).add(v);
            adj.get(v).add(u);
        }

        // Print each vertex (1..n) and its list of connected neighbors.
        System.out.println("Undirected Graph Adjacency List:");
        for (int i = 1; i <= n; i++) {
            System.out.print(i + " -> ");
            System.out.println(adj.get(i));
        }
    }
}