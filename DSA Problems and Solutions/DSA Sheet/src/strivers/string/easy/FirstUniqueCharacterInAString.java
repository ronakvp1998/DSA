package strivers.string.easy;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ============================================================================
 *
 * Problem: 387. First Unique Character in a String (LeetCode - Easy)
 *
 * Formal Problem Statement:
 * Given a string `s`, find the first non-repeating character in it and return
 * its index. If it does not exist, return -1.
 *
 * Input Format:
 * - String s : Non-empty string consisting strictly of lowercase English
 *              letters ('a' - 'z').
 *
 * Output Format:
 * - int      : 0-based index of the first character with frequency 1, or -1 if
 *              every character repeats.
 *
 * Constraints:
 * - 1 <= s.length <= 10^5
 * - s consists of only lowercase English letters.
 *
 * Examples:
 *
 * Example 1:
 *   Input:  s = "leetcode"
 *   Output: 0
 *   Explanation:
 *     The character 'l' at index 0 is the first character that does not occur
 *     at any other index.
 *
 * Example 2:
 *   Input:  s = "loveleetcode"
 *   Output: 2
 *   Explanation:
 *     'l' (freq 2) and 'o' (freq 2) repeat. 'v' at index 2 has frequency 1.
 *
 * Example 3:
 *   Input:  s = "aabb"
 *   Output: -1
 *   Explanation:
 *     Both 'a' and 'b' appear twice, so no unique character exists.
 *
 * ============================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP PROBLEM)
 * ============================================================================
 * - Phase 1: Optimal Approach     -> Fixed-size `int[26]` frequency array
 *                                    (two-pass O(N) time, O(1) space).
 * - Phase 2: Brute Force Approach -> Nested loop checking each character
 *                                    against every other index in O(N^2) time.
 * - Phase 3: Alternative Approach -> Java 8 Stream API with `LinkedHashMap`
 *                                    (scales naturally to full Unicode) +
 *                                    26-letter `indexOf`/`lastIndexOf` trick.
 */
