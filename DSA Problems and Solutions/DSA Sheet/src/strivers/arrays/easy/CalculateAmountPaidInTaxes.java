package strivers.arrays.easy;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ============================================================================
 *
 * Problem: 2303. Calculate Amount Paid in Taxes (LeetCode - Easy)
 *
 * Formal Problem Statement:
 * You are given a 0-indexed 2D integer array `brackets` where
 * `brackets[i] = [upper_i, percent_i]` means that the ith tax bracket has an
 * upper bound of `upper_i` and is taxed at a rate of `percent_i`. The brackets
 * are sorted by upper bound (i.e., `upper_{i-1} < upper_i` for
 * `0 < i < brackets.length`).
 *
 * Tax is calculated as follows:
 * - The first `upper_0` dollars earned are taxed at a rate of `percent_0`.
 * - The next `upper_1 - upper_0` dollars earned are taxed at a rate of `percent_1`.
 * - The next `upper_2 - upper_1` dollars earned are taxed at a rate of `percent_2`.
 * - And so on.
 *
 * You are given an integer `income` representing the amount of money you earned.
 * Return the amount of money that you have to pay in taxes. Answers within
 * 10^-5 of the actual answer will be accepted.
 *
 * Input Format:
 * - int[][] brackets : 2D array of [upper_i, percent_i] pairs.
 * - int income       : Non-negative integer representing total earned income.
 *
 * Output Format:
 * - double           : Total tax owed (accurate within 10^-5).
 *
 * Constraints:
 * - 1 <= brackets.length <= 100
 * - 1 <= upper_i <= 1000
 * - 0 <= percent_i <= 100
 * - 0 <= income <= 1000
 * - upper_i is sorted in ascending order.
 * - All the values of upper_i are unique.
 * - The upper bound of the last tax bracket is greater than or equal to income.
 *
 * Examples:
 *
 * Example 1:
 *   Input:  brackets = [[3,50],[7,10],[12,25]], income = 10
 *   Output: 2.65000
 *   Explanation:
 *     - 1st bracket (0 to 3]:  3 dollars taxed at 50% = $1.50
 *     - 2nd bracket (3 to 7]:  4 dollars taxed at 10% = $0.40
 *     - 3rd bracket (7 to 10]: 3 dollars taxed at 25% = $0.75
 *     Total = $1.50 + $0.40 + $0.75 = $2.65
 *
 * Example 2:
 *   Input:  brackets = [[1,0],[4,25],[5,50]], income = 2
 *   Output: 0.25000
 *   Explanation:
 *     - 1st bracket (0 to 1]: 1 dollar taxed at 0%  = $0.00
 *     - 2nd bracket (1 to 2]: 1 dollar taxed at 25% = $0.25
 *     Total = $0.00 + $0.25 = $0.25
 *
 * Example 3:
 *   Input:  brackets = [[2,50]], income = 0
 *   Output: 0.00000
 *   Explanation:
 *     No income to tax, so total tax is $0.00.
 *
 * ============================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP PROBLEM)
 * ============================================================================
 * - Phase 1: Optimal Approach     -> Single-pass linear scan with early exit
 *                                    and deferred floating-point division.
 * - Phase 2: Brute Force Approach -> Dollar-by-dollar simulation scanning
 *                                    brackets for every single dollar earned.
 * - Phase 3: Alternative Approach -> Declarative Java 8 Stream API pipeline.
 */
