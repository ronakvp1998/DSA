package strivers.string.easy;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.stream.Collectors;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: 1427. Perform String Shifts (Easy)
 * Topics:  Array, Math, String
 *
 * Exact Problem Statement:
 * You are given a string s containing lowercase English letters, and a matrix shift, where
 * shift[i] = [direction, amount]:
 * - direction can be 0 (for left shift) or 1 (for right shift).
 * - amount is the amount by which string s is to be shifted.
 * - A left shift by 1 means remove the first character of s and append it to the end.
 * - Similarly, a right shift by 1 means remove the last character of s and add it to the beginning.
 * Return the final string after all operations.
 *
 * Input Format:
 * - s     : String  — non-empty string of lowercase English letters.
 * - shift : int[][] — 2D array of operations where each row is [direction, amount].
 *
 * Output Format:
 * - String — the resulting string after applying all shift operations in sequence.
 *
 * Examples:
 * - Example 1:
 *   Input:  s = "abc", shift = [[0, 1], [1, 2]]
 *   Output: "cab"
 *   Explanation:
 *     [0, 1] means shift to left by 1.  "abc" -> "bca"
 *     [1, 2] means shift to right by 2. "bca" -> "cab"
 *
 * - Example 2:
 *   Input:  s = "abcdefg", shift = [[1, 1], [1, 1], [0, 2], [1, 3]]
 *   Output: "efgabcd"
 *   Explanation:
 *     [1, 1] means shift to right by 1. "abcdefg" -> "gabcdef"
 *     [1, 1] means shift to right by 1. "gabcdef" -> "fgabcde"
 *     [0, 2] means shift to left by 2.  "fgabcde" -> "abcdefg"
 *     [1, 3] means shift to right by 3. "abcdefg" -> "efgabcd"
 *
 * Constraints:
 * - 1 <= s.length <= 100
 * - s only contains lower case English letters.
 * - 1 <= shift.length <= 100
 * - shift[i].length == 2
 * - 0 <= shift[i][0] <= 1
 * - 0 <= shift[i][1] <= 100
 *
 * =================================================================================================
 * CONCEPTUAL VISUALIZATION (Non-DP: Net Shift Cancellation & Circular Split Trace)
 * =================================================================================================
 *
 * Core Algebraic Insight:
 *   Shifts are COMMUTATIVE and ASSOCIATIVE on a ring of size N:
 *     - Left shift by 1  == +1 net left offset
 *     - Right shift by 1 == -1 net left offset (equivalently, +(N - 1) mod N)
 *   Therefore, M separate shift operations collapse into ONE effective left shift in [0, N - 1].
 *
 * Primary Example 2 Trace: s = "abcdefg" (N = 7), shift = [[1,1], [1,1], [0,2], [1,3]]
 *
 *   Operation    | Direction | Delta (Left = +, Right = -) | Running netLeftShift
 *   -------------+-----------+-----------------------------+---------------------
 *   Start        |    --     |              0              |          0
 *   [1, 1]       |  Right    |             -1              |         -1
 *   [1, 1]       |  Right    |             -1              |         -2
 *   [0, 2]       |  Left     |             +2              |          0  (cancelled!)
 *   [1, 3]       |  Right    |             -3              |         -3
 *
 *   Normalize into [0, N - 1] via Java 8 Math.floorMod(-3L, 7L):
 *     effectiveLeftShift = (-3 mod 7) = 4
 *
 *   Single Split at index 4:
 *     Index:    0   1   2   3  |  4   5   6
 *     Chars:    a   b   c   d  |  e   f   g
 *               [  prefix   ]  |  [ suffix ]
 *
 *     Result = suffix + prefix = "efg" + "abcd" = "efgabcd"
 *
 * =================================================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (Non-DP Problem)
 * =================================================================================================
 * - Phase 1  (Optimal - Recommended)       : Net Shift + Math.floorMod + Split  -> O(M + N) time
 * - Phase 2  (Brute Force / Baseline)      : Sequential Substring Simulation    -> O(M * N) time
 * - Phase 3A (Alternative - Two Pointers)  : Three-Reversal In-Place Rotation   -> O(M + N) time
 * - Phase 3B (Alternative - Deque)         : ArrayDeque Operation Simulation    -> O(M * N) time
 * - Phase 3C (Alternative - Sliding Window): Doubled-String Window (s + s)      -> O(M + N) time
 *
 * Complexity Notation:
 * - N = s.length()     (length of string)
 * - M = shift.length   (number of shift operations)
 * =================================================================================================
 */