public class FirstUniqueCharacterInAString {

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Fixed-Size Frequency Array)
     * ========================================================================
     *
     * Detailed Intuition:
     * Because the input is guaranteed to contain only lowercase English letters
     * ('a' through 'z'), we do not need a general-purpose `HashMap`. A fixed
     * 26-element `int[]` array acts as a zero-overhead, cache-friendly
     * direct-address table where character `c` maps to index `c - 'a'`.
     *
     * 1. Pass 1 (Count): Iterate through `s` and increment `freq[s.charAt(i) - 'a']`.
     * 2. Pass 2 (Locate): Iterate through `s` from left to right and return the
     *    first index `i` where `freq[s.charAt(i) - 'a'] == 1`.
     * 3. If the loop finishes without finding any frequency-1 character, return -1.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length() (two linear passes).
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (primitive loop locals).
     *                     - Heap Space: O(1) — the `int[26]` array is a fixed
     *                       constant size independent of N.
     */
    public int firstUniqCharOptimal(String s) {
        int[] freq = new int[26];
        int n = s.length();

        for (int i = 0; i < n; i++) {
            freq[s.charAt(i) - 'a']++;
        }

        for (int i = 0; i < n; i++) {
            if (freq[s.charAt(i) - 'a'] == 1) {
                return i;
            }
        }

        return -1;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Character Comparison)
     * ========================================================================
     *
     * Detailed Intuition:
     * The "Think It" approach directly tests the definition of uniqueness
     * without any auxiliary data structure: for each index `i`, scan the entire
     * string with index `j` to verify whether `s.charAt(i)` appears at any
     * other position (`i != j`). The first `i` with no duplicate is the answer.
     *
     * Transition to Optimal (Phase 1):
     * Re-scanning the string for every character repeats work and degrades to
     * O(N^2) time (which risks TLE for `N = 10^5`). Phase 1 precomputes all
     * character frequencies in a single O(N) pass using an O(1) `int[26]` array,
     * turning each uniqueness check into an O(1) lookup.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2) worst-case (e.g., when all characters repeat
     *                     and the unique character is at the very end or absent).
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (fixed primitive locals).
     *                     - Heap Space: O(1) (no dynamic allocations).
     */
    public int firstUniqCharBruteForce(String s) {
        int n = s.length();

        for (int i = 0; i < n; i++) {
            boolean isUnique = true;
            char current = s.charAt(i);

            for (int j = 0; j < n; j++) {
                if (i != j && s.charAt(j) == current) {
                    isUnique = false;
                    break;
                }
            }

            if (isUnique) {
                return i;
            }
        }

        return -1;
    }

    /**
     * ========================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Java 8 Stream API + LinkedHashMap)
     * ========================================================================
     *
     * Detailed Intuition:
     * In an interview follow-up where `s` can contain arbitrary Unicode
     * characters (not just `'a'-'z'`), an `int[26]` array no longer works.
     * Using Java 8 Streams with `LinkedHashMap::new` preserves insertion order
     * while counting frequencies. We then stream the map entries to find the
     * first character with count `1L` and return its index via `s.indexOf(...)`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length() (one pass to build the
     *                     frequency map, at most O(U) to find the first unique
     *                     entry, and O(N) for `s.indexOf`).
     * - Space Complexity: O(U) total, where U is the number of distinct
     *                     characters (O(1) for lowercase ASCII since U <= 26).
     *                     - Auxiliary Stack Space: O(1) (constant stream depth).
     *                     - Heap Space: O(U) for the `LinkedHashMap` and boxed
     *                       `Integer`/`Long` entries.
     */
    public int firstUniqCharStream(String s) {
        Map<Integer, Long> freqMap = s.chars()
                .boxed()
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        return freqMap.entrySet().stream()
                .filter(entry -> entry.getValue() == 1L)
                .map(Map.Entry::getKey)
                .findFirst()
                .map(s::indexOf)
                .orElse(-1);
    }

    /**
     * ========================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (26-Letter Alphabet Scan via indexOf)
     * ========================================================================
     *
     * Detailed Intuition:
     * Instead of iterating over `N` characters, iterate over the 26 letters
     * `'a'` to `'z'`. For each letter `c`, if `firstIdx = s.indexOf(c)` is
     * non-negative and equals `s.lastIndexOf(c)`, then `c` is unique; track
     * the minimum `firstIdx` across all 26 letters.
     *
     * Why this is fast in practice: JVM intrinsics vectorize `String.indexOf`
     * using SIMD instructions, often beating manual `charAt` loops for large N.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(26 * N) = O(N) worst-case.
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1).
     *                     - Heap Space: O(1).
     */
    public int firstUniqCharAlphabetScan(String s) {
        int minIdx = IntStream.rangeClosed('a', 'z')
                .map(c -> {
                    int first = s.indexOf(c);
                    return (first != -1 && first == s.lastIndexOf(c)) ? first : Integer.MAX_VALUE;
                })
                .min()
                .orElse(Integer.MAX_VALUE);

        return minIdx == Integer.MAX_VALUE ? -1 : minIdx;
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     * Verifies all approaches against standard LeetCode examples and edge cases
     * (single character, unique at end, all identical, no unique characters).
     */
    public static void main(String[] args) {
        FirstUniqueCharacterInAString solver = new FirstUniqueCharacterInAString();

        Object[][] testCases = {
                // { Test Name, inputString, expectedIndex }
                { "Example 1 (First Char)",    "leetcode",     0 },
                { "Example 2 (Middle Char)",   "loveleetcode", 2 },
                { "Example 3 (None Unique)",   "aabb",        -1 },
                { "Edge: Single Character",    "z",            0 },
                { "Edge: Unique at End",       "aabbccddeeffg", 12 },
                { "Edge: All Same Character",  "aaaaaa",      -1 }
        };

        System.out.println("Running Test Suite for 387. First Unique Character in a String...\n");

        Arrays.stream(testCases).forEach(tc -> {
            String name = (String) tc[0];
            String input = (String) tc[1];
            int expected = (int) tc[2];

            int resOpt = solver.firstUniqCharOptimal(input);
            int resBrute = solver.firstUniqCharBruteForce(input);
            int resStream = solver.firstUniqCharStream(input);
            int resAlpha = solver.firstUniqCharAlphabetScan(input);

            boolean passed = (resOpt == expected)
                    && (resBrute == expected)
                    && (resStream == expected)
                    && (resAlpha == expected);

            System.out.printf("[%s] %-26s | Expected: %2d | Opt: %2d | Brute: %2d | Stream: %2d | Alpha: %2d%n",
                    passed ? "PASS" : "FAIL", name, expected, resOpt, resBrute, resStream, resAlpha);
        });
    }
}