public class CalculateAmountPaidInTaxes {

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Single-Pass Simulation with Early Exit)
     * ========================================================================
     *
     * Detailed Intuition:
     * Because the brackets are already sorted in strictly ascending order by
     * their upper bounds, each bracket `i` covers the half-open interval
     * `(prevUpper, currUpper]`, where `prevUpper` starts at 0.
     *
     * For any bracket:
     * 1. If `income <= prevUpper`, we have already taxed every dollar of the
     *    user's income, so we can terminate immediately (early exit).
     * 2. Otherwise, the amount of income falling inside this bracket is:
     *        taxable = Math.min(income, currUpper) - prevUpper
     * 3. Senior-Level Precision Tip: Rather than dividing by 100.0 inside every
     *    iteration (which accumulates floating-point rounding drift), we
     *    accumulate the integer product `taxable * percent` in a `long` (or
     *    `double`) and perform a single division by `100.0` at the very end.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = brackets.length. In the best/average
     *                     case, it runs in O(K) where K is the index of the
     *                     bracket containing `income`, due to early exit.
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (fixed primitive locals).
     *                     - Heap Space: O(1) (no dynamic allocations).
     */
    public double calculateTaxOptimal(int[][] brackets, int income) {
        if (income == 0) {
            return 0.0;
        }

        long scaledTax = 0L; // Stores (tax * 100) to avoid intermediate rounding errors
        int prevUpper = 0;

        for (int[] bracket : brackets) {
            int currUpper = bracket[0];
            int percent = bracket[1];

            // Early exit: all earned income has been accounted for
            if (income <= prevUpper) {
                break;
            }

            int taxableInBracket = Math.min(income, currUpper) - prevUpper;
            scaledTax += (long) taxableInBracket * percent;
            prevUpper = currUpper;
        }

        return scaledTax / 100.0;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Dollar-by-Dollar Simulation)
     * ========================================================================
     *
     * Detailed Intuition:
     * The most literal translation of the problem ("The Think It stage") is to
     * process the income one dollar at a time, from dollar `1` up to `income`.
     * For each individual dollar `d`, we scan the `brackets` array from left to
     * right to find the first bracket whose upper bound is `>= d`, and apply
     * that bracket's tax rate to that single dollar.
     *
     * Transition to Optimal (Phase 1):
     * Instead of asking "which bracket does dollar `d` belong to?" `income`
     * separate times, Phase 1 flips the perspective and asks "how many dollars
     * belong to bracket `i`?", collapsing `O(income * N)` work into `O(N)`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(income * N), where N = brackets.length. For each of
     *                     the `income` dollars, we may scan up to N brackets.
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (loop counters & sum).
     *                     - Heap Space: O(1) (no dynamic allocations).
     */
    public double calculateTaxBruteForce(int[][] brackets, int income) {
        long scaledTax = 0L;

        for (int dollar = 1; dollar <= income; dollar++) {
            for (int[] bracket : brackets) {
                if (dollar <= bracket[0]) {
                    scaledTax += bracket[1];
                    break;
                }
            }
        }

        return scaledTax / 100.0;
    }

    /**
     * ========================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Java 8 Stream API - Declarative Style)
     * ========================================================================
     *
     * Detailed Intuition:
     * Transitioning from imperative loops (Phase 1) to functional programming,
     * each bracket's taxable contribution is completely independent once we
     * know its index `i` (since `prevUpper` is simply `0` when `i == 0`, and
     * `brackets[i - 1][0]` otherwise).
     *
     * Using `IntStream.range(0, brackets.length)`, we map each bracket index `i`
     * to its taxable amount:
     *     taxable = Math.max(0, Math.min(income, currUpper) - prevUpper)
     * Clamping with `Math.max(0, ...)` cleanly handles brackets beyond `income`
     * without requiring Java 9+'s `takeWhile` short-circuiting operator.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N), where N = brackets.length. Unlike Phase 1, this
     *                     Java 8 stream evaluates all N brackets without early
     *                     short-circuiting.
     * - Space Complexity: O(1) total.
     *                     - Auxiliary Stack Space: O(1) (constant stream call depth).
     *                     - Heap Space: O(1) (constant overhead for Stream pipeline
     *                       and spliterator objects; does not scale with N).
     */
    public double calculateTaxStream(int[][] brackets, int income) {
        long scaledTax = IntStream.range(0, brackets.length)
                .mapToLong(i -> {
                    int prevUpper = (i == 0) ? 0 : brackets[i - 1][0];
                    int currUpper = brackets[i][0];
                    int percent = brackets[i][1];
                    int taxable = Math.max(0, Math.min(income, currUpper) - prevUpper);
                    return (long) taxable * percent;
                })
                .sum();

        return scaledTax / 100.0;
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     * Verifies all three approaches against standard LeetCode examples and
     * boundary/edge cases (zero income, 0% tax, 100% tax, exact upper bounds).
     */
    public static void main(String[] args) {
        CalculateAmountPaidInTaxes solver = new CalculateAmountPaidInTaxes();
        final double EPSILON = 1e-5;

        Object[][] testCases = {
                // { Test Name, brackets, income, expectedTax }
                { "Example 1 (Standard)",       new int[][]{{3, 50}, {7, 10}, {12, 25}}, 10,   2.65 },
                { "Example 2 (Partial Scan)",   new int[][]{{1, 0}, {4, 25}, {5, 50}},    2,   0.25 },
                { "Example 3 (Zero Income)",    new int[][]{{2, 50}},                     0,   0.00 },
                { "Edge: Exact Upper Bound",    new int[][]{{5, 20}, {10, 40}},          10,   3.00 },
                { "Edge: 0% Tax Everywhere",    new int[][]{{10, 0}, {50, 0}},           35,   0.00 },
                { "Edge: 100% Tax Single",      new int[][]{{1000, 100}},              1000, 1000.00 }
        };

        System.out.println("Running Test Suite for 2303. Calculate Amount Paid in Taxes...\n");

        Arrays.stream(testCases).forEach(tc -> {
            String name = (String) tc[0];
            int[][] brackets = (int[][]) tc[1];
            int income = (int) tc[2];
            double expected = (double) tc[3];

            double resOptimal = solver.calculateTaxOptimal(brackets, income);
            double resBrute = solver.calculateTaxBruteForce(brackets, income);
            double resStream = solver.calculateTaxStream(brackets, income);

            boolean passed = Math.abs(resOptimal - expected) < EPSILON
                    && Math.abs(resBrute - expected) < EPSILON
                    && Math.abs(resStream - expected) < EPSILON;

            System.out.printf("[%s] %-28s | Expected: %7.2f | Opt: %7.2f | Brute: %7.2f | Stream: %7.2f%n",
                    passed ? "PASS" : "FAIL", name, expected, resOptimal, resBrute, resStream);
        });
    }
}