package practice;


import java.util.HashMap;
import java.util.Map;

public class Test {

    public int totalFruit(int[] fruits) {
        int l=0,r=0,maxCount=0,n=fruits.length;
        Map<Integer,Integer> map = new HashMap<>();
        while (r < n){
            map.put(fruits[r],map.getOrDefault(fruits[r],0)+1);
            while (map.size() > 2){
                map.put(fruits[l],map.getOrDefault(fruits[l],0)-1);
                if(map.get(fruits[l]) <= 0){
                    map.remove(fruits[l]);
                }
                l++;
            }
            maxCount = Math.max(maxCount,r-l+1);
            r++;
        }
        return maxCount;
    }

    public int longestOnes(int[] nums, int k) {
        int l=0,r=0;
        int n = nums.length;
        int maxCount =0;
        int zeroCount = 0;
        while (r < n){
            if(nums[r] == 0){
                zeroCount++;
            }
            if(zeroCount <= k){
                maxCount = Math.max(maxCount,r-l+1);
            }
            while (zeroCount > k){
                if(nums[l] == 0){
                    zeroCount--;
                }
                l++;
            }
            r++;
        }
        return maxCount;
    }

    public int lengthOfLongestSubstring(String s) {
        int l=0,r=0;
        int freq[] = new int[182];
        int n = s.length();
        int maxLen = Integer.MIN_VALUE;
        while (r < n){
            freq[s.charAt(r)]++;
            while (freq[s.charAt(r)] > 1){
                freq[s.charAt(l)]--;
                l++;
            }
            maxLen = Math.max(maxLen,r-l+1);
            r++;
        }
        return maxLen == Integer.MIN_VALUE ? 0 : maxLen;
    }

    public int minSubArrayLen(int target, int[] nums) {
        if(nums == null || nums.length == 0){
            return 0;
        }
        int l=0,r=0,sum=0;
        int minLen = Integer.MAX_VALUE;
        int n = nums.length;
        while (r < n){
            sum += nums[r];
            while (sum >= target){
                minLen = Math.min(minLen,r-l+1);
                sum -= nums[l];
                l++;
            }
            r++;
        }
        return minLen == Integer.MAX_VALUE ? 0 : minLen;
    }

    public int numSubarraysWithSum(int[] nums, int goal) {
        return longestSubArr(nums,goal) - longestSubArr(nums,goal-1);
    }

    // longest subarray with sum <= k
    public int longestSubArr(int [] arr,int k){
        int left=0,right=0;
        int n = arr.length;
        int sum = 0, count = 0;
        while (right < n){
            sum += arr[right];
            while (left <= right && sum > k){
                sum = sum - arr[left];
                left++;
            }
            if(sum <= k){
                count += right-left+1;
            }
            right++;
        }
        return count;
    }

}
