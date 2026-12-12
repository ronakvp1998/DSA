package strivers.slidingwind2pointer.count;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem Statement: Substrings with K Distinct
 * Difficulty: Medium
 *
 * You are given a string s consisting of lowercase characters and an integer k.
 * You have to count all possible substrings that have exactly k distinct characters.
 *
 * Input Format:
 * - A string s consisting of lowercase English letters ('a' - 'z').
 * - An integer k representing the exact number of distinct characters required.
 *
 * Output Format:
 * - A long integer representing the total count of substrings with exactly k distinct characters.
 *   (Note: Although some platforms declare the return type as int, with |s| <= 10^6, the maximum
 *   number of substrings is N * (N + 1) / 2 ≈ 5 * 10^11, which overflows a 32-bit signed int.
 *   We use 'long' here to prevent integer overflow.)
 *
 * Examples:
 * -------------------------------------------------------------------------------------------------
 * Example 1:
 *   Input:  s = "abc", k = 2
 *   Output: 2
 *   Explanation: Possible substrings are ["ab", "bc"].
 *
 * Example 2:
 *   Input:  s = "aba", k = 2
 *   Output: 3
 *   Explanation: Possible substrings are ["ab", "ba", "aba"].
 *
 * Example 3:
 *   Input:  s = "aa", k = 1
 *   Output: 3
 *   Explanation: Possible substrings are ["a", "a", "aa"].
 *
 * Constraints:
 * - 1 <= s.length() <= 10^6
 * - 1 <= k <= 26
 *
 * Problem Classification:
 * - Non-DP Problem (Sliding Window / Two Pointers / Frequency Counting).
 * - Because the constraint |s| <= 10^6 requires an O(N) or O(N log N) solution, any O(N^2)
 *   approach will result in a Time Limit Exceeded (TLE).
 * =================================================================================================
 */
