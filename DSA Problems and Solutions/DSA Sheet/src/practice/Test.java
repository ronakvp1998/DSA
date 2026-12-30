package practice;

import java.util.*;

public class Test{

    public int maxPathSum(TreeNode root) {
        int [] maxi = new int[1];
        maxi[0] = Integer.MIN_VALUE;
        findMax(root,maxi);
        return maxi[0];
    }

    private int findMax(TreeNode root,int[] maxi){
        if(root == null){
            return 0;
        }
        int left = Math.max(0,findMax(root.left,maxi));
        int right = Math.max(0,findMax(root.right,maxi));
        maxi[0] = Math.max(maxi[0],left+right+root.val);
        return root.val + Math.max(left,right);
    }

    public int diameterOfBinaryTree(TreeNode root) {
        int [] diameter = new int[1];
        findDiameter(root,diameter);
        return diameter[0];
    }

    private int findDiameter(TreeNode root,int[] diameter){
        if(root == null){
            return 0;
        }
        int left = findDiameter(root.left,diameter);
        int right = findDiameter(root.right,diameter);
        diameter[0] = Math.max(diameter[0],left+right);
        return 1 + Math.max(left ,right);
    }

    static class TreeNode{

        int val;
        TreeNode left;
        TreeNode right;
        TreeNode(int data){
            this.val = data;
        }
        TreeNode(int data,TreeNode left,TreeNode right){
            this.val = data;
            this.left = left;
            this.right = right;
        }
    }

}