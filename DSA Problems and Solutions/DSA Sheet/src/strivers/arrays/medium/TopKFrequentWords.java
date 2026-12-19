package strivers.arrays.medium;

import java.util.*;
import java.util.stream.Collectors;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: 692. Top K Frequent Words (Medium)
 * Topics:  Hash Table, String, Trie, Sorting, Heap (Priority Queue), Bucket Sort, Counting
 *
 * Exact Problem Statement:
 * Given an array of strings words and an integer k, return the k most frequent strings.
 * Return the answer sorted by the frequency from highest to lowest. Sort the words with the same
 * frequency by their lexicographical order.
 *
 * Input Format:
 * - words : String[] — non-empty array of lowercase English strings.
 * - k     : int      — number of top frequent words to return.
 *
 * Output Format:
 * - List<String> — k most frequent words sorted by:
 *                  1) Descending frequency
 *                  2) Ascending lexicographical order (for ties)
 *
 * Examples:
 * - Example 1:
 *   Input:  words = ["i", "love", "leetcode", "i", "love", "coding"], k = 2
 *   Output: ["i", "love"]
 *   Explanation: "i" and "love" are the two most frequent words (frequency = 2).
 *   Note that "i" comes before "love" due to a lower alphabetical order.
 *
 * - Example 2:
 *   Input:  words = ["the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"], k = 4
 *   Output: ["the", "is", "sunny", "day"]
 *   Explanation: "the", "is", "sunny", and "day" are the four most frequent words, with the
 *   number of occurrences being 4, 3, 2, and 1 respectively.
 *
 * Constraints:
 * - 1 <= words.length <= 500
 * - 1 <= words[i].length <= 10
 * - words[i] consists of lowercase English letters.
 * - k is in the range [1, The number of unique words[i]].
 *
 * Follow-up:
 * - Could you solve it in O(n log(k)) time and O(n) extra space?
 *
 * =================================================================================================
 * CONCEPTUAL VISUALIZATION (Non-DP: HashMap + Size-k Min-Heap Execution Trace)
 * =================================================================================================
 *
 * Primary Example: words = ["i", "love", "leetcode", "i", "love", "coding"], k = 2
 *
 * Step 1 — Frequency HashMap:
 *   { "i": 2, "love": 2, "leetcode": 1, "coding": 1 }
 *
 * Step 2 — Bounded Min-Heap (max size = k = 2):
 *   Eviction Rule (Root = WORST candidate currently kept):
 *     - Lower frequency sits closer to the root.
 *     - On frequency tie, LEXICOGRAPHICALLY LARGER word sits closer to the root so it gets
 *       evicted first if a better word arrives.
 *
 *   Insert "i" (2)        -> Heap: [ "i"(2) ]
 *   Insert "love" (2)     -> Heap: [ "love"(2), "i"(2) ]
 *                            ^ root is "love" because freq ties (2 == 2) and "love" > "i"
 *   Insert "leetcode" (1) -> Heap: [ "leetcode"(1), "i"(2), "love"(2) ] -> size > 2 -> POLL("leetcode")
 *                            Heap: [ "love"(2), "i"(2) ]
 *   Insert "coding" (1)   -> Heap: [ "coding"(1), "i"(2), "love"(2) ]   -> size > 2 -> POLL("coding")
 *                            Heap: [ "love"(2), "i"(2) ]
 *
 * Step 3 — Drain Min-Heap using LinkedList.addFirst() (reverses rank k..1 into rank 1..k):
 *   Poll 1: "love" -> Result: ["love"]
 *   Poll 2: "i"    -> Result: ["i", "love"]  <-- Final Answer
 *
 * =================================================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (Non-DP Problem)
 * =================================================================================================
 * - Phase 1 (Optimal - Follow-up Target) : HashMap + Bounded Min-Heap         -> O(N log k) time
 * - Phase 2 (Brute Force / Baseline)     : HashMap + Java 8 Stream Full Sort  -> O(N log N) time
 * - Phase 3A (Alternative - Heapify)     : HashMap + Max-Heap (Floyd O(U))    -> O(N + k log U) time
 * - Phase 3B (Alternative - Linear Time) : HashMap + Bucket Sort + Trie       -> O(N * L) time
 *
 * Complexity Notation:
 * - N = words.length (total words)
 * - U = number of unique words (U <= N)
 * - L = max length of a word (L <= 10; string hashing and compareTo take O(L))
 * =================================================================================================
 */
