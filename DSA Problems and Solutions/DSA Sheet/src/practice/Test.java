package practice;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Test {

    public List<List<String>> groupAnagrams2(String[] strs) {

        Map<String,List<String>> res = Arrays.stream(strs).collect(Collectors.groupingBy(s -> {
            char c[] = s.toCharArray();
            Arrays.sort(c);
            return new String(c);
        }));
        return new ArrayList<>(res.values());
    }

}
