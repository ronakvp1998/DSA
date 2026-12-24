package strivers.arrays.medium;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * =================================================================================================
 *                              CAN PALINDROME BE FORMED?
 *                       (LeetCode 266 - Palindrome Permutation Variant)
 * =================================================================================================
 *
 * 1. HEADER & PROBLEM CONTEXT
 * -------------------------------------------------------------------------------------------------
 * Problem Statement:
 *   Can palindrome be formed?
 *   Given a string, check if palindrome can be formed by rearranging its characters.
 *
 * Input Format:
 *   - A single String `s` (may be empty or null; general approaches support any UTF-16 char,
 *     while the Bitmask approach assumes lowercase English letters 'a' - 'z').
 *
 * Output Format:
 *   - A boolean: `true` if some permutation of `s` is a palindrome, `false` otherwise.
 *
 * Expected Complexity:
 *   - Time Complexity  : O(n), where n = s.length()
 *   - Space Complexity : O(n) (can be tightened to O(min(n, Sigma)) or O(1) for fixed alphabets)
 *
 * Constraints & Edge-Case Contracts:
 *   - 0 <= s.length() <= 10^5
 *   - Comparison is case-sensitive ('A' != 'a').
 *   - Empty string ("") -> true (vacuously reads the same forward and backward).
 *   - Single character ("x") -> true.
 *   - Null reference (null) -> false (no valid string exists).
 *
 * Examples:
 *   Example 1:
 *     Input  : s = "bangalore"
 *     Output : false
 *     Why    : Frequencies -> {a:2, b:1, e:1, g:1, l:1, n:1, o:1, r:1}.
 *              7 characters have odd frequencies (max allowed is 1).
 *
 *   Example 2:
 *     Input  : s = "abdybayd"
 *     Output : true
 *     Why    : Frequencies -> {a:2, b:2, d:2, y:2}.
 *              0 characters have odd frequencies. Can be rearranged as "abdyydba".
 *
 *   Example 3 (Odd-Length Valid Case):
 *     Input  : s = "carrace"
 *     Output : true
 *     Why    : Frequencies -> {a:2, c:2, r:2, e:1}.
 *              Exactly 1 character ('e') has an odd frequency, which sits at the center -> "racecar".
 *
 * Conceptual Visualization (Palindrome Symmetry & Parity Invariant):
 * -------------------------------------------------------------------------------------------------
 *   A palindrome mirrors every character on the left half with an identical character on the right:
 *
 *     Even length (n = 8, "abdybayd"):
 *       [ a | b | d | y ]  <-- mirror -->  [ y | d | b | a ]
 *       Every character MUST appear an EVEN number of times (oddCount == 0).
 *
 *     Odd length (n = 7, "carrace"):
 *       [ r | a | c ]  [ e ]  [ c | a | r ]
 *         left half    pivot    right half
 *       All paired characters appear EVEN times; ONLY ONE pivot character appears ODD times (oddCount == 1).
 *
 *   Mathematical Invariant:
 *     A string can be rearranged into a palindrome  <==>  count(chars with odd frequency) <= 1.
 *
 *   (Note: This is a Non-DP Combinatorial / Hashing problem, so DP progression is intentionally omitted.)
 * =================================================================================================
 */
public class PalindromePermutation {