public class TopKFrequentWords {

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — HashMap + Bounded Min-Heap (PriorityQueue of size k)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Directly satisfies the follow-up constraint: O(N log k) time and O(N) extra space.
     * - Instead of sorting all U unique words, we keep a Min-Heap of at most k words.
     * - Storing String keys directly inside PriorityQueue<String> (looking up counts in freqMap)
     *   keeps the comparator clean, avoids Map.Entry generic inference quirks in Java 8, and
     *   reduces object wrapper noise.
     * - THE KEY COMPARATOR RULE (Inverted Eviction Order):
     *   When heap.size() exceeds k, poll() must discard the WORST candidate:
     *     1) Smaller frequency comes first -> freqMap.get(a).compareTo(freqMap.get(b))
     *     2) If frequencies tie, lexicographically LARGER word comes first -> b.compareTo(a)
     *   Because the worst of the top-k sits at the root, polling yields words from rank k down to
     *   rank 1. Calling LinkedList.addFirst() builds the final answer in rank 1..k order in O(1)
     *   per poll without a separate reverse pass.
     *
     * Steps:
     * 1. Build frequency map via Java 8 Stream Collectors.groupingBy + Collectors.counting.
     * 2. Create PriorityQueue<String> with initial capacity (k + 1) and the eviction comparator.
     * 3. Stream/iterate over freqMap.keySet(): offer each word and poll whenever size > k.
     * 4. Drain the heap into a LinkedList using addFirst().
     *
     * Complexity Analysis:
     * - Time Complexity:
     *   - Frequency counting:  O(N * L)
     *   - Heap insert/evict:   O(U * L * log k) — each of U unique words hits a heap of size <= k+1
     *   - Draining k elements: O(k * L * log k)
     *   - Overall: O(N * L + U * L * log k) -> O(N log k) assuming constant word length L <= 10.
     * - Space Complexity:
     *   - Heap Space:            O(U) for HashMap + O(k) for PriorityQueue + O(k) for output
     *                            = O(N) extra heap space.
     *   - Auxiliary Stack Space: O(1) — purely iterative, zero recursion.
     * =============================================================================================
     */
    public List<String> topKFrequentOptimalMinHeap(String[] words, int k) {
        if (words == null || words.length == 0 || k <= 0) {
            return Collections.emptyList();
        }

        // Step 1: Java 8 Stream frequency counting (2-arg groupingBy guarantees clean Java 8 inference)
        final Map<String, Long> freqMap = Arrays.stream(words)
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

        /*
        // Decide which word gets KICKED OUT of the heap first ("worst" candidate sits at the top)
        Comparator<String> worstWordFirst = (a, b) -> {
            long freqA = freqMap.get(a);
            long freqB = freqMap.get(b);

            // Rule 1: Lower frequency leaves first
            if (freqA != freqB) {
                return Long.compare(freqA, freqB);
            }
            // Rule 2: Same frequency -> alphabetically later word ("love" vs "i") leaves first
            return b.compareTo(a);
        };
            PriorityQueue<String> minHeap = new PriorityQueue<>(worstWordFirst);
         */

        // Step 2: Bounded Min-Heap storing String keys directly with explicit Java 8 parameter types
        PriorityQueue<String> minHeap = new PriorityQueue<String>(
                k + 1,
                (String a, String b) -> {
                    int freqCompare = freqMap.get(a).compareTo(freqMap.get(b));
                    return freqCompare != 0 ? freqCompare : b.compareTo(a);
                }
        );

        // Step 3: Keep only the top k candidates in the heap
        for (String word : freqMap.keySet()) {
            minHeap.offer(word);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        // Step 4: Poll from worst-to-best and prepend to restore best-to-worst order
        LinkedList<String> result = new LinkedList<String>();
        while (!minHeap.isEmpty()) {
            result.addFirst(minHeap.poll());
        }

        return result;
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — HashMap + Java 8 Stream API Full Sort
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition ("Think It" Baseline vs. Phase 1):
     *   Before optimizing with a size-k Min-Heap, the most direct approach is to count every word's
     *   frequency, sort ALL U unique entries using the exact required output order (descending
     *   frequency, then ascending lexicographical order), and take the first k elements.
     * - Why Phase 1 improves on this: Full sorting spends O(U log U) work ordering all U words,
     *   including the bottom (U - k) words we immediately discard. Phase 1 caps the working set at
     *   size k, cutting the log factor from log U down to log k.
     * - Trade-off: For small inputs (N <= 500), this single Java 8 Stream pipeline is highly
     *   readable, declarative, and fast in practice.
     *
     * Steps:
     * 1. Count word frequencies into a Map<String, Long> using Collectors.groupingBy + counting.
     * 2. Stream entrySet() and sort by descending value, breaking ties by ascending key.
     * 3. Limit to k elements, map each entry to its String key, and collect into a List.
     *
     * Complexity Analysis:
     * - Time Complexity:
     *   - Frequency map: O(N * L)
     *   - Full TimSort:  O(U * L * log U)
     *   - Overall: O(N * L + U * L * log U) -> O(N log N) assuming constant word length L <= 10.
     * - Space Complexity:
     *   - Heap Space:            O(U) for HashMap + O(U) internal Stream.sorted() array & TimSort
     *                            buffer + O(k) output = O(N) extra heap space.
     *   - Auxiliary Stack Space: O(1) — iterative Stream pipeline and iterative TimSort.
     * =============================================================================================
     */
    public List<String> topKFrequentBruteForceStreamSort(String[] words, int k) {
        if (words == null || words.length == 0 || k <= 0) {
            return Collections.emptyList();
        }

        return Arrays.stream(words)
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted((Map.Entry<String, Long> a, Map.Entry<String, Long> b) -> {
                    int freqCompare = b.getValue().compareTo(a.getValue());
                    return freqCompare != 0 ? freqCompare : a.getKey().compareTo(b.getKey());
                })
                .limit(k)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<String> topKUsingToMap(String[] words, int k) {
        if (words == null || words.length == 0 || k <= 0) {
            return Collections.emptyList();
        }

        return Arrays.stream(words)
                .collect(Collectors.toMap(w -> w, w -> 1, Integer::sum))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.<Integer>reverseOrder())
                        .thenComparing(Map.Entry.<String, Integer>comparingByKey()))
                .limit(k)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — HashMap + Max-Heap with True O(U) Floyd's Heapify
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (From Phase 2 Full Sort & Phase 1 Min-Heap):
     *   Phase 2 sorts all U words in O(U log U). Phase 1 pushes all U words through a size-k
     *   Min-Heap in O(U log k). Can we avoid paying a log factor for every unique word?
     *   YES — bottom-up heap construction (Floyd's algorithm) builds a Max-Heap of all U entries
     *   in linear O(U) time, and then extracting only the top k winners costs O(k log U).
     * - CRITICAL JAVA LIBRARY DETAIL:
     *   Calling `new PriorityQueue<>(comparator)` followed by `addAll()` inserts one-by-one in
     *   O(U log U) time — NOT O(U)!
     *   To invoke Java's internal O(U) `heapify()`, elements must implement `Comparable` and be
     *   passed directly into the `new PriorityQueue<>(Collection)` constructor.
     * - Trade-off vs. Phase 1:
     *   O(U + k log U) beats O(U log k) when k is small relative to U, but requires O(U) space in
     *   the heap instead of O(k).
     *
     * Complexity Analysis:
     * - Time Complexity:
     *   - Frequency counting: O(N * L)
     *   - Floyd's heapify:    O(U * L)
     *   - Extracting k words: O(k * L * log U)
     *   - Overall: O(N * L + k * L * log U) -> O(N + k log N) assuming constant L <= 10.
     * - Space Complexity:
     *   - Heap Space:            O(U) for HashMap + O(U) for WordFreq list & Max-Heap + O(k) output
     *                            = O(N) extra heap space.
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public List<String> topKFrequentAlternativeMaxHeap(String[] words, int k) {
        if (words == null || words.length == 0 || k <= 0) {
            return Collections.emptyList();
        }

        // Java 8 Map.merge() for concise, boxing-friendly integer counting
        Map<String, Integer> freqMap = new HashMap<String, Integer>();
        for (String word : words) {
            freqMap.merge(word, 1, Integer::sum);
        }

        // Wrap into Comparable objects so PriorityQueue(Collection) runs O(U) Floyd's heapify
        List<WordFreq> entries = freqMap.entrySet()
                .stream()
                .map(e -> new WordFreq(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        PriorityQueue<WordFreq> maxHeap = new PriorityQueue<WordFreq>(entries);

        int limit = Math.min(k, maxHeap.size());
        List<String> result = new ArrayList<String>(limit);
        for (int i = 0; i < limit; i++) {
            result.add(maxHeap.poll().word);
        }

        return result;
    }

    /** Comparable wrapper enabling true O(U) Floyd heapify in PriorityQueue(Collection). */
    private static final class WordFreq implements Comparable<WordFreq> {
        final String word;
        final int freq;

        WordFreq(String word, int freq) {
            this.word = word;
            this.freq = freq;
        }

        @Override
        public int compareTo(WordFreq other) {
            int freqCompare = Integer.compare(other.freq, this.freq);
            return freqCompare != 0 ? freqCompare : this.word.compareTo(other.word);
        }
    }

    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — HashMap + Bucket Sort + Trie (Asymptotic Linear Time)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Removing ALL Comparison-Based Log Factors):
     *   Phases 1, 2, and 3A all rely on comparison-based ordering (paying log k or log U).
     *   Exploiting two domain constraints eliminates logarithmic sorting completely:
     *     1) Every word's frequency lies in [1, N] -> Bucket Sort orders by frequency in O(N).
     *     2) Words use only 26 lowercase letters -> Placing words of the same frequency into a
     *        Trie orders them lexicographically via a pre-order 'a'..'z' DFS.
     * - Walking buckets from N down to 1 and stopping DFS as soon as result.size() == k yields
     *   true linear time O(N * L) with respect to total input characters.
     *
     * Complexity Analysis:
     * - Time Complexity:
     *   - Frequency counting: O(N * L)
     *   - Trie insertions:    O(U * L)
     *   - Bucket + Trie DFS:  O(N + U * L * 26) -> O(N * L) since alphabet size 26 is constant.
     *   - Overall: O(N * L) -> O(N) linear time for constant word length L <= 10.
     * - Space Complexity:
     *   - Heap Space:            O(U * L) for HashMap + O(N) for bucket array + O(U * L * 26) for
     *                            Trie nodes = O(N * L) extra heap space.
     *   - Auxiliary Stack Space: O(L) recursion depth for Trie DFS (at most 10 stack frames).
     * =============================================================================================
     */
    public List<String> topKFrequentAlternativeBucketTrie(String[] words, int k) {
        if (words == null || words.length == 0 || k <= 0) {
            return Collections.emptyList();
        }

        Map<String, Integer> freqMap = new HashMap<String, Integer>();
        for (String word : words) {
            freqMap.merge(word, 1, Integer::sum);
        }

        // Bucket index represents exact frequency (1..words.length)
        TrieNode[] buckets = new TrieNode[words.length + 1];
        for (Map.Entry<String, Integer> entry : freqMap.entrySet()) {
            int freq = entry.getValue();
            if (buckets[freq] == null) {
                buckets[freq] = new TrieNode();
            }
            insertWord(buckets[freq], entry.getKey());
        }

        List<String> result = new ArrayList<String>(Math.min(k, freqMap.size()));
        for (int freq = words.length; freq >= 1 && result.size() < k; freq--) {
            if (buckets[freq] != null) {
                collectLexicographically(buckets[freq], result, k);
            }
        }

        return result;
    }

    private static final class TrieNode {
        final TrieNode[] children = new TrieNode[26];
        String word; // Non-null marks end of word, avoiding StringBuilder allocations during DFS
    }

    private static void insertWord(TrieNode root, String word) {
        TrieNode curr = root;
        for (int i = 0; i < word.length(); i++) {
            int idx = word.charAt(i) - 'a';
            if (curr.children[idx] == null) {
                curr.children[idx] = new TrieNode();
            }
            curr = curr.children[idx];
        }
        curr.word = word;
    }

    private static void collectLexicographically(TrieNode node, List<String> result, int k) {
        if (node == null || result.size() == k) {
            return;
        }
        // Pre-order check ensures shorter prefixes (e.g., "a") precede extensions ("aa", "ab")
        if (node.word != null) {
            result.add(node.word);
            if (result.size() == k) {
                return;
            }
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                collectLexicographically(node.children[i], result, k);
                if (result.size() == k) {
                    return;
                }
            }
        }
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        TopKFrequentWords solver = new TopKFrequentWords();

        runTest(
                solver,
                "Test 1: LeetCode Example 1 (Lexicographical Tie-Breaking)",
                new String[]{"i", "love", "leetcode", "i", "love", "coding"},
                2,
                Arrays.asList("i", "love")
        );

        runTest(
                solver,
                "Test 2: LeetCode Example 2 (Distinct Frequencies)",
                new String[]{"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"},
                4,
                Arrays.asList("the", "is", "sunny", "day")
        );

        runTest(
                solver,
                "Test 3: Edge Case — All Ties with Prefix Ordering",
                new String[]{"ab", "a", "abc", "b", "aa"},
                3,
                Arrays.asList("a", "aa", "ab")
        );

        runTest(
                solver,
                "Test 4: Edge Case — Single Element, k = 1",
                new String[]{"leetcode"},
                1,
                Collections.singletonList("leetcode")
        );

        runTest(
                solver,
                "Test 5: Edge Case — k Equals Total Unique Words",
                new String[]{"z", "a", "z", "m", "a", "a"},
                3,
                Arrays.asList("a", "z", "m")
        );

        runTest(
                solver,
                "Test 6: Zero-Value Defensive Edge Case — k = 0",
                new String[]{"apple", "banana"},
                0,
                Collections.emptyList()
        );

        runTest(
                solver,
                "Test 7: Zero-Value Defensive Edge Case — Empty Input Array",
                new String[]{},
                0,
                Collections.emptyList()
        );
    }

    private static void runTest(
            TopKFrequentWords solver,
            String testName,
            String[] words,
            int k,
            List<String> expected
    ) {
        List<String> resOptimalMinHeap = solver.topKFrequentOptimalMinHeap(words, k);
        List<String> resBruteForceSort = solver.topKFrequentBruteForceStreamSort(words, k);
        List<String> resAltMaxHeap     = solver.topKFrequentAlternativeMaxHeap(words, k);
        List<String> resAltBucketTrie  = solver.topKFrequentAlternativeBucketTrie(words, k);

        boolean allPassed = expected.equals(resOptimalMinHeap)
                && expected.equals(resBruteForceSort)
                && expected.equals(resAltMaxHeap)
                && expected.equals(resAltBucketTrie);

        System.out.println(testName + " -> " + (allPassed ? "PASS" : "FAIL"));
        if (!allPassed) {
            System.out.println("  Expected        : " + expected);
            System.out.println("  Phase 1 MinHeap : " + resOptimalMinHeap);
            System.out.println("  Phase 2 Stream  : " + resBruteForceSort);
            System.out.println("  Phase 3A MaxHeap: " + resAltMaxHeap);
            System.out.println("  Phase 3B Trie   : " + resAltBucketTrie);
        }
    }
}