package strivers.graph.basics;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
/*
0  1  2  3
  0 [ 1, 1, 0, 0 ]
  1 [ 1, 1, 0, 0 ]
  2 [ 0, 0, 1, 1 ]
  3 [ 0, 0, 1, 1 ]

  Running BFS on this gives 2 provinces: {0, 1} and {2, 3}.
 */
public class MatrixProvincesProblem {

    static class Solution {
        public int findCircleNum(int[][] isConnected) {
            int n = isConnected.length; // 4

            // 1. Generate the adjacency list
            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                adj.add(new ArrayList<>());
            }

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (isConnected[i][j] == 1 && i != j) {
                        adj.get(i).add(j);
                    }
                }
            }

            // 2. Count provinces using BFS
            boolean[] vis = new boolean[n];
            int provinces = 0;

            for (int i = 0; i < n; i++) {
                if (!vis[i]) {
                    bfs(i, adj, vis);
                    provinces++;
                }
            }
            return provinces;
        }

        private void bfs(int start, List<List<Integer>> adj, boolean[] vis) {
            Queue<Integer> queue = new LinkedList<>();
            queue.offer(start);
            vis[start] = true;

            while (!queue.isEmpty()) {
                int node = queue.poll();
                for (int neighbor : adj.get(node)) {
                    if (!vis[neighbor]) {
                        vis[neighbor] = true;
                        queue.offer(neighbor);
                    }
                }
            }
        }
    }

}
