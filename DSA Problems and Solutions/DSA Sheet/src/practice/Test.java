package practice;

import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

public class Test {

    public int numIslands(char[][] grid) {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return 0;
        }
        int n = grid.length, m = grid[0].length;
        boolean[][] visited = new boolean[n][m];
        int islands = 0;
        for(int i=0;i<n;i++){
            for(int j=0;j<m;j++){
                if(grid[i][j] == '1' && !visited[i][j]){
                    islands++;
                    bfs(grid,i,j,visited);
                }
            }
        }
        return islands;
    }

    public void bfs(char [][]grid,int row,int col,boolean [][]vis){
        int n = grid.length, m = grid[0].length;
        int rowEdge[] = {-1,0,1,0};
        int colEdge[] = {0,1,0,-1};
        Queue<Pair> queue = new LinkedList<>();
        queue.add(new Pair(row,col));
        vis[row][col] = true;
        while (!queue.isEmpty()){
            Pair pair = queue.poll();
            for(int i=0;i<4;i++){
                int delRow = pair.row + rowEdge[i];
                int delCol = pair.col + colEdge[i];
                if(delRow >= 0 && delRow < n &&
                delCol >= 0 && delCol < m &&
                grid[delRow][delCol] == '1' && !vis[delRow][delCol]){
                    queue.add(new Pair(delRow,delCol));
                    vis[delRow][delCol] = true;
                }
            }
        }
    }

    static class Pair{
        int row;
        int col;
        Pair(int row,int col){
            this.row = row;
            this.col = col;
        }
    }
}
