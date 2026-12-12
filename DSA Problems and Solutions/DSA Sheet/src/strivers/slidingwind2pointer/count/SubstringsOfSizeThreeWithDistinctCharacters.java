package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem Statement: 1876. Substrings of Size Three with Distinct Characters
 * Difficulty: Easy
 *
 * A string is good if there are no repeated characters.
 *
 * Given a string s, return the number of good substrings of length three in s.
 *
 * Note that if there are multiple occurrences of the same substring, every occurrence should be
 * counted.
 *
 * A substring is a contiguous sequence of characters in a string.
 *
 * Input Format:
 * - A string s consisting of lowercase English letters ('a' - 'z').
 *
 * Output Format:
 * - An integer representing the total number of good substrings of length 3 in s.
 *
 * Examples:
 * -------------------------------------------------------------------------------------------------
 * Example 1:
 *   Input:  s = "xyzzaz"
 *   Output: 1
 *   Explanation: There are 4 substrings of size 3: "xyz", "yzz", "zza", and "zaz".
 *   The only good substring of length 3 is "xyz".
 *
 * Example 2:
 *   Input:  s = "aababcabc"
 *   Output: 4
 *   Explanation: There are 7 substrings of size 3: "aab", "aba", "bab", "abc", "bca", "cab",
 *   and "abc". The good substrings are "abc", "bca", "cab", and "abc".
 *
 * Constraints:
 * - 1 <= s.length <= 100
 * - s consists of lowercase English letters.
 *
 * Problem Classification:
 * - Non-DP Problem (Fixed-Size Sliding Window / Direct Character Comparison).
 * - Because the window size is strictly fixed at 3, checking distinctness requires only 3 pairwise
 *   comparisons per window, avoiding any auxiliary data structures.
 * =================================================================================================
 */
