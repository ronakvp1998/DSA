package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 * Problem: 2743. Count Substrings Without Repeating Character (LeetCode - Medium)
 * Topics: String, Hash Table, Sliding Window, Two Pointers
 *
 * Problem Statement:
 * You are given a string s consisting only of lowercase English letters. We call a substring
 * special if it contains no character which has occurred at least twice (in other words, it does
 * not contain a repeating character). Your task is to count the number of special substrings.
 *
 * For example, in the string "pop", the substring "po" is a special substring, however, "pop" is
 * not special (since 'p' has occurred twice).
 *
 * Return the number of special substrings.
 *
 * A substring is a contiguous sequence of characters within a string. For example, "abc" is a
 * substring of "abcd", but "acd" is not.
 *
 * Input Format:
 * - String s: A string consisting solely of lowercase English letters ('a' - 'z').
 *
 * Output Format:
 * - int: The total count of contiguous substrings with all unique characters.
 *   (Note: Even though s.length <= 10^5, a special substring can have a maximum length of 26
 *    because there are only 26 lowercase English letters. Therefore, the maximum possible answer
 *    is bounded by 26 * 10^5 = 2.6 * 10^6, which safely fits within a 32-bit signed `int`.)
 *
 * Constraints:
 * - 1 <= s.length <= 10^5
 * - s consists of lowercase English letters.
 *
 * Examples:
 *
 * Example 1:
 * Input: s = "abcd"
 * Output: 10
 * Explanation: Since each character occurs once, every substring is a special substring.
 * We have 4 substrings of length 1, 3 of length 2, 2 of length 3, and 1 substring of length 4.
 * So overall there are 4 + 3 + 2 + 1 = 10 special substrings.
 *
 * Example 2:
 * Input: s = "ooo"
 * Output: 3
 * Explanation: Any substring with a length of at least two contains a repeating character.
 * So we have to count the number of substrings of length one, which is 3.
 *
 * Example 3:
 * Input: s = "abab"
 * Output: 7
 * Explanation: Special substrings are as follows (sorted by their start positions):
 * Special substrings of length 1: "a", "b", "a", "b"
 * Special substrings of length 2: "ab", "ba", "ab"
 * And it can be shown that there are no special substrings with a length of at least three.
 * So the answer would be 4 + 3 = 7.
 *
 * Note: This is a Non-DP problem. The uniqueness property is monotonic under window contraction
 *       (if a substring has no repeating characters, any substring inside it also has none),
 *       enabling an O(N) Sliding Window solution.
 * =================================================================================================
 */
public class CountSubstringsWithoutRepeatingCharacter {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window with Direct-Jump Last-Seen Index Array)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Maintain a sliding window `[left, right]` that always contains unique characters.
     * Instead of shrinking `left` one character at a time when a duplicate is encountered, we
     * store the most recent index of each character in `lastSeen[26]` (initialized to `-1`).
     *
     * Steps:
     * 1. Initialize `lastSeen` of size 26 to `-1`, `left = 0`, and `count = 0`.
     * 2. Iterate `right` from `0` to `n - 1`:
     *    a. Let `c = s.charAt(right) - 'a'`.
     *    b. If `c` was seen inside the current window (`lastSeen[c] >= left`), jump `left`
     *       directly to `lastSeen[c] + 1` via `left = Math.max(left, lastSeen[c] + 1)`.
     *    c. Update `lastSeen[c] = right`.
     *    d. Every substring ending at `right` and starting anywhere in `[left, right]` is special.
     *       There are `(right - left + 1)` such substrings; add this to `count`.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Single strict pass over the string (`right` moves 0 to N - 1, and
     *   `left` jumps directly in O(1) without an inner `while` loop).
     * - Space Complexity: O(1) — Constant space (alphabet size Σ = 26).
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(1) (fixed `int[26]` array).
     */
    public int numberOfSpecialSubstrings_Optimal(String s) {
        int[] lastSeen = new int[26];
        Arrays.fill(lastSeen, -1);
        int count = 0;
        int left = 0,right = 0,n = s.length();
        while (right < n) {
            int idx = s.charAt(right) - 'a';
            // Jump 'left' past the previous occurrence of this character if it lies in the current window
            left = Math.max(left, lastSeen[idx] + 1);
            lastSeen[idx] = right;
            // All substrings ending at 'right' with start index in [left, right] are special
            count += (right - left + 1);
        }
        return count;
    }
