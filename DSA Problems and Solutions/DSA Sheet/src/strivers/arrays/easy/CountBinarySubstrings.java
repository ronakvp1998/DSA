package strivers.arrays.easy;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * LEETCODE 696: COUNT BINARY SUBSTRINGS
 * =================================================================================================
 *
 * 1. HEADER & PROBLEM CONTEXT
 * -------------------------------------------------------------------------------------------------
 * Problem Statement:
 * Given a binary string s, return the number of non-empty substrings that have the same number
 * of 0's and 1's, and all the 0's and all the 1's in these substrings are grouped consecutively.
 *
 * Substrings that occur multiple times are counted the number of times they occur.
 *
 * Input Format:
 * - A binary string `s` consisting solely of characters '0' and '1'.
 *
 * Output Format:
 * - An integer representing the total count of valid binary substrings.
 *
 * Constraints:
 * - 1 <= s.length <= 10^5
 * - s[i] is either '0' or '1'.
 *
 * Examples:
 *
 * Example 1:
 *   Input:  s = "00110011"
 *   Output: 6
 *   Explanation: There are 6 substrings that have equal number of consecutive 1's and 0's:
 *                "0011", "01", "1100", "10", "0011", and "01".
 *                Notice that some of these substrings repeat and are counted the number of times
 *                they occur. Also, "00110011" is not a valid substring because all the 0's (and
 *                1's) are not grouped together.
 *
 * Example 2:
 *   Input:  s = "10101"
 *   Output: 4
 *   Explanation: There are 4 substrings: "10", "01", "10", "01" that have equal number of
 *                consecutive 1's and 0's.
 *
 * Conceptual Note (Non-DP Classification):
 * This is a Linear Scan / Run-Length Encoding / Two Pointers problem rather than a Dynamic
 * Programming problem. Every valid substring straddles a single boundary between a contiguous
 * block of '0's and a contiguous block of '1's. If two adjacent blocks have lengths L1 and L2,
 * they contribute exactly min(L1, L2) valid substrings.
 * =================================================================================================
 */
