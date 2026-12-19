package strivers.arrays.medium;

import java.util.Arrays;
import java.util.BitSet;
import java.util.stream.IntStream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: 204. Count Primes (Medium)
 * Topics:  Array, Math, Enumeration, Number Theory
 *
 * Exact Problem Statement:
 * Given an integer n, return the number of prime numbers that are strictly less than n.
 *
 * Input Format:
 * - n : int — non-negative integer upper bound (exclusive).
 *
 * Output Format:
 * - int — count of prime numbers p such that 2 <= p < n.
 *
 * Examples:
 * - Example 1:
 *   Input:  n = 10
 *   Output: 4
 *   Explanation: There are 4 prime numbers less than 10, they are 2, 3, 5, 7.
 *
 * - Example 2:
 *   Input:  n = 0
 *   Output: 0
 *
 * - Example 3:
 *   Input:  n = 1
 *   Output: 0
 *
 * Constraints:
 * - 0 <= n <= 5 * 10^6
 *
 * =================================================================================================
 * CONCEPTUAL VISUALIZATION (Non-DP: Sieve of Eratosthenes Marking Grid for n = 20)
 * =================================================================================================
 *
 * Primary Example Trace (n = 20 -> strictly less than 20 -> indices 0..19; sqrt(19) = 4):
 * Legend: [P] = Prime candidate (false in isComposite), [X] = Composite (true in isComposite)
 *
 * Initial State (mark 0 and 1 as non-prime; even numbers > 2 skipped directly in Phase 1):
 *   Index:  0   1   2   3   4   5   6   7   8   9  10  11  12  13  14  15  16  17  18  19
 *   State: [X] [X] [P] [P] [X] [P] [X] [P] [X] [P] [X] [P] [X] [P] [X] [P] [X] [P] [X] [P]
 *
 * Pass i = 3 (start at i * i = 9, step by 2 * i = 6 to hit only odd multiples: 9, 15):
 *   Index:  0   1   2   3   4   5   6   7   8   9  10  11  12  13  14  15  16  17  18  19
 *   State: [X] [X] [P] [P] [X] [P] [X] [P] [X] [X] [X] [P] [X] [P] [X] [X] [X] [P] [X] [P]
 *                                               ^                       ^
 *                                         marked (3*3)            marked (3*5)
 *
 * Pass i = 5: 5 * 5 = 25 >= 20 -> STOP!
 *   Why stop at sqrt(n - 1)? Any composite c < n has at least one prime factor <= sqrt(c) < sqrt(n),
 *   so every remaining unmarked number is guaranteed prime!
 *
 * Final Primes < 20: { 2, 3, 5, 7, 11, 13, 17, 19 } -> Count = 8
 * (For Example 1, n = 10 -> slice indices 0..9 -> { 2, 3, 5, 7 } -> Count = 4)
 *
 * =================================================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (Non-DP Problem)
 * =================================================================================================
 * - Phase 1  (Optimal - Recommended)    : Odd-Only Sieve of Eratosthenes -> O(n log log n), ~2x faster
 * - Phase 2  (Brute Force / Baseline)   : Trial Division + Java 8 Stream -> O(n * sqrt(n))
 * - Phase 3A (Alternative - Textbook)   : Classic Sieve + Java 8 Stream  -> O(n log log n)
 * - Phase 3B (Alternative - Space Opt.) : Odd-Only BitSet Sieve          -> O(n log log n), ~16x less RAM
 * - Phase 3C (Alternative - Time Opt.)  : Linear Sieve (Euler's Sieve)   -> O(n) strict linear time
 * =================================================================================================
 */
public class CountPrimes {

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — Odd-Only Sieve of Eratosthenes (Zero Arrays.fill, Single Pass)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - The classic Sieve of Eratosthenes finds all primes < n in O(n log log n) time, which easily
     *   passes n = 5 * 10^6 in ~15-30 ms in Java.
     * - Four practical optimizations elevate the textbook sieve into the optimal interview version:
     *   1) Inverted boolean array (`isComposite`, default `false`): Eliminates an O(n) `Arrays.fill`
     *      pass since Java zero-initializes boolean arrays to `false`.
     *   2) Skip all even numbers > 2 completely: For any n >= 3, there are exactly `n / 2` odd
     *      numbers in [1, n - 1]. Replacing `1` (non-prime) with `2` (the sole even prime) gives
     *      exactly `count = n / 2` initial prime candidates!
     *   3) Start inner loop at `j = i * i` and step by `2 * i`:
     *      - Multiples smaller than `i * i` (like `3 * i` when `i = 5`) were already crossed out by
     *        smaller primes.
     *      - Since `i` is odd, `i * i` is odd, and adding `i` yields an even number (already skipped).
     *        Stepping by `2 * i` visits ONLY odd multiples, cutting inner-loop writes in half.
     *   4) Live decrementing of `count`: Checking `if (!isComposite[j])` before decrementing avoids
     *      a second O(n) counting pass at the end.
     *
     * Steps:
     * 1. Handle base cases: if n <= 2, return 0.
     * 2. Allocate `boolean[] isComposite = new boolean[n]` and initialize `count = n / 2`.
     * 3. Loop odd `i` from 3 up to `sqrt(n - 1)`: if `!isComposite[i]`, mark odd multiples starting
     *    at `i * i` with stride `2 * i`, decrementing `count` the first time each odd composite is hit.
     * 4. Return `count`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n log log n)
     *   - By Mertens' second theorem, the sum of reciprocals of primes up to sqrt(n) is
     *     sum_{p <= sqrt(n)} (n / (2p)) = O(n log log n), with ~50% fewer memory writes than the
     *     classic sieve.
     * - Space Complexity:
     *   - Heap Space:            O(n) — `boolean[n]` occupies ~n bytes (~5 MB at n = 5 * 10^6).
     *   - Auxiliary Stack Space: O(1) — purely iterative, zero recursion.
     * =============================================================================================
     */
    public int countPrimesOptimalOddSieve(int n) {
        if (n <= 2) {
            return 0;
        }

        // Default false = prime candidate; true = composite (avoids O(n) Arrays.fill)
        boolean[] isComposite = new boolean[n];

        // Candidate set: {2} U {all odd numbers in [3, n - 1]}, size is always n / 2 for n >= 3
        int count = n / 2;
        int limit = (int) Math.sqrt(n - 1);

        for (int i = 3; i <= limit; i += 2) {
            if (isComposite[i]) {
                continue;
            }
            // Start at i * i (odd) and jump by 2 * i (even) so j stays strictly odd
            for (int j = i * i; j < n; j += 2 * i) {
                if (!isComposite[j]) {
                    isComposite[j] = true;
                    count--;
                }
            }
        }

        return count;
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Trial Division with Java 8 IntStream
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition ("Think It" Baseline vs. Phase 1):
     *   The most direct way to count primes < n is to test every integer x in [2, n - 1]
     *   independently by trial division up to sqrt(x).
     * - Why Phase 1 beats this dramatically:
     *   Trial division tests every number from scratch, performing redundant modulo divisions
     *   (O(n * sqrt(n)) total). At n = 5 * 10^6, n * sqrt(n) is ~1.1 * 10^10 operations — causing
     *   Time Limit Exceeded (TLE). Phase 1 inverts the question from "divide x by primes" to
     *   "multiply each prime forward to cross out its multiples", dropping time to O(n log log n).
     *
     * Steps:
     * 1. Return 0 immediately if n <= 2.
     * 2. Use Java 8 `IntStream.range(2, n)` to filter integers passing `isPrimeTrialDivision`.
     * 3. Inside `isPrimeTrialDivision(num)`, reject evens > 2, then test odd divisors up to sqrt(num).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n * sqrt(n)) — each of n numbers checks up to sqrt(n) / 2 odd divisors.
     * - Space Complexity:
     *   - Heap Space:            O(1) — streaming primitives with zero array allocations.
     *   - Auxiliary Stack Space: O(1) — iterative stream pipeline and iterative divisor loop.
     * =============================================================================================
     */
    public int countPrimesBruteForceStream(int n) {
        if (n <= 2) {
            return 0;
        }

        return (int) IntStream.range(2, n)
                .filter(CountPrimes::isPrimeTrialDivision)
                .count();
    }

    private static boolean isPrimeTrialDivision(int num) {
        if (num < 2) {
            return false;
        }
        if (num == 2) {
            return true;
        }
        if (num % 2 == 0) {
            return false;
        }
        int limit = (int) Math.sqrt(num);
        for (int d = 3; d <= limit; d += 2) {
            if (num % d == 0) {
                return false;
            }
        }
        return true;
    }

    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — Textbook Sieve of Eratosthenes + Java 8 IntStream Counting
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Pedagogical Bridge from Phase 2 to Phase 1):
     *   This is the canonical textbook Sieve of Eratosthenes. Instead of tracking inverted booleans
     *   and odd-only offsets (Phase 1), we explicitly mark `isPrime[i] = true` for all candidates
     *   in [2, n - 1], cross out every multiple starting from `i * i`, and count survivors with a
     *   clean Java 8 `IntStream`.
     * - Trade-off vs. Phase 1: Slightly more readable on a whiteboard, at the cost of an extra
     *   O(n) `Arrays.fill` pass, touching even indices, and an extra O(n) final counting pass.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n log log n) — sieve marking dominates the two O(n) fill/count passes.
     * - Space Complexity:
     *   - Heap Space:            O(n) for `boolean[n]`.
     *   - Auxiliary Stack Space: O(1) — iterative sieve and primitive IntStream.
     * =============================================================================================
     */
    public int countPrimesAlternativeClassicSieveStream(int n) {
        if (n <= 2) {
            return 0;
        }

        boolean[] isPrime = new boolean[n];
        Arrays.fill(isPrime, true);
        isPrime[0] = false;
        isPrime[1] = false;

        int limit = (int) Math.sqrt(n - 1);
        for (int i = 2; i <= limit; i++) {
            if (isPrime[i]) {
                for (int j = i * i; j < n; j += i) {
                    isPrime[j] = false;
                }
            }
        }

        return (int) IntStream.range(2, n)
                .filter(i -> isPrime[i])
                .count();
    }

    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — Space-Optimized Odd-Only BitSet Sieve (~16x Less Memory)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Memory Optimization over Phase 1):
     *   In HotSpot JVM, a `boolean[n]` allocates 1 full byte (8 bits) per number, AND half of those
     *   entries (all even indices) are never read or written in Phase 1!
     * - By storing ONLY odd numbers inside a `java.util.BitSet` of size `n / 2`, where bit index
     *   `idx = num >> 1` maps to odd integer `2 * idx + 1`:
     *     - Bit 0 -> 1, Bit 1 -> 3, Bit 2 -> 5, Bit 3 -> 7, Bit 4 -> 9, ...
     *   We shrink memory from `n` bytes (~5 MB) down to `n / 16` bytes (~312 KB at n = 5 * 10^6) —
     *   improving CPU L2/L3 cache residency for large n!
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n log log n) — same asymptotic work as Phase 1, with bit-twiddling
     *   overhead traded against significantly better cache hit rates for large n.
     * - Space Complexity:
     *   - Heap Space:            O(n / 16) bytes (~O(n) bits) inside `BitSet`'s backing `long[]`.
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public int countPrimesAlternativeBitSetSieve(int n) {
        if (n <= 2) {
            return 0;
        }

        int oddCount = n / 2;
        BitSet isComposite = new BitSet(oddCount);
        int count = oddCount; // {2} U {odd integers in [3, n - 1]}
        int limit = (int) Math.sqrt(n - 1);

        for (int i = 3; i <= limit; i += 2) {
            if (isComposite.get(i >> 1)) {
                continue;
            }
            for (int j = i * i; j < n; j += 2 * i) {
                int bitIdx = j >> 1;
                if (!isComposite.get(bitIdx)) {
                    isComposite.set(bitIdx);
                    count--;
                }
            }
        }

        return count;
    }

    /* =============================================================================================
     * PHASE 3C: ALTERNATIVE APPROACH — Linear Sieve / Euler's Sieve (Strict O(n) Time)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Eliminating Duplicate Markings in Phase 1):
     *   In the Sieve of Eratosthenes, composites with multiple distinct prime factors get visited
     *   multiple times (e.g., 30 is visited by 2, 3, and 5; 45 is visited by 3 and 5), causing the
     *   O(n log log n) factor.
     * - Euler's Linear Sieve guarantees that EVERY composite integer c < n is crossed out
     *   EXACTLY ONCE — uniquely as `c = i * p` where `p` is the SMALLEST prime factor (SPF) of c.
     * - Why `if (i % p == 0) break;` works:
     *   Suppose `p` divides `i` (so `i = p * k`). For any larger prime `q > p` in our primes list,
     *   the product `i * q = p * (k * q)` has `p` as a smaller prime factor than `q`. Breaking
     *   immediately ensures `i * q` is NOT marked here — it will be marked exactly once later when
     *   the outer loop reaches `k * q` and multiplies by `p`.
     * - Trade-off vs. Phase 1: Asymptotically faster O(n) vs. O(n log log n), and also gives you
     *   the full list of primes (and easily extends to Smallest Prime Factor / Euler's totient).
     *   In practice for n = 5 * 10^6, Phase 1 is often slightly faster due to smaller memory
     *   footprint and simpler sequential memory access (no modulo `%` operation).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(n) — every composite < n is marked strictly once.
     * - Space Complexity:
     *   - Heap Space:            O(n) — `boolean[n]` (~5 MB) + `int[n / 2]` (~10 MB) for discovered
     *                            primes.
     *   - Auxiliary Stack Space: O(1) — purely iterative.
     * =============================================================================================
     */
    public int countPrimesAlternativeLinearSieve(int n) {
        if (n <= 2) {
            return 0;
        }

        boolean[] isComposite = new boolean[n];
        int[] primes = new int[n / 2]; // Safe upper bound for pi(n) for all n >= 3
        int primeCount = 0;

        for (int i = 2; i < n; i++) {
            if (!isComposite[i]) {
                primes[primeCount++] = i;
            }
            for (int j = 0; j < primeCount; j++) {
                int p = primes[j];
                long composite = (long) i * p;
                if (composite >= n) {
                    break;
                }
                isComposite[(int) composite] = true;

                // Critical Euler Sieve invariant: stop once p divides i so every composite
                // is marked strictly once by its smallest prime factor (SPF).
                if (i % p == 0) {
                    break;
                }
            }
        }

        return primeCount;
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        CountPrimes solver = new CountPrimes();

        // Standard & boundary cases (all 5 approaches tested including O(n sqrt n) brute force)
        runTest(solver, "Test 1: LeetCode Example 1 (n = 10)", 10, 4, true);
        runTest(solver, "Test 2: LeetCode Example 2 — Zero Edge Case (n = 0)", 0, 0, true);
        runTest(solver, "Test 3: LeetCode Example 3 — One Edge Case (n = 1)", 1, 0, true);
        runTest(solver, "Test 4: Boundary — Strictly Less Than First Prime (n = 2)", 2, 0, true);
        runTest(solver, "Test 5: Boundary — Includes Only Prime 2 (n = 3)", 3, 1, true);
        runTest(solver, "Test 6: Boundary — n Is Prime (n = 11 -> strictly less)", 11, 4, true);
        runTest(solver, "Test 7: Boundary — n Is Prime + 1 (n = 12)", 12, 5, true);
        runTest(solver, "Test 8: Boundary — Perfect Square of Prime (n = 25 -> 25 excluded)", 25, 9, true);
        runTest(solver, "Test 9: Medium Case (n = 100)", 100, 25, true);
        runTest(solver, "Test 10: Medium Case (n = 1000)", 1000, 168, true);
        runTest(solver, "Test 11: Defensive Edge Case — Negative Input (n = -5)", -5, 0, true);

        // Max-constraint stress test (skip O(n sqrt n) brute force to keep execution fast)
        runTest(solver, "Test 12: Max Constraint Stress Test (n = 5,000,000)", 5_000_000, 348_513, false);
    }

    private static void runTest(
            CountPrimes solver,
            String testName,
            int n,
            int expected,
            boolean includeBruteForce
    ) {
        int resOptimalOddSieve   = solver.countPrimesOptimalOddSieve(n);
        int resClassicSieve      = solver.countPrimesAlternativeClassicSieveStream(n);
        int resBitSetSieve       = solver.countPrimesAlternativeBitSetSieve(n);
        int resLinearSieve       = solver.countPrimesAlternativeLinearSieve(n);
        int resBruteForce        = includeBruteForce ? solver.countPrimesBruteForceStream(n) : expected;

        boolean allPassed = (resOptimalOddSieve == expected)
                && (resClassicSieve == expected)
                && (resBitSetSieve == expected)
                && (resLinearSieve == expected)
                && (resBruteForce == expected);

        System.out.println(testName + " -> " + (allPassed ? "PASS" : "FAIL"));
        if (!allPassed) {
            System.out.println("  Expected             : " + expected);
            System.out.println("  Phase 1 Odd Sieve    : " + resOptimalOddSieve);
            System.out.println("  Phase 2 Brute Force  : " + (includeBruteForce ? resBruteForce : "SKIPPED"));
            System.out.println("  Phase 3A Classic     : " + resClassicSieve);
            System.out.println("  Phase 3B BitSet      : " + resBitSetSieve);
            System.out.println("  Phase 3C Linear Sieve: " + resLinearSieve);
        }
    }
}