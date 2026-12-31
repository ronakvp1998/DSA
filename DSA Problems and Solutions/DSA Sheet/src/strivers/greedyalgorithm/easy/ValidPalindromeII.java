package strivers.greedyalgorithm.easy;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 680. Valid Palindrome II
 * ============================================================================
 *
 * [PROBLEM STATEMENT]
 * Given a string s, return true if the s can be palindrome after deleting at
 * most one character from it.
 *
 * [INPUT / OUTPUT FORMAT]
 * - Input:  String s (lowercase English letters)
 * - Output: boolean (true if s can become a palindrome with <= 1 deletion, else false)
 *
 * [CONSTRAINTS]
 * - 1 <= s.length <= 10^5
 * - s consists of lowercase English letters.
 *
 * [EXAMPLES]
 * Example 1:
 *   Input:  s = "aba"
 *   Output: true
 *   Explanation: Already a palindrome (0 deletions needed).
 *
 * Example 2:
 *   Input:  s = "abca"
 *   Output: true
 *   Explanation: You could delete the character 'c' (or 'b').
 *
 * Example 3:
 *   Input:  s = "abc"
 *   Output: false
 *   Explanation: Deleting any single character leaves "ab", "ac", or "bc",
 *   none of which is a palindrome.
 *
 * [CORE GREEDY INSIGHT]
 * Use two pointers starting at both ends (`left = 0`, `right = n - 1`).
 * As long as `s.charAt(left) == s.charAt(right)`, those outer characters match
 * and can never be the cause of a mismatch—keep moving inward.
 *
 * The VERY FIRST time `s.charAt(left) != s.charAt(right)`, we are forced to use
 * our single allowed deletion on either `s[left]` or `s[right]`:
 *   - Option A: Skip `left`  -> check if `s[left + 1 ... right]` is a strict palindrome.
 *   - Option B: Skip `right` -> check if `s[left ... right - 1]` is a strict palindrome.
 * If neither remaining substring is a strict palindrome, no single deletion can
 * save the string. This is a Greedy Two-Pointer problem (Non-DP).
 */
public class ValidPalindromeII {