// using freq in the map
    public static int countSubarray(String s){
        int l=0,r=0,n=s.length();
        int count = 0;
        // char , freq
        Map<Character,Integer> map = new HashMap<>();
        while (r < n){
            map.put(s.charAt(r),map.getOrDefault(s.charAt(r),0)+1);
            while (map.get(s.charAt(r)) > 1){
                map.put(s.charAt(l),map.get(s.charAt(l)) - 1);
                if(map.get(s.charAt(l)) <= 0){
                    map.remove(s.charAt(l));
                }
                l++;
            }
            count += r-l+1;
            r++;
        }
        return count;
    }


    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Nested Loops with Bitmask Early Termination)
     * =============================================================================================
     *
     * Detailed Intuition:
     * The "Think it" baseline: fix every possible starting index `i` and expand the ending index
     * `j` to the right. Track seen characters using a 32-bit integer `mask` (since there are only
     * 26 lowercase letters, bit `0..25` represents `'a'..'z'`). As soon as a character's bit is
     * already set in `mask`, break out of the inner loop immediately—no longer substring starting
     * at `i` can be special.
     *
     * Transition to Optimal:
     * In Brute Force, moving from `i` to `i + 1` discards the bitmask and re-scans up to 26
     * characters. Sliding Window preserves the valid window state and advances `right` strictly
     * forward in a single pass.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N * min(N, Σ)) — For an unbounded alphabet, this is O(N^2). For the
     *   fixed lowercase English alphabet (Σ = 26), the inner loop runs at most 26 times per `i`,
     *   making it O(26 * N) = O(N) in practice, though with a much higher constant factor than Phase 1.
     * - Space Complexity: O(1) — Constant space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(1) (only primitive `int` bitmask used).
     */
    public int numberOfSpecialSubstrings_BruteForce(String s) {
        int n = s.length();

        // Use Java 8 Stream API to sum valid substrings starting at each index i
        return IntStream.range(0, n)
                .map(i -> {
                    int mask = 0;
                    int localCount = 0;
                    for (int j = i; j < n; j++) {
                        int bit = 1 << (s.charAt(j) - 'a');
                        if ((mask & bit) != 0) {
                            break; // Duplicate found; no further extension from i is valid
                        }
                        mask |= bit;
                        localCount++;
                    }
                    return localCount;
                })
                .sum();
    }

    /**
     * =============================================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Classic Sliding Window with Frequency Array)
     * =============================================================================================
     *
     * Detailed Intuition:
     * The textbook two-pointer sliding window template using a character frequency array
     * `freq[26]`. Whenever adding `s.charAt(right)` causes its frequency to become `2`, we shrink
     * the window from the left step-by-step (decrementing frequencies) until the duplicate is
     * removed (`freq[idx] == 1`).
     *
     * Comparison with Phase 1:
     * This approach visits each character at most twice (once by `right`, once by `left`), whereas
     * Phase 1's `lastSeen` direct jump visits each character strictly once. However, this frequency
     * template generalizes more easily to problems allowing "at most K occurrences" of a character.
     *
     * Complexity Analysis:
     * - Time Complexity: O(N) — Both `left` and `right` traverse the string at most once (up to 2N
     *   operations).
     * - Space Complexity: O(1) — Constant space.
     *   - Auxiliary Stack Space: O(1) (no recursion).
     *   - Heap Space: O(1) (fixed `int[26]` frequency array).
     */
    public int numberOfSpecialSubstrings_FrequencyWindow(String s) {
        int[] freq = new int[26];
        int count = 0;
        int left = 0;

        for (int right = 0; right < s.length(); right++) {
            int rightIdx = s.charAt(right) - 'a';
            freq[rightIdx]++;

            // Shrink window from the left until the duplicate character is removed
            while (freq[rightIdx] > 1) {
                freq[s.charAt(left) - 'a']--;
                left++;
            }

            count += (right - left + 1);
        }

        return count;
    }

    /**
     * =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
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
        CountSubstringsWithoutRepeatingCharacter solver = new CountSubstringsWithoutRepeatingCharacter();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (All Unique)", "abcd", 10),
                new TestCase("Example 2 (All Identical)", "ooo", 3),
                new TestCase("Example 3 (Alternating)", "abab", 7),
                new TestCase("Single Character Edge Case", "z", 1),
                new TestCase("Empty String Edge Case", "", 0),
                new TestCase("Prompt Example (pop)", "pop", 5), // "p","o","p","po","op"
                new TestCase("Duplicate at Boundaries", "abcda", 14), // 15 total - 1 ("abcda")
                new TestCase("Full 26-Letter Alphabet", "abcdefghijklmnopqrstuvwxyz", 351) // 26 * 27 / 2
        );

        System.out.println("=== Running Count Substrings Without Repeating Character Test Suite ===\n");

        boolean allPassed = testCases.stream().allMatch(tc -> {
            int resOptimal = solver.numberOfSpecialSubstrings_Optimal(tc.s);
            int resBrute = solver.numberOfSpecialSubstrings_BruteForce(tc.s);
            int resFreq = solver.numberOfSpecialSubstrings_FrequencyWindow(tc.s);

            boolean passed = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resFreq == tc.expected);

            System.out.printf("[%s] %s | s=\"%s\"%n",
                    passed ? "PASS" : "FAIL", tc.name, tc.s);
            System.out.printf("   Expected: %d | Optimal: %d | BruteForce: %d | FreqWindow: %d%n",
                    tc.expected, resOptimal, resBrute, resFreq);

            return passed;
        });

        System.out.println("\n=== Overall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED") + " ===");
    }
}