    /**
     * =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — Single-Pass HashSet Parity Toggle (Recommended)
     * =============================================================================================
     *
     * Detailed Intuition:
     *   We do not actually need the exact frequency of each character—only its PARITY (even vs. odd).
     *   Think of a HashSet as a rack of light switches, one per unique character:
     *     - First time we see 'a'  -> switch flips ON  (add 'a' to set: count is odd).
     *     - Second time we see 'a' -> switch flips OFF (remove 'a' from set: count is even).
     *     - Third time we see 'a'  -> switch flips ON  (add 'a' back: count is odd).
     *   Because `Set.add(ch)` returns `false` if the element is already present, we can toggle parity
     *   in a single O(1) average-time pass with no second pass over a frequency table.
     *   At the end of the scan, the set holds ONLY the characters with odd frequencies.
     *   A palindrome can be formed if and only if `unpairedChars.size() <= 1`.
     *
     * Algorithm Steps:
     *   1. Handle null input safely (return false).
     *   2. Initialize an empty HashSet<Character> `unpairedChars`.
     *   3. Iterate through each character `ch` in `s`:
     *      a. Attempt `unpairedChars.add(ch)`.
     *      b. If it returns false (already present), remove `ch` to cancel out the pair.
     *   4. Return `unpairedChars.size() <= 1`.
     *
     * Complexity Analysis:
     *   - Time Complexity : O(n) — single linear pass; HashSet add/remove are O(1) amortized.
     *   - Space Complexity:
     *       * Heap Space            : O(min(n, Sigma)) <= O(n), where Sigma is the alphabet size
     *                                 (e.g., at most 26 for lowercase English, 128 for ASCII, 65,536 for UTF-16).
     *       * Auxiliary Stack Space : O(1) — strictly iterative, no recursion.
     */
    public static boolean canFormPalindromeOptimal(String s) {
        if (s == null) {
            return false;
        }

        Set<Character> unpairedChars = new HashSet<>();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (!unpairedChars.add(ch)) {
                unpairedChars.remove(ch);
            }
        }
        return unpairedChars.size() <= 1;
    }


    /**
     * =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — Java 8 Stream API (Declarative Frequency Counting)
     * =============================================================================================
     *
     * Detailed Intuition:
     *   Logical transition from Phase 1 (Imperative HashSet) to Functional Java 8:
     *   Rather than mutating a HashSet imperatively, we express the mathematical invariant directly
     *   as a declarative data pipeline:
     *     1. Stream the string's character code points (`s.chars()`).
     *     2. Group identical characters into a frequency map (`Collectors.groupingBy` + `counting`).
     *     3. Filter map values to retain only odd counts (`count % 2 != 0`).
     *     4. Assert that the total number of odd-frequency characters is <= 1.
     *   This is highly readable in production codebases and supports the full character set.
     *
     * Algorithm Steps:
     *   1. Handle null input safely (return false).
     *   2. Build frequency map via `s.chars().boxed().collect(groupingBy(..., counting()))`.
     *   3. Stream the frequency values, filter for odd counts, and count how many exist.
     *   4. Return `oddFrequencyCount <= 1`.
     *
     * Complexity Analysis:
     *   - Time Complexity : O(n) — O(n) to stream and populate HashMap + O(min(n, Sigma)) to count odd values.
     *   - Space Complexity:
     *       * Heap Space            : O(min(n, Sigma)) <= O(n) — for the frequency HashMap and boxed Integer/Long objects.
     *       * Auxiliary Stack Space : O(1) — fixed stream pipeline call frames.
     */
    public static boolean canFormPalindromeStreams(String s) {
        if (s == null) {
            return false;
        }

        long oddFrequencyCount = s.chars()
                .boxed()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .values()
                .stream()
                .filter(count -> count % 2 != 0)
                .count();

        return oddFrequencyCount <= 1;
    }

    /**
     * =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Backtracking All Permutations ("Think It" Stage)
     * =============================================================================================
     *
     * Detailed Intuition:
     *   Stepping back from the Phase 1 parity optimization to the literal definition of the problem:
     *   "Can a palindrome be formed by rearranging its characters?"
     *   The most direct, literal way to answer this is to actually generate every possible
     *   rearrangement (permutation) of the string using swap-based backtracking, and test each
     *   complete permutation with a two-pointer palindrome check. The moment any permutation is a
     *   palindrome, we short-circuit and return `true`.
     *
     *   Logical Gap (Why Phase 1 beats Phase 2):
     *     Constructing physical arrangements does exponential redundant work (n! permutations),
     *     whereas Phase 1 recognizes that order doesn't matter—only character count parity does.
     *
     * Algorithm Steps:
     *   1. Handle null (false) and length <= 1 (true).
     *   2. Convert `s` to a mutable `char[]` array.
     *   3. Recursively fix index `pos` by swapping `chars[pos]` with every `chars[i]` (i >= pos):
     *      a. Base case: when `pos == chars.length`, verify if `chars` is a palindrome.
     *      b. Recurse for `pos + 1`; if true, short-circuit immediately.
     *      c. Swap back (backtrack) to restore array state for the next branch.
     *   4. Return false if all n! permutations fail.
     *
     * Complexity Analysis:
     *   - Time Complexity : O(n * n!) — up to n! leaf permutations, each taking up to O(n) time
     *                       for the two-pointer palindrome check.
     *   - Space Complexity:
     *       * Heap Space            : O(n) — for the mutable `char[]` copy of the input string.
     *       * Auxiliary Stack Space : O(n) — recursion call stack reaches depth n.
     */
    public static boolean canFormPalindromeBruteForce(String s) {
        if (s == null) {
            return false;
        }
        if (s.length() <= 1) {
            return true;
        }
        char[] chars = s.toCharArray();
        return permuteAndCheck(chars, 0);
    }

    private static boolean permuteAndCheck(char[] chars, int pos) {
        if (pos == chars.length) {
            return isPalindrome(chars);
        }
        for (int i = pos; i < chars.length; i++) {
            swap(chars, pos, i);
            if (permuteAndCheck(chars, pos + 1)) {
                return true;
            }
            swap(chars, pos, i); // Backtrack
        }
        return false;
    }

    private static boolean isPalindrome(char[] chars) {
        int left = 0;
        int right = chars.length - 1;
        while (left < right) {
            if (chars[left++] != chars[right--]) {
                return false;
            }
        }
        return true;
    }

    private static void swap(char[] chars, int i, int j) {
        char temp = chars[i];
        chars[i] = chars[j];
        chars[j] = temp;
    }

    /**
     * =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — Bitmasking (O(1) Space Optimization for 'a' - 'z')
     * =============================================================================================
     *
     * Detailed Intuition:
     *   Logical transition from Phase 1 (HashSet):
     *   In Phase 1, each character only needed a single boolean state: EVEN (0) or ODD (1).
     *   If the input alphabet is constrained to lowercase English letters ('a' through 'z' = 26 chars),
     *   we don't need a HashSet object on the heap at all! A single 32-bit primitive `int` has 32 bits,
     *   which easily packs all 26 parity switches into 4 bytes of CPU register/stack memory:
     *     - Bit `k` (where `k = ch - 'a'`) stores the parity of that letter.
     *     - Toggling parity is simply XOR: `bitmask ^= (1 << k)`.
     *   Finally, "at most one character has odd frequency" translates to "at most one bit is set to 1"
     *   (i.e., `bitmask` is either 0 or a power of 2). Brian Kernighan's bit trick checks this in O(1):
     *     `(bitmask & (bitmask - 1)) == 0`
     *     - Example: bitmask = 00010000 (16) -> 16 & 15 = 00010000 & 00001111 = 0 -> true.
     *     - Example: bitmask = 00010100 (20) -> 20 & 19 = 00010100 & 00010011 = 16 != 0 -> false.
     *
     * Algorithm Steps:
     *   1. Handle null input safely (return false).
     *   2. Initialize `int bitmask = 0`.
     *   3. For each character `ch` in `s`:
     *      a. Validate `ch` is within `'a'..'z'`.
     *      b. Toggle its corresponding bit: `bitmask ^= (1 << (ch - 'a'))`.
     *   4. Return `(bitmask & (bitmask - 1)) == 0`.
     *
     * Complexity Analysis:
     *   - Time Complexity : O(n) — single linear scan with single-cycle bitwise operations.
     *   - Space Complexity:
     *       * Heap Space            : O(1) — zero heap allocations.
     *       * Auxiliary Stack Space : O(1) — single primitive 32-bit `int` variable.
     */
    public static boolean canFormPalindromeBitmask(String s) {
        if (s == null) {
            return false;
        }

        int bitmask = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < 'a' || ch > 'z') {
                throw new IllegalArgumentException(
                        "Bitmask approach supports lowercase 'a'-'z' only. Invalid char: '" + ch + "'");
            }
            bitmask ^= (1 << (ch - 'a'));
        }
        return (bitmask & (bitmask - 1)) == 0;
    }


    /**
     * =============================================================================================
     * PHASE 3C: ALTERNATIVE APPROACH — Sorting & Adjacent Pair Elimination
     * =============================================================================================
     *
     * Detailed Intuition:
     *   Logical transition from Phase 3B (Hashing) to Comparison-Based Grouping:
     *   What if hash tables are disallowed or hash collisions are a concern for arbitrary comparable
     *   tokens? Sorting brings identical characters directly next to each other.
     *   Once sorted (e.g., "abdybayd" -> "aabbddyy", "carrace" -> "aaccerr"), we walk left-to-right:
     *     - If `chars[i] == chars[i + 1]`, they form a valid mirror pair -> jump ahead by 2 (`i += 2`).
     *     - Otherwise, `chars[i]` is unpaired (an odd occurrence) -> increment `oddCount` and advance by 1.
     *   If `oddCount` ever exceeds 1, exit early with `false`.
     *
     * Algorithm Steps:
     *   1. Handle null input safely (return false).
     *   2. Copy string to `char[]` and sort it with `Arrays.sort(chars)`.
     *   3. Scan with pointer `i`, pairing equal neighbors (`i += 2`) and counting unmatched singles (`i += 1`).
     *   4. Return false immediately if `oddCount > 1`; otherwise return true after the scan.
     *
     * Complexity Analysis:
     *   - Time Complexity : O(n log n) — dominated by Dual-Pivot Quicksort (`Arrays.sort(char[])`);
     *                       the linear scan is O(n).
     *   - Space Complexity:
     *       * Heap Space            : O(n) — required to allocate `char[]` because Java `String` is immutable
     *                                 (would be O(1) heap space if input were already a mutable `char[]`).
     *       * Auxiliary Stack Space : O(log n) — recursion stack used internally by Dual-Pivot Quicksort.
     */
    public static boolean canFormPalindromeSorting(String s) {
        if (s == null) {
            return false;
        }

        char[] chars = s.toCharArray();
        Arrays.sort(chars);

        int oddCount = 0;
        int i = 0;
        while (i < chars.length) {
            if (i + 1 < chars.length && chars[i] == chars[i + 1]) {
                i += 2; // Valid symmetric pair consumed
            } else {
                oddCount++;
                if (oddCount > 1) {
                    return false;
                }
                i += 1;
            }
        }
        return true;
    }

    // =============================================================================================
    // 4. TESTING SUITE
    // =============================================================================================

    private static final class TestCase {
        final String name;
        final String input;
        final boolean expected;
        final boolean lowercaseOnly;
        final boolean runBruteForce;

        TestCase(String name, String input, boolean expected, boolean lowercaseOnly, boolean runBruteForce) {
            this.name = name;
            this.input = input;
            this.expected = expected;
            this.lowercaseOnly = lowercaseOnly;
            this.runBruteForce = runBruteForce;
        }
    }

    public static void main(String[] args) {
        List<TestCase> testCases = Arrays.asList(
                new TestCase("Ex1 (Given - False)",       "bangalore",          false, true,  true),
                new TestCase("Ex2 (Given - Even True)",   "abdybayd",           true,  true,  true),
                new TestCase("Odd-Length Valid",          "carrace",            true,  true,  true),
                new TestCase("Zero-Value: Empty String",  "",                   true,  true,  true),
                new TestCase("Zero-Value: Null Input",    null,                 false, true,  true),
                new TestCase("Single Character",          "z",                  true,  true,  true),
                new TestCase("Two Identical Chars",       "aa",                 true,  true,  true),
                new TestCase("Two Distinct Chars",        "ab",                 false, true,  true),
                new TestCase("All Same Odd Length",       "aaaaa",              true,  true,  true),
                new TestCase("Case Sensitivity Check",    "Aa",                 false, false, true),
                new TestCase("Symbols & Digits Valid",    "1!@2@!1",            true,  false, true),
                new TestCase("Long Valid String (n=27)",  "abcdefghijklmabcdefghijklmn", true, true, false),
                new TestCase("Long Invalid String (n=26)","abcdefghijklmnopqrstuvwxyz",  false, true, false)
        );

        System.out.printf("%-28s | %-8s | %-7s | %-7s | %-7s | %-7s | %-7s%n",
                "Test Case", "Expected", "Optimal", "BruteF", "Bitmask", "Streams", "Sorting");
        System.out.println("-----------------------------------------------------------------------------------------------");

        long failedCount = testCases.stream()
                .filter(tc -> !executeAndVerify(tc))
                .count();

        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.println(failedCount == 0
                ? "ALL " + testCases.size() + " TEST CASES PASSED ACROSS ALL APPLICABLE PHASES."
                : "FAILED TEST CASES: " + failedCount);
    }

    private static boolean executeAndVerify(TestCase tc) {
        boolean optimal = canFormPalindromeOptimal(tc.input);
        boolean streams = canFormPalindromeStreams(tc.input);
        boolean sorting = canFormPalindromeSorting(tc.input);

        Boolean bruteForce = tc.runBruteForce ? canFormPalindromeBruteForce(tc.input) : null;
        Boolean bitmask = tc.lowercaseOnly ? canFormPalindromeBitmask(tc.input) : null;

        boolean passed = (optimal == tc.expected)
                && (streams == tc.expected)
                && (sorting == tc.expected)
                && (bruteForce == null || bruteForce == tc.expected)
                && (bitmask == null || bitmask == tc.expected);

        System.out.printf("%-28s | %-8s | %-7s | %-7s | %-7s | %-7s | %-7s %s%n",
                tc.name,
                tc.expected,
                optimal,
                bruteForce == null ? "SKIP" : bruteForce,
                bitmask == null ? "N/A" : bitmask,
                streams,
                sorting,
                passed ? "[PASS]" : "[FAIL]");

        return passed;
    }
}