public class SubstringsOfSizeThreeWithDistinctCharacters {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Direct 3-Character Sliding Window Comparison)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - For a fixed window of size k = 3 covering indices [i, i + 1, i + 2], all three characters
     *   are distinct if and only if:
     *       s[i] != s[i + 1]  AND  s[i] != s[i + 2]  AND  s[i + 1] != s[i + 2]
     * - Instead of allocating a HashSet, creating substring objects, or maintaining a frequency
     *   array, we simply slide a window of 3 indices across the string and perform 3 primitive
     *   char comparisons at each step.
     * - If s.length() < 3, no substring of size 3 can exist, so we immediately return 0.
     *
     * Steps:
     * 1. Guard against null or strings shorter than 3 characters (return 0).
     * 2. Iterate 'i' from 0 to s.length() - 3 inclusive.
     * 3. Read characters a = s.charAt(i), b = s.charAt(i + 1), c = s.charAt(i + 2).
     * 4. If a != b && a != c && b != c, increment count.
     * 5. Return count.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length().
     *                     The loop runs (N - 2) times, performing O(1) work per iteration.
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) (zero object allocations).
     *                     - Stack Space: O(1) (constant primitive local variables, iterative).
     */
    public static int countGoodSubstringsOptimal(String s) {
        if (s == null || s.length() < 3) {
            return 0;
        }

        int count = 0;
        int limit = s.length() - 2;

        for (int i = 0; i < limit; i++) {
            char a = s.charAt(i);
            char b = s.charAt(i + 1);
            char c = s.charAt(i + 2);

            if (a != b && a != c && b != c) {
                count++;
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH ("Think It" Stage - Substring Extraction + HashSet)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - The most literal translation of the problem statement is:
     *   1. Extract every contiguous substring of length 3: s.substring(i, i + 3).
     *   2. Insert all 3 characters of that substring into a HashSet<Character>.
     *   3. If the set's size equals 3, there were no duplicate characters, so increment count.
     * - While easy to write, this approach creates O(N) String objects, O(N) HashSet objects, and
     *   performs Character autoboxing on every iteration.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * K) = O(3N) = O(N), where K = 3 is the fixed window size.
     *                     Although asymptotically linear because K is constant, the constant
     *                     factor is significantly higher due to hashing and heap allocations.
     * - Space Complexity: O(1) auxiliary space (each HashSet holds at most 3 elements and is
     *                     eligible for garbage collection after each iteration).
     *                     - Heap Space: O(1) peak live memory per iteration (up to 3 Character
     *                       objects + 1 HashSet + 1 length-3 String), though O(N) total garbage
     *                       is allocated across the loop.
     *                     - Stack Space: O(1) iterative execution.
     */
    public static int countGoodSubstringsBruteForce(String s) {
        if (s == null || s.length() < 3) {
            return 0;
        }

        int count = 0;
        for (int i = 0; i <= s.length() - 3; i++) {
            String sub = s.substring(i, i + 3);
            Set<Character> seen = new HashSet<>();
            for (int j = 0; j < 3; j++) {
                seen.add(sub.charAt(j));
            }
            if (seen.size() == 3) {
                count++;
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Generalized Fixed-Size Sliding Window with Frequency Array)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Transition from Phase 1: In an interview, the immediate follow-up to LeetCode 1876 is:
     *   "What if the substring length is an arbitrary parameter k (e.g., k = 10 or k = 26) instead
     *   of 3?"
     * - Pairwise comparisons would require O(k^2) checks per window, which breaks down for larger k.
     * - Instead, we maintain a fixed-size sliding window of length k using an int[26] frequency
     *   array and a 'distinct' counter:
     *     1. Add the incoming character at 'right': if freq becomes 1, increment 'distinct'.
     *     2. Once the window exceeds size k (right >= k), remove the outgoing character at
     *        'right - k': if freq drops to 0, decrement 'distinct'.
     *     3. Whenever right >= k - 1 and distinct == k, the current window is a good substring.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), independent of window size k. Each character is added once and
     *                     removed at most once.
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) for the fixed-size int[26] array.
     *                     - Stack Space: O(1) iterative execution.
     */
    public static int countGoodSubstringsSlidingWindow(String s) {
        return countGoodSubstringsOfSizeK(s, 3);
    }

    public static int countGoodSubstringsOfSizeK(String s, int k) {
        if (s == null || k <= 0 || s.length() < k) {
            return 0;
        }

        int[] freq = new int[26];
        int distinct = 0;
        int count = 0;

        for (int right = 0; right < s.length(); right++) {
            // 1. Add incoming character to the window
            int inIdx = s.charAt(right) - 'a';
            if (freq[inIdx] == 0) {
                distinct++;
            }
            freq[inIdx]++;

            // 2. Remove outgoing character once window size exceeds k
            if (right >= k) {
                int outIdx = s.charAt(right - k) - 'a';
                freq[outIdx]--;
                if (freq[outIdx] == 0) {
                    distinct--;
                }
            }

            // 3. Check if the current window of size k has all distinct characters
            if (right >= k - 1 && distinct == k) {
                count++;
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (Java 8 Stream API Functional Style)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Transition from Phase 1: Expresses the exact same 3-character comparison declaratively
     *   using Java 8's IntStream.range(0, s.length() - 2).
     * - Clean and concise for production codebases favoring functional style, though it carries
     *   minor stream pipeline overhead compared to the raw for-loop in Phase 1.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), single linear pass through indices [0, N - 3].
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) for the lightweight IntStream pipeline objects.
     *                     - Stack Space: O(1) constant stream evaluation depth.
     */
    public static int countGoodSubstringsStream(String s) {
        if (s == null || s.length() < 3) {
            return 0;
        }

        return (int) IntStream.range(0, s.length() - 2)
                .filter(i -> s.charAt(i) != s.charAt(i + 1)
                        && s.charAt(i) != s.charAt(i + 2)
                        && s.charAt(i + 1) != s.charAt(i + 2))
                .count();
    }

    /**
     * =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     * Uses Java 8 Stream API to validate all four implementations against standard, boundary,
     * and zero-value edge cases.
     */
    private static class TestCase {
        final String name;
        final String s;
        final int expected;

        TestCase(String name, String s, int expected) {
            this.name = name;
            this.s = s;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1: Standard",         "xyzzaz",     1),
                new TestCase("Example 2: Multiple Matches", "aababcabc",  4),
                new TestCase("Exact Length 3 (Good)",       "abc",        1),
                new TestCase("Exact Length 3 (Duplicate)",  "aba",        0),
                new TestCase("All Identical Characters",    "aaaaaa",     0),
                new TestCase("All Distinct Characters",     "abcdef",     4),
                new TestCase("Zero-Value: Length 2",        "ab",         0),
                new TestCase("Zero-Value: Length 1",        "a",          0),
                new TestCase("Zero-Value: Empty String",    "",           0),
                new TestCase("Zero-Value: Null String",     null,         0)
        );

        System.out.println("Running LeetCode 1876 Test Suite...\n");

        long passedCount = testCases.stream().filter(tc -> {
            int resOptimal = countGoodSubstringsOptimal(tc.s);
            int resBrute   = countGoodSubstringsBruteForce(tc.s);
            int resWindow  = countGoodSubstringsSlidingWindow(tc.s);
            int resStream  = countGoodSubstringsStream(tc.s);

            boolean allMatch = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resWindow == tc.expected)
                    && (resStream == tc.expected);

            System.out.printf("[%s] %-28s | s=%-12s | Expected=%d | Opt=%d, Brute=%d, Win=%d, Stream=%d%n",
                    allMatch ? "PASS" : "FAIL",
                    tc.name,
                    tc.s == null ? "null" : "\"" + tc.s + "\"",
                    tc.expected,
                    resOptimal, resBrute, resWindow, resStream);

            return allMatch;
        }).count();

        System.out.printf("%nSummary: %d / %d test cases passed.%n", passedCount, testCases.size());
    }
}
