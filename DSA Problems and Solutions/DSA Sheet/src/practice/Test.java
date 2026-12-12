package practice;

import java.util.HashMap;
import java.util.Map;

public class Test {

    public int countSubstr(String s, int k) {
        return (int) (distChar(s,k) - distChar(s,k-1));
    }

    // dist char <= k
    public long distChar(String s,int k){
        int freq[] = new int[26];
        int l=0,r=0;
        int distinct = 0;
        long count = 0L;
        int n = s.length();
        while (r < n){
            int rightIdx = s.charAt(r) - 'a';
            if(freq[rightIdx] == 0){
                distinct++;
            }
            freq[rightIdx]++;
            while (distinct > k){
                int leftIdx = s.charAt(l) - 'a';
                freq[leftIdx]--;
                if(freq[leftIdx] == 0){
                    distinct--;
                }
                l++;
            }
            count += (r-l+1);
            r++;
        }
        return count;
    }

}