public class SubstringsWithKDistinctCharacter {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Sliding Window: atMost(k) - atMost(k - 1))
     * =============================================================================================
     *
     * Detailed Intuition:
     * - A standard two-pointer sliding window struggles to directly count substrings with "EXACTLY k"
     *   distinct characters because expanding the right pointer or shrinking the left pointer can
     *   skip valid overlapping substrings.
     * - However, counting substrings with "AT MOST k" distinct characters is monotonic:
     *   If a window s[left..right] has <= k distinct characters, then ALL substrings ending at
     *   'right' and starting anywhere from 'left' to 'right' also have <= k distinct characters.
     *   The number of such substrings ending at 'right' is exactly (right - left + 1).
     * - By the Principle of Inclusion-Exclusion:
     *       Exactly(k) = AtMost(k) - AtMost(k - 1)
     * - Since the input is restricted to lowercase English letters ('a' - 'z'), we use a fixed-size
     *   int[26] frequency array instead of a HashMap to eliminate boxing/unboxing and hashing overhead.
     *
     * Steps:
     * 1. Handle edge cases: if s is null, empty, or k <= 0, return 0.
     * 2. Compute countAtMost(s, k) and subtract countAtMost(s, k - 1).
     * 3. Inside countAtMost(s, limit):
     *    a. Expand 'right' from 0 to n - 1, incrementing frequency of s[right].
     *    b. If frequency transitions from 0 to 1, increment 'distinct'.
     *    c. While 'distinct' > limit, decrement frequency of s[left], decrement 'distinct' if
     *       frequency drops to 0, and advance 'left'.
     *    d. Add (right - left + 1) to total count.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length().
     *                     Each pointer ('left' and 'right') traverses the string at most once per
     *                     helper call. Two passes -> O(2N) = O(N).
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) for the fixed-size int[26] array.
     *                     - Stack Space: O(1) constant call stack depth (iterative).
     */
    public static long countSubstringsOptimal(String s, int k) {
        if (s == null || s.isEmpty() || k <= 0) {
            return 0L;
        }
        return countAtMostKDistinct(s, k) - countAtMostKDistinct(s, k - 1);
    }

    private static long countAtMostKDistinct(String s, int limit) {
        if (limit <= 0) {
            return 0L;
        }

        int[] freq = new int[26];
        int left = 0,right=0;
        int distinct = 0;
        long count = 0L;
        int n = s.length();

        while (right < n) {
            int rightIdx = s.charAt(right) - 'a';
            if (freq[rightIdx] == 0) {
                distinct++;
            }
            freq[rightIdx]++;
            while (distinct > limit) {
                int leftIdx = s.charAt(left) - 'a';
                freq[leftIdx]--;
                if (freq[leftIdx] == 0) {
                    distinct--;
                }
                left++;
            }
            // All substrings ending at 'right' with start index in [left, right] are valid
            count += (right - left + 1);
            right++;
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH ("Think It" Stage - Nested Loops with Early Pruning)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Before optimizing to linear time, the most direct way to think about the problem is to
     *   enumerate every possible starting index 'i' and expand an ending index 'j' from 'i' to n - 1.
     * - For each starting index 'i', we track which characters have appeared in s[i..j] using a
     *   boolean[26] array and a 'distinct' counter.
     * - Pruning Optimization: As soon as 'distinct' exceeds k, no further extension of 'j' for the
     *   current 'i' can ever have exactly k distinct characters, so we break out of the inner loop.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2) in the worst case (e.g., all characters are identical and k = 1,
     *                     causing the inner loop to run to completion for every 'i').
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) for the fixed-size boolean[26] array reused/allocated
     *                       per outer iteration (constant size 26).
     *                     - Stack Space: O(1) iterative execution.
     */
    public static long countSubstringsBruteForce(String s, int k) {
        if (s == null || s.isEmpty() || k <= 0) {
            return 0L;
        }

        long count = 0L;
        int n = s.length();

        for (int i = 0; i < n; i++) {
            boolean[] seen = new boolean[26];
            int distinct = 0;

            for (int j = i; j < n; j++) {
                int charIdx = s.charAt(j) - 'a';
                if (!seen[charIdx]) {
                    seen[charIdx] = true;
                    distinct++;
                }

                if (distinct == k) {
                    count++;
                } else if (distinct > k) {
                    // Pruning: adding more characters can only keep or increase distinct count
                    break;
                }
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH (Single-Pass Three-Pointer Sliding Window)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Transition from Phase 1: Phase 1 performs two full passes over the string (one for k,
     *   one for k - 1). Can we compute the exact answer in a SINGLE pass?
     * - Yes! For every ending index 'right', we maintain TWO left pointers simultaneously:
     *     1. 'leftFar':  The leftmost index such that s[leftFar..right] has exactly k distinct chars.
     *     2. 'leftNear': The rightmost index such that s[leftNear..right] STILL has exactly k distinct
     *                    chars (meaning freq[s[leftNear]] == 1 within the window [leftNear..right]).
     * - Any substring starting at index 'i' where leftFar <= i <= leftNear and ending at 'right'
     *   is guaranteed to contain all k distinct characters of [leftNear..right] and no extras.
     * - Therefore, when distinct == k, we add (leftNear - leftFar + 1) to our answer in O(1).
     * - When distinct > k, we shrink 'leftNear' until distinct == k again, and snap 'leftFar'
     *   to 'leftNear' because all previous prefix positions are now invalid.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), single pass over the string. 'right' moves N times, and 'leftNear'
     *                     moves at most N times in total.
     * - Space Complexity: O(1) auxiliary space.
     *                     - Heap Space: O(1) for the fixed-size int[26] frequency array.
     *                     - Stack Space: O(1) iterative execution.
     */
    public static long countSubstringsThreePointer(String s, int k) {
        if (s == null || s.isEmpty() || k <= 0) {
            return 0L;
        }

        int[] freq = new int[26];
        int leftFar = 0;
        int leftNear = 0;
        int distinct = 0;
        long count = 0L;
        int n = s.length();

        for (int right = 0; right < n; right++) {
            int rightIdx = s.charAt(right) - 'a';
            if (freq[rightIdx] == 0) {
                distinct++;
            }
            freq[rightIdx]++;

            // If we exceed k distinct characters, shrink from leftNear until distinct == k
            if (distinct > k) {
                while (distinct > k) {
                    int leftIdx = s.charAt(leftNear) - 'a';
                    freq[leftIdx]--;
                    if (freq[leftIdx] == 0) {
                        distinct--;
                    }
                    leftNear++;
                }
                // All starting positions before the new leftNear are invalid
                leftFar = leftNear;
            }

            // If we have exactly k distinct characters, advance leftNear to the minimal valid window
            if (distinct == k) {
                while (freq[s.charAt(leftNear) - 'a'] > 1) {
                    freq[s.charAt(leftNear) - 'a']--;
                    leftNear++;
                }
                count += (leftNear - leftFar + 1);
            }
        }

        return count;
    }

    /**
     * =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH (HashMap-Based Sliding Window for General / Unicode Strings)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Transition from Phase 1: In interviews, a common follow-up is:
     *   "What if the string contains uppercase letters, digits, symbols, or full Unicode characters?"
     * - An int[26] array no longer works. Replacing it with a HashMap<Character, Integer> generalizes
     *   the atMost(k) - atMost(k - 1) sliding window to any arbitrary character set (or integer array).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N) average case (O(1) amortized HashMap get/put/remove per character).
     * - Space Complexity: O(min(N, K)) auxiliary space, where K is the number of distinct characters
     *                     allowed in the window (at most k + 1 entries in the map at any time).
     *                     - Heap Space: O(min(N, K)) for the HashMap entries.
     *                     - Stack Space: O(1) iterative execution.
     */
    public static long countSubstringsHashMap(String s, int k) {
        if (s == null || s.isEmpty() || k <= 0) {
            return 0L;
        }
        return countAtMostHashMap(s, k) - countAtMostHashMap(s, k - 1);
    }

    private static long countAtMostHashMap(String s, int limit) {
        if (limit <= 0) {
            return 0L;
        }

        Map<Character, Integer> freqMap = new HashMap<>();
        int left = 0;
        long count = 0L;

        for (int right = 0; right < s.length(); right++) {
            char rightChar = s.charAt(right);
            freqMap.merge(rightChar, 1, Integer::sum);

            while (freqMap.size() > limit) {
                char leftChar = s.charAt(left);
                freqMap.computeIfPresent(leftChar, (key, val) -> val == 1 ? null : val - 1);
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
     * Uses Java 8 Stream API to execute and validate all four implementations against standard,
     * boundary, and zero-value edge cases.
     */
    private static class TestCase {
        final String name;
        final String s;
        final int k;
        final long expected;

        TestCase(String name, String s, int k, long expected) {
            this.name = name;
            this.s = s;
            this.k = k;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1: Standard",       "abc",      2, 2L),
                new TestCase("Example 2: Overlapping",    "aba",      2, 3L),
                new TestCase("Example 3: All Identical",  "aa",       1, 3L),
                new TestCase("Single Character (k=1)",    "a",        1, 1L),
                new TestCase("k > Distinct Characters",   "abc",      4, 0L),
                new TestCase("k == Length (All Unique)",  "abcdef",   6, 1L),
                new TestCase("Complex Repeating",         "pqpqs",    2, 7L),
                new TestCase("Zero-Value Edge: k = 0",    "abc",      0, 0L),
                new TestCase("Zero-Value Edge: Empty s",  "",         1, 0L),
                new TestCase("All Identical (n=5, k=1)",  "aaaaa",    1, 15L)
        );

        System.out.println("Running Substrings with K Distinct Test Suite...\n");

        long passedCount = testCases.stream().filter(tc -> {
            long resOptimal      = countSubstringsOptimal(tc.s, tc.k);
            long resBrute        = countSubstringsBruteForce(tc.s, tc.k);
            long resThreePointer = countSubstringsThreePointer(tc.s, tc.k);
            long resHashMap      = countSubstringsHashMap(tc.s, tc.k);

            boolean allMatch = (resOptimal == tc.expected)
                    && (resBrute == tc.expected)
                    && (resThreePointer == tc.expected)
                    && (resHashMap == tc.expected);

            System.out.printf("[%s] %-26s | s=\"%s\", k=%d | Expected=%d | Opt=%d, Brute=%d, 3Ptr=%d, Map=%d%n",
                    allMatch ? "PASS" : "FAIL",
                    tc.name, tc.s, tc.k, tc.expected,
                    resOptimal, resBrute, resThreePointer, resHashMap);

            return allMatch;
        }).count();

        System.out.printf("%nSummary: %d / %d test cases passed.%n", passedCount, testCases.size());
    }
}