public class PerformStringShifts {


    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — Two-Pointer Three-Reversal Rotation (In-Place Pattern)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Interview Follow-Up: "What if the input is a mutable char[]?"):
     *   Phase 1 creates intermediate substrings before concatenating them. If an interviewer asks
     *   for a true in-place O(1) auxiliary space rotation on a mutable `char[]` (identical to
     *   LeetCode 189: Rotate Array), the Three-Reversal Algorithm achieves it via Two Pointers:
     *     Let string = A + B, where A = chars[0..k-1] and B = chars[k..n-1].
     *     Goal: B + A.
     *       1) Reverse A       -> A^R + B
     *       2) Reverse B       -> A^R + B^R
     *       3) Reverse entire  -> (A^R + B^R)^R = B + A
     * - Because Java `String` is immutable, converting `s.toCharArray()` still costs O(N) heap
     *   space here, but the rotation algorithm itself uses O(1) extra space beyond the char buffer.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M + N) — O(M) net shift calculation + each of N chars swapped at most
     *                     twice across the three reversals.
     * - Space Complexity:
     *   - Heap Space:            O(N) for `char[]` and final `String` (O(1) extra if given `char[]`).
     *   - Auxiliary Stack Space: O(1) — iterative two-pointer swaps inside `reverse()`.
     * =============================================================================================
     */
    /**
     * Rotates string {@code s} according to {@code shift} using the Three-Reversal algorithm.
     *
     * <p>Core Equivalence (Why only left-shift reversals are needed):
     * Shifting a string of length n to the RIGHT by r positions yields the exact same result as
     * shifting it to the LEFT by (n - r) mod n positions.
     *   Example (n = 7, s = "abcdefg"):
     *     Right shift by 3  ==  Left shift by (7 - 3) = 4  ->  "efgabcd"
     *
     * <p>Time Complexity:  O(M + N), where M = shift.length and N = s.length().
     * <p>Space Complexity: O(N) heap space for char[] and final String (O(1) extra if given char[]);
     *                      O(1) auxiliary stack space.
     */
    public String stringShiftAlternativeThreeReversals(String s, int[][] shift) {
        // Step 1: Guard against empty/single-character strings or empty shift lists (no rotation possible)
        if (s == null || s.length() <= 1 || shift == null || shift.length == 0) {
            return s;
        }

        int n = s.length();

        // Step 2: Collapse all left and right operations into one signed net left-shift offset
        //   - direction == 0 (left shift)  -> add +amount
        //   - direction == 1 (right shift) -> add -amount (opposing shifts cancel out automatically)
        //   Using 'long' prevents 32-bit integer overflow when summing large shift amounts.
        long netLeftShift = 0L;
        for (int[] op : shift) {
            netLeftShift += (op[0] == 0) ? op[1] : -op[1];
        }

        // Step 3: Normalize the signed offset into an effective left shift k in [0, n - 1]
        //   Math.floorMod converts any net right shift (negative value) into its equivalent left shift:
        //   Right shift by r  ===  Left shift by (n - r) mod n.
        //   Example: netLeftShift = -3, n = 7 -> Math.floorMod(-3L, 7L) = 4.
        int k = (int) Math.floorMod(netLeftShift, (long) n);

        // Step 4: Early exit if net shifts cancel out or form full revolutions (k == 0)
        if (k == 0) {
            return s;
        }

        // Step 5: Perform an in-place left rotation by k via three reversals
        //   Split chars into Prefix A = [0..k-1] and Suffix B = [k..n-1]. Goal: turn (A + B) into (B + A).
        //   Trace for "abcdefg", k = 4 (A = "abcd", B = "efg"):
        char[] chars = s.toCharArray();

        //   Step 5a: Reverse prefix A [0, k - 1]        -> A^R + B           ("dcba" + "efg")
        reverse(chars, 0, k - 1);

        //   Step 5b: Reverse suffix B [k, n - 1]        -> A^R + B^R         ("dcba" + "gfe")
        reverse(chars, k, n - 1);

        //   Step 5c: Reverse entire array [0, n - 1]    -> (A^R + B^R)^R = B + A ("efgabcd")
        reverse(chars, 0, n - 1);

        // Step 6: Convert the rotated char array back into a String
        return new String(chars);
    }

    /**
     * Reverses {@code chars[left..right]} in place using two pointers converging toward the middle.
     */
    private static void reverse(char[] chars, int left, int right) {
        while (left < right) {
            char temp = chars[left];
            chars[left] = chars[right];
            chars[right] = temp;
            left++;
            right--;
        }
    }

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — Net Shift Aggregation (Java 8 Stream) + Single Substring Split
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Left shifts and right shifts are exact inverses of one another. Shifting right by 2 and
     *   left by 2 yields the original string, and shifting by N brings every character back to its
     *   starting index.
     * - Instead of mutating or reallocating the string M times, we aggregate every operation into a
     *   single signed net left-shift counter using a Java 8 `LongStream` (using `long` prevents
     *   32-bit integer overflow even if constraints scaled to large `amount` values).
     * - CRITICAL JAVA PITFALL (Negative Modulo `%`):
     *   In Java, `-3 % 7` evaluates to `-3`, NOT `+4`!
     *   Using Java 8's `Math.floorMod(netLeftShift, (long) n)` guarantees a non-negative remainder
     *   strictly in `[0, n - 1]`, cleanly converting any net right shift into its equivalent left
     *   shift. (Note: passing `(long) n` targets `Math.floorMod(long, long)`, which is available in
     *   Java 8, whereas `Math.floorMod(long, int)` was added in Java 9.)
     * - Once we have `k = effectiveLeftShift`, rotating left by `k` simply moves the first `k`
     *   characters to the back: `s.substring(k) + s.substring(0, k)`.
     *
     * Steps:
     * 1. Handle edge cases: if `s` is null/empty, `s.length() == 1`, or `shift` is null/empty,
     *    return `s` immediately.
     * 2. Reduce `shift` into a single `long netLeftShift` via `Arrays.stream(shift).mapToLong(...)`.
     * 3. Normalize into `[0, n - 1]` using `(int) Math.floorMod(netLeftShift, (long) n)`.
     * 4. If `effectiveLeftShift == 0`, return `s`; otherwise return `s.substring(k) + s.substring(0, k)`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M + N)
     *   - O(M) to sum all M shift operations.
     *   - O(N) to slice and concatenate the final string once.
     * - Space Complexity:
     *   - Heap Space:            O(N) — allocates the output string and temporary substring slices
     *                            (zero extra space if `effectiveLeftShift == 0`).
     *   - Auxiliary Stack Space: O(1) — strictly iterative stream reduction, zero recursion.
     * =============================================================================================
     */
    public String stringShiftOptimalNetOffset(String s, int[][] shift) {
        if (s == null || s.length() <= 1 || shift == null || shift.length == 0) {
            return s;
        }

        int n = s.length();

        // Step 1: Collapse all M operations into one signed net left-shift using Java 8 Stream API
        long netLeftShift = Arrays.stream(shift)
                .mapToLong(op -> op[0] == 0 ? op[1] : -op[1])
                .sum();

        // Step 2: Map signed offset cleanly into [0, n - 1] (Java 8 Math.floorMod(long, long))
        int effectiveLeftShift = (int) Math.floorMod(netLeftShift, (long) n);

        // Step 3: Perform at most ONE string rotation
        if (effectiveLeftShift == 0) {
            return s;
        }
        return s.substring(effectiveLeftShift) + s.substring(0, effectiveLeftShift);
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Sequential Operation-by-Operation Simulation
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition ("Think It" Baseline vs. Phase 1):
     *   The most literal way to solve the problem is to execute every row `[direction, amount]` in
     *   `shift` one at a time, rebuilding the rotated `String` after each step:
     *     - Left shift by `amt`:  `current.substring(amt) + current.substring(0, amt)`
     *     - Right shift by `amt`: `current.substring(n - amt) + current.substring(0, n - amt)`
     * - Why Phase 1 beats this:
     *   Because Java `String` is immutable, rebuilding the string on every operation costs O(N)
     *   time and allocates new character arrays M times (O(M * N) total work and garbage).
     *   Phase 1 observes that intermediate strings are never observed, collapsing M string builds
     *   into a single O(N) build.
     *
     * Steps:
     * 1. Start with `current = s`.
     * 2. For each `[direction, amount]` in `shift`, reduce `amt = amount % n`.
     * 3. If `amt > 0`, slice and concatenate `current` according to `direction`.
     * 4. Return `current`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M * N) — up to M operations, each copying N characters into a new String.
     * - Space Complexity:
     *   - Heap Space:            O(N) live peak heap space for the active string (O(M * N) total
     *                            transient allocations reclaimed by GC across M iterations).
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public String stringShiftBruteForceSimulation(String s, int[][] shift) {
        if (s == null || s.length() <= 1 || shift == null || shift.length == 0) {
            return s;
        }

        int n = s.length();
        String current = s;

        for (int[] op : shift) {
            int direction = op[0];
            int amount = op[1] % n;
            if (amount == 0) {
                continue;
            }

            if (direction == 0) {
                // Left shift: move first 'amount' chars to the end
                current = current.substring(amount) + current.substring(0, amount);
            } else {
                // Right shift: move last 'amount' chars to the front
                current = current.substring(n - amount) + current.substring(0, n - amount);
            }
        }

        return current;
    }


    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — ArrayDeque Literal Simulation + Java 8 Stream Joining
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Modeling the Exact Problem Specification with a Data Structure):
     *   The problem statement defines shifting literally in terms of double-ended queue operations:
     *     - Left shift by 1  -> remove from front (`pollFirst`) and append to back (`addLast`)
     *     - Right shift by 1 -> remove from back (`pollLast`) and insert at front (`addFirst`)
     * - An `ArrayDeque<Character>` executes each 1-character shift in amortized O(1) time without
     *   allocating intermediate strings (unlike Phase 2). Reducing each `op[1] % n` avoids wasted
     *   full-circle spins, and Java 8 `Collectors.joining()` reconstructs the final string cleanly.
     * - Trade-off vs. Phase 1: Still performs up to O(M * N) deque pops/pushes and incurs `Character`
     *   boxing overhead, making Phase 1 strictly superior.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N + M * N) = O(M * N) worst case (if every operation shifts by ~N / 2).
     * - Space Complexity:
     *   - Heap Space:            O(N) for `ArrayDeque<Character>` (boxed `Character` nodes) + output.
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public String stringShiftAlternativeDeque(String s, int[][] shift) {
        if (s == null || s.length() <= 1 || shift == null || shift.length == 0) {
            return s;
        }

        int n = s.length();
        Deque<Character> deque = new ArrayDeque<Character>(n);
        for (int i = 0; i < n; i++) {
            deque.addLast(s.charAt(i));
        }

        for (int[] op : shift) {
            int direction = op[0];
            int amount = op[1] % n;
            for (int step = 0; step < amount; step++) {
                if (direction == 0) {
                    deque.addLast(deque.pollFirst());
                } else {
                    deque.addFirst(deque.pollLast());
                }
            }
        }

        return deque.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    /* =============================================================================================
     * PHASE 3C: ALTERNATIVE APPROACH — Doubled-String Sliding Window `(s + s)`
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Classic String-Rotation Pattern):
     *   Every cyclic rotation of a string `s` of length `N` appears as a contiguous window of
     *   length `N` inside the doubled string `s + s`. Specifically, the rotation formed by a net
     *   left shift of `k` starts at index `k` and ends at `k + N`.
     * - Trade-off vs. Phase 1: Concise one-line rotation (`(s + s).substring(k, k + n)`), at the
     *   cost of allocating a temporary string of length `2N` instead of `N`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M + N) — O(M) net shift sum + O(N) string doubling & window slice.
     * - Space Complexity:
     *   - Heap Space:            O(N) — `2N` chars for `s + s` plus `N` chars for result = O(N).
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public String stringShiftAlternativeDoubledWindow(String s, int[][] shift) {
        if (s == null || s.length() <= 1 || shift == null || shift.length == 0) {
            return s;
        }

        int n = s.length();
        long netLeftShift = Arrays.stream(shift)
                .mapToLong(op -> op[0] == 0 ? op[1] : -op[1])
                .sum();

        int k = (int) Math.floorMod(netLeftShift, (long) n);
        if (k == 0) {
            return s;
        }

        String doubled = s + s;
        return doubled.substring(k, k + n);
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        PerformStringShifts solver = new PerformStringShifts();

        runTest(
                solver,
                "Test 1: LeetCode Example 1 (Net Right Shift)",
                "abc",
                new int[][]{{0, 1}, {1, 2}},
                "cab"
        );

        runTest(
                solver,
                "Test 2: LeetCode Example 2 (Mixed Shifts with Cancellation)",
                "abcdefg",
                new int[][]{{1, 1}, {1, 1}, {0, 2}, {1, 3}},
                "efgabcd"
        );

        runTest(
                solver,
                "Test 3: Zero-Value Edge Case — All Shifts Have Amount 0",
                "leetcode",
                new int[][]{{0, 0}, {1, 0}, {0, 0}},
                "leetcode"
        );

        runTest(
                solver,
                "Test 4: Zero-Net-Shift Edge Case — Shifts Perfectly Cancel Out",
                "rotation",
                new int[][]{{0, 5}, {1, 3}, {1, 2}},
                "rotation"
        );

        runTest(
                solver,
                "Test 5: Edge Case — Shift Amounts Much Larger Than String Length (Wrap-Around)",
                "abcd",
                new int[][]{{0, 100}, {1, 99}}, // netLeft = +1 -> "bcda"
                "bcda"
        );

        runTest(
                solver,
                "Test 6: Edge Case — Exact Multiple of String Length (Full Revolution)",
                "xyz",
                new int[][]{{0, 30}, {1, 15}}, // netLeft = +15, 15 % 3 == 0 -> "xyz"
                "xyz"
        );

        runTest(
                solver,
                "Test 7: Edge Case — Single-Character String",
                "a",
                new int[][]{{0, 7}, {1, 12}},
                "a"
        );

        runTest(
                solver,
                "Test 8: Edge Case — Pure Left Shifts",
                "wxyz",
                new int[][]{{0, 1}, {0, 2}}, // netLeft = +3 -> "zwxy"
                "zwxy"
        );

        runTest(
                solver,
                "Test 9: Defensive Edge Case — Empty String & Empty Shifts",
                "",
                new int[][]{},
                ""
        );
    }

    private static void runTest(
            PerformStringShifts solver,
            String testName,
            String s,
            int[][] shift,
            String expected
    ) {
        String resOptimal       = solver.stringShiftOptimalNetOffset(s, shift);
        String resBruteForce    = solver.stringShiftBruteForceSimulation(s, shift);
        String resThreeReversal = solver.stringShiftAlternativeThreeReversals(s, shift);
        String resDeque         = solver.stringShiftAlternativeDeque(s, shift);
        String resDoubledWindow = solver.stringShiftAlternativeDoubledWindow(s, shift);

        boolean allPassed = expected.equals(resOptimal)
                && expected.equals(resBruteForce)
                && expected.equals(resThreeReversal)
                && expected.equals(resDeque)
                && expected.equals(resDoubledWindow);

        System.out.println(testName + " -> " + (allPassed ? "PASS" : "FAIL"));
        if (!allPassed) {
            System.out.println("  Expected             : \"" + expected + "\"");
            System.out.println("  Phase 1 Net Offset   : \"" + resOptimal + "\"");
            System.out.println("  Phase 2 Brute Force  : \"" + resBruteForce + "\"");
            System.out.println("  Phase 3A 3-Reversals : \"" + resThreeReversal + "\"");
            System.out.println("  Phase 3B ArrayDeque  : \"" + resDeque + "\"");
            System.out.println("  Phase 3C Doubled Win : \"" + resDoubledWindow + "\"");
        }
    }
}