public class CountBinarySubstrings {


    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH 1 (Run-Length Encoding List + Java 8 Stream API)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Transitioning from Brute Force to Linear Time: instead of re-scanning from each index, we
     * first convert the string into a list of consecutive group sizes (Run-Length Encoding).
     *   Example: "00110011" -> [2, 2, 2, 2]
     *
     * Once we have the `groups` list, the problem reduces to summing `Math.min(groups[i], groups[i+1])`
     * for all adjacent pairs. This separates the parsing logic from the aggregation logic and
     * lends itself cleanly to Java 8's `IntStream` API.
     *
     * Note: Phase 1 (Optimal) is the direct space-optimized evolution of this approach, eliminating
     * the O(N) `groups` list by computing the sum on the fly.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length(). One pass to build `groups`, one pass to sum.
     * - Space Complexity: O(N) total.
     *     * Auxiliary Stack Space: O(1) (iterative + stream pipeline).
     *     * Heap Space:            O(N) in the worst case (e.g., "010101..."), where `groups` stores
     *                              up to N Integer objects.
     */
    public static int countBinarySubstringsGroupedStreams(String s) {
        if (s == null || s.length() < 2) {
            return 0;
        }

        List<Integer> groups = new ArrayList<>();
        int count = 1;

        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == s.charAt(i - 1)) {
                count++;
            } else {
                groups.add(count);
                count = 1;
            }
        }
        groups.add(count);

        // Java 8 Stream API: sum min(groups[i], groups[i + 1]) across all adjacent pairs
        return IntStream.range(0, groups.size() - 1)
                .map(i -> Math.min(groups.get(i), groups.get(i + 1)))
                .sum();
    }

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH (Linear Scan with O(1) Space / On-the-Fly Run-Length Tracking)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Any valid substring must consist of `k` consecutive characters of one type immediately
     * followed by `k` consecutive characters of the other type (e.g., "000111" or "1100").
     *
     * If we compress the string into lengths of consecutive identical characters:
     *   Example: "00110011" -> groups of lengths [2, 2, 2, 2]
     *   Example: "00011"    -> groups of lengths [3, 2]
     *
     * Between any two adjacent groups of lengths `prevRun` and `currRun`, the number of valid
     * substrings that can be formed is `Math.min(prevRun, currRun)`.
     *   - For "00011" (prevRun = 3, currRun = 2): we can form "01" and "0011" -> min(3, 2) = 2.
     *
     * Since we only ever need the length of the immediately preceding group (`prevRunLength`)
     * and the current group (`currRunLength`), we do not need to store the entire array of group
     * lengths. We simply maintain two integer counters in a single pass.
     *
     * Steps:
     * 1. Initialize `prevRunLength = 0`, `currRunLength = 1`, and `totalCount = 0`.
     * 2. Iterate `i` from 1 to `s.length() - 1`:
     *    - If `s.charAt(i) == s.charAt(i - 1)`, increment `currRunLength`.
     *    - Otherwise, a group boundary is reached: add `Math.min(prevRunLength, currRunLength)`
     *      to `totalCount`, shift `prevRunLength = currRunLength`, and reset `currRunLength = 1`.
     * 3. After the loop ends, add the final pair `Math.min(prevRunLength, currRunLength)`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length(). We perform a single linear pass over `s`.
     * - Space Complexity: O(1) total.
     *     * Auxiliary Stack Space: O(1) (iterative, no recursion).
     *     * Heap Space:            O(1) (only primitive integer variables used).
     */
    public static int countBinarySubstringsOptimal(String s) {
        if (s == null || s.length() < 2) {
            return 0;
        }

        int prevRunLength = 0;
        int currRunLength = 1;
        int totalCount = 0;

        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == s.charAt(i - 1)) {
                currRunLength++;
            } else {
                totalCount += Math.min(prevRunLength, currRunLength);
                prevRunLength = currRunLength;
                currRunLength = 1;
            }
        }

        // Account for the last two consecutive groups after the loop terminates
        return totalCount + Math.min(prevRunLength, currRunLength);
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH (The "Think It" Stage - Anchor Every Starting Index)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Before noticing the run-length compression insight from Phase 1, the most direct way to
     * solve this is to treat every index `i` as the potential start of a valid substring.
     *
     * Starting at index `i`:
     * 1. Count how many consecutive characters match `s.charAt(i)` (`firstGroupCount`).
     * 2. Immediately after the first character flip, count how many consecutive characters match
     *    the opposite character (`secondGroupCount`).
     * 3. As soon as `secondGroupCount == firstGroupCount`, we have found the unique valid
     *    substring starting at `i`. (There can be at most one valid substring starting at `i`
     *    because the length of the first group is fixed once the character flips).
     *
     * Why this is suboptimal:
     * For strings with long uniform runs (e.g., "0000000000..."), the inner loop re-scans the
     * same characters repeatedly, degrading to quadratic time and causing Time Limit Exceeded
     * (TLE) for N = 10^5.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2) in the worst case (e.g., a string of all '0's), where N = s.length().
     * - Space Complexity: O(1) total.
     *     * Auxiliary Stack Space: O(1) (iterative).
     *     * Heap Space:            O(1) (only primitive variables).
     */
    public static int countBinarySubstringsBruteForce(String s) {
        if (s == null || s.length() < 2) {
            return 0;
        }

        int n = s.length();
        int totalCount = 0;

        for (int i = 0; i < n; i++) {
            char firstChar = s.charAt(i);
            int j = i;
            int firstGroupCount = 0;

            // Count consecutive characters of the first group
            while (j < n && s.charAt(j) == firstChar) {
                firstGroupCount++;
                j++;
            }

            // Count consecutive characters of the second (opposite) group
            int secondGroupCount = 0;
            while (j < n && s.charAt(j) != firstChar && secondGroupCount < firstGroupCount) {
                secondGroupCount++;
                j++;
            }

            // Valid substring found if the second group matched the first group's length
            if (secondGroupCount == firstGroupCount) {
                totalCount++;
            }
        }

        return totalCount;
    }

    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH 2 (Two Pointers - Expand Around Transition Centers)
     * =============================================================================================
     *
     * Detailed Intuition:
     * Every valid binary substring has a unique "center" where a '0' meets a '1' (either "01"
     * or "10"). Similar to the "Expand Around Center" technique used in Longest Palindromic
     * Substring, we can locate every transition boundary `s[i] != s[i + 1]` and expand two
     * pointers (`left` moving backward, `right` moving forward) as long as `s[left]` matches
     * the left-side character and `s[right]` matches the right-side character.
     *
     * Each valid expansion step corresponds to one distinct valid substring.
     *
     * Why this is still O(N) Time:
     * Even though there is a nested `while` loop, each character in the string can be visited
     * at most twice during expansions (once when expanding leftward from the transition on its
     * right, and once when expanding rightward from the transition on its left).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = s.length(). Each index is visited at most 3 times total.
     * - Space Complexity: O(1) total.
     *     * Auxiliary Stack Space: O(1) (iterative).
     *     * Heap Space:            O(1) (only primitive pointer variables).
     */
    public static int countBinarySubstringsExpandCenter(String s) {
        if (s == null || s.length() < 2) {
            return 0;
        }

        int n = s.length();
        int totalCount = 0;

        for (int i = 0; i < n - 1; i++) {
            // Identify a transition center ("01" or "10")
            if (s.charAt(i) != s.charAt(i + 1)) {
                char leftChar = s.charAt(i);
                char rightChar = s.charAt(i + 1);
                int left = i;
                int right = i + 1;

                // Expand outward while characters remain grouped consecutively
                while (left >= 0 && right < n
                        && s.charAt(left) == leftChar
                        && s.charAt(right) == rightChar) {
                    totalCount++;
                    left--;
                    right++;
                }
            }
        }

        return totalCount;
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        String[] testInputs = {
                "00110011",     // Example 1: Standard symmetric groups -> 6
                "10101",        // Example 2: Alternating characters -> 4
                "0",            // Edge case: Single character '0' -> 0
                "1",            // Edge case: Single character '1' -> 0
                "00000",        // Edge case: All identical characters -> 0
                "11111",        // Edge case: All identical characters -> 0
                "01",           // Edge case: Minimal valid string -> 1
                "00011",        // Asymmetric groups -> 2 ("01", "0011")
                "00110",        // Mixed groups -> 3 ("0011", "01", "10")
                "11100011100"   // Larger multi-group case -> min(3,3)+min(3,3)+min(3,2) = 8
        };

        int[] expectedOutputs = {6, 4, 0, 0, 0, 0, 1, 2, 3, 8};

        System.out.println("Running Test Suite for LeetCode 696: Count Binary Substrings...\n");

        boolean allPassed = IntStream.range(0, testInputs.length).allMatch(i -> {
            String input = testInputs[i];
            int expected = expectedOutputs[i];

            int resOptimal = countBinarySubstringsOptimal(input);
            int resBrute   = countBinarySubstringsBruteForce(input);
            int resStreams = countBinarySubstringsGroupedStreams(input);
            int resExpand  = countBinarySubstringsExpandCenter(input);

            boolean passed = (resOptimal == expected)
                    && (resBrute == expected)
                    && (resStreams == expected)
                    && (resExpand == expected);

            System.out.printf("Test %2d | Input: %-12s | Expected: %2d | Optimal: %2d | Brute: %2d | Streams: %2d | Expand: %2d | %s%n",
                    i + 1, "\"" + input + "\"", expected, resOptimal, resBrute, resStreams, resExpand,
                    passed ? "PASS" : "FAIL");

            return passed;
        });

        System.out.println("\nOverall Test Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}