    /*
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Greedy Two Pointers)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * We scan inward from both ends using `left` and `right`.
     * - If all pairs match until `left >= right`, the string is already a
     *   palindrome (0 deletions used) -> return true.
     * - On the first mismatch (`s.charAt(left) != s.charAt(right)`), we consume
     *   our 1 allowed deletion by branching into two strict palindrome checks:
     *   `isStrictPalindrome(s, left + 1, right)` OR `isStrictPalindrome(s, left, right - 1)`.
     * - Because at most one deletion is allowed, we never branch more than once.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N)
     *   The main loop visits each character at most once. On the first mismatch,
     *   we run at most two linear scans over the remaining unvisited substring.
     *   Total character comparisons <= 2N -> O(N).
     * - Space Complexity: O(1)
     *   - Auxiliary Stack Space: O(1) (iterative, no recursion)
     *   - Auxiliary Heap Space:  O(1) (no substring allocations; only index pointers)
     */
    public boolean validPalindromeOptimal(String s) {
        int left = 0;
        int right = s.length() - 1;

        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) {
                return isStrictPalindrome(s, left + 1, right)
                        || isStrictPalindrome(s, left, right - 1);
            }
            left++;
            right--;
        }

        return true;
    }

    private boolean isStrictPalindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    /*
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Try Deleting Every Index)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * The "Think it" stage: Directly simulate the problem statement.
     * 1. Check if the original string `s` is already a palindrome (0 deletions).
     * 2. Otherwise, for every index `skipIdx` from `0` to `n - 1`, check if the
     *    string formed by skipping `skipIdx` is a palindrome.
     *
     * Using an index-skipping helper avoids O(N) string concatenation overhead
     * per iteration while keeping the O(N^2) time complexity clear.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N^2)
     *   In the worst case (e.g., invalid palindrome), we test N candidate
     *   deletions, each taking up to O(N) time to verify. Will TLE for N = 10^5.
     * - Space Complexity: O(1)
     *   - Auxiliary Stack Space: O(1)
     *   - Auxiliary Heap Space:  O(1) (skip-index scan avoids creating new Strings).
     */
    public boolean validPalindromeBruteForce(String s) {
        if (isStrictPalindrome(s, 0, s.length() - 1)) {
            return true;
        }

        return IntStream.range(0, s.length())
                .anyMatch(skipIdx -> isPalindromeSkippingIndex(s, skipIdx));
    }

    private boolean isPalindromeSkippingIndex(String s, int skipIdx) {
        int left = 0;
        int right = s.length() - 1;

        while (left < right) {
            if (left == skipIdx) {
                left++;
                continue;
            }
            if (right == skipIdx) {
                right--;
                continue;
            }
            if (s.charAt(left) != s.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }

        return true;
    }

    /*
     * ========================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Generalized Recursive Two Pointers for <= K)
     * ========================================================================
     *
     * [DETAILED INTUITION]
     * Transition from Optimal: What if an interviewer follows up with:
     * "How would you modify your solution to allow at most K deletions?"
     *
     * We can parameterize the remaining deletion budget `deletionsLeft`:
     * - Base case: `left >= right` -> return true.
     * - If `s.charAt(left) == s.charAt(right)` -> recurse inward `(left + 1, right - 1, deletionsLeft)`.
     * - If mismatch and `deletionsLeft == 0` -> return false.
     * - If mismatch and `deletionsLeft > 0` -> branch on skipping `left` or `right`
     *   with `deletionsLeft - 1`.
     *
     * Note: For `k = 1`, branching occurs at most once, so time stays O(N).
     * For large `k`, overlapping subproblems emerge and memoization (DP) is needed.
     *
     * [COMPLEXITY ANALYSIS]
     * - Time Complexity:  O(N) for k = 1 (generalizes to O(2^k * N) without memo)
     * - Space Complexity: O(N)
     *   - Auxiliary Stack Space: O(N) (recursion depth reaches up to N / 2 frames;
     *     note that for N = 10^5, deep recursion may risk StackOverflowError on
     *     default JVM stack sizes, making Phase 1 strictly preferred in production).
     *   - Auxiliary Heap Space:  O(1)
     */
    public boolean validPalindromeRecursiveK(String s) {
        return canBePalindrome(s, 0, s.length() - 1, 1);
    }

    private boolean canBePalindrome(String s, int left, int right, int deletionsLeft) {
        if (left >= right) {
            return true;
        }
        if (s.charAt(left) == s.charAt(right)) {
            return canBePalindrome(s, left + 1, right - 1, deletionsLeft);
        }
        if (deletionsLeft == 0) {
            return false;
        }
        return canBePalindrome(s, left + 1, right, deletionsLeft - 1)
                || canBePalindrome(s, left, right - 1, deletionsLeft - 1);
    }

    /*
     * ========================================================================
     * TESTING SUITE
     * ========================================================================
     */
    private static class TestCase {
        final String name;
        final String input;
        final boolean expected;

        TestCase(String name, String input, boolean expected) {
            this.name = name;
            this.input = input;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        ValidPalindromeII solver = new ValidPalindromeII();

        List<TestCase> testCases = Arrays.asList(
                new TestCase("Example 1 (Already palindrome)",         "aba",     true),
                new TestCase("Example 2 (Delete 1 char in middle)",    "abca",    true),
                new TestCase("Example 3 (Needs > 1 deletion)",         "abc",     false),
                new TestCase("Single character (min constraint)",      "a",       true),
                new TestCase("Two distinct chars (delete either)",     "ab",      true),
                new TestCase("Two identical chars",                    "aa",      true),
                new TestCase("Delete first character",                 "xaba",    true),
                new TestCase("Delete last character",                  "abax",    true),
                new TestCase("Only right-skip branch succeeds",        "aguokepatgbnvfqmgmlcupuufxoohdfpgjdmysgvhmvffcnqxjjxqncffvmhvgsymdjgpfdhooxfuupuculmgmqfvnbgtapekouga", true),
                new TestCase("All identical characters",               "zzzzzz",  true),
                new TestCase("Two mismatches (must fail)",             "abcdefa", false)
        );

        System.out.println("Running Test Suite for LeetCode 680...\n");

        boolean allPassed = IntStream.range(0, testCases.size()).allMatch(idx -> {
            TestCase tc = testCases.get(idx);
            boolean resOptimal    = solver.validPalindromeOptimal(tc.input);
            boolean resBruteForce = solver.validPalindromeBruteForce(tc.input);
            boolean resRecursive  = solver.validPalindromeRecursiveK(tc.input);

            boolean passed = (resOptimal == tc.expected)
                    && (resBruteForce == tc.expected)
                    && (resRecursive == tc.expected);

            System.out.printf("Test %2d [%s]: %s%n", idx + 1, tc.name, passed ? "PASS" : "FAIL");
            if (!passed) {
                System.out.printf("   Expected: %b | Optimal: %b, BruteForce: %b, RecursiveK: %b%n",
                        tc.expected, resOptimal, resBruteForce, resRecursive);
            }
            return passed;
        });

        System.out.println("\nOverall Result: " + (allPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
    }
}
