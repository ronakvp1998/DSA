package practice;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Test {

    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String,List<String>> res = new HashMap();
        for(String s : strs){
            int freq [] = new int[26];
            for(int i=0;i<s.length();i++){
                freq[s.charAt(i)]++;
            }
            String key = freq.toString();
            res.computeIfAbsent(key,e->new ArrayList<>()).add(s)
        }
    }

    public int firstUniqChar(String s) {
        Map<Integer,Long> freqMap = s.chars().boxed()
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new,Collectors.counting()));

        freqMap.entrySet().stream()
                .filter(entry -> entry.getValue() == 1L)
                .map(Map.Entry::getKey)
                .findFirst()
                .map(s::indexOf)
                .orElse(-1);

        return -1;
    }

    public long taskSchedulerIII(int[] tasks, int space) {
        HashMap<Integer,Long> nextAv = new HashMap<>();
        long currDay = 0L;
        for(int task : tasks){
            currDay = Math.max(currDay + 1L,nextAv.getOrDefault(task,0L));
            nextAv.put(task,currDay+space+1L);
        }
        return currDay;
    }


    public long taskSchedulerII(int[] tasks, int space) {
        HashMap<Integer,Long> nextAvailableDay = new HashMap<>();
        long currentDay = 0L;
        for(int task : tasks){
            currentDay = Math.max(currentDay + 1L,nextAvailableDay.getOrDefault(task,0L));
            nextAvailableDay.put(task,currentDay+space+1L);
        }
        return currentDay;
    }

}
