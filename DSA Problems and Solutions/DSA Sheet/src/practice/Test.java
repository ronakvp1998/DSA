package practice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class Test {
    public static void main(String[] args) {
        List<List<Integer>> res = combinationSum3(3,7);
        for (List list : res){
            System.out.println(list);
        }
    }

    public List<String> letterCombinations(String digits) {

    }

    public static List<List<Integer>> combinationSum3(int k, int n) {
        List<List<Integer>> res = new ArrayList<>();
        combination(1,k,n,res,new ArrayList<>());
        return res;
    }

    private static void combination(int start,int k,int target,List<List<Integer>> res,List<Integer> temp){
        if(target == 0 && temp.size() == k){
            res.add(new ArrayList<>(temp));
            return;
        }
        if(target <0 || temp.size() > k){
            return;
        }
        for(int i=start;i<=9;i++){
            temp.add(i);
            combination(i+1,k,target-i, res,temp);
            temp.remove(temp.size()-1);
        }
    }

    private static void subset(int index,int cand[],List<Integer> temp,List<List<Integer>> res){
        if(index >= cand.length){
            res.add(new ArrayList<>(temp));
            return;
        }
        temp.add(cand[index]);
        subset(index+1,cand,temp,res);
        temp.remove(temp.size()-1);
        subset(index+1,cand,temp,res);
    }

    private static void subsetSumDup(int index,int cand[],List<Integer> temp,List<List<Integer>> res){

            res.add(new ArrayList<>(temp));
        for(int i=index;i<cand.length;i++){
            if(i > index && cand[i] == cand[i-1]){
                continue;
            }
            temp.add(cand[i]);
            subsetSumDup(i+1,cand,temp,res);
            temp.remove(temp.size()-1);
        }
    }

    private static void subSetSum(int index,int candidates[],int sum,List<Integer>res){
        if(index == candidates.length){
            res.add(sum);
            return;
        }
        sum += candidates[index];
        subSetSum(index+1,candidates,sum,res);
        sum -= candidates[index];
        subSetSum(index+1,candidates,sum,res);
    }


}
