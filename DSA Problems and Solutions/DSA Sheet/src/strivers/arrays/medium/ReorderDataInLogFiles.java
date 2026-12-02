package strivers.arrays.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * =================================================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * =================================================================================================
 *
 * Problem: 937. Reorder Data in Log Files (Medium)
 * Topics:  Array, String, Sorting
 *
 * Exact Problem Statement:
 * You are given an array of logs. Each log is a space-delimited string of words, where the first
 * word is the identifier.
 *
 * There are two types of logs:
 * - Letter-logs: All words (except the identifier) consist of lowercase English letters.
 * - Digit-logs:  All words (except the identifier) consist of digits.
 *
 * Reorder these logs so that:
 * 1. The letter-logs come before all digit-logs.
 * 2. The letter-logs are sorted lexicographically by their contents. If their contents are the
 *    same, then sort them lexicographically by their identifiers.
 * 3. The digit-logs maintain their relative ordering.
 *
 * Return the final order of the logs.
 *
 * Input Format:
 * - logs : String[] — non-empty array of space-delimited log strings.
 *
 * Output Format:
 * - String[] — reordered array with sorted letter-logs followed by original-order digit-logs.
 *
 * Examples:
 * - Example 1:
 *   Input:  logs = ["dig1 8 1 5 1", "let1 art can", "dig2 3 6", "let2 own kit dig", "let3 art zero"]
 *   Output: ["let1 art can", "let3 art zero", "let2 own kit dig", "dig1 8 1 5 1", "dig2 3 6"]
 *   Explanation:
 *     The letter-log contents are all different, so their ordering is
 *     "art can", "art zero", "own kit dig".
 *     The digit-logs have a relative order of "dig1 8 1 5 1", "dig2 3 6".
 *
 * - Example 2:
 *   Input:  logs = ["a1 9 2 3 1", "g1 act car", "zo4 4 7", "ab1 off key dog", "a8 act zoo"]
 *   Output: ["g1 act car", "a8 act zoo", "ab1 off key dog", "a1 9 2 3 1", "zo4 4 7"]
 *
 * Constraints:
 * - 1 <= logs.length <= 100
 * - 3 <= logs[i].length <= 100
 * - All the tokens of logs[i] are separated by a single space.
 * - logs[i] is guaranteed to have an identifier and at least one word after the identifier.
 *
 * =================================================================================================
 * CONCEPTUAL VISUALIZATION (Non-DP: Parse -> Partition -> Sort Letters Only -> Merge)
 * =================================================================================================
 *
 * Primary Example 1:
 *   Input: ["dig1 8 1 5 1", "let1 art can", "dig2 3 6", "let2 own kit dig", "let3 art zero"]
 *
 * Step 1 — Classify Each Log in O(idLength) by Inspecting the 1st Character After the 1st Space:
 *   (WARNING: Never inspect charAt(0) — identifiers like "a1" or "let1" can mix letters & digits!)
 *
 *   Log               | First Space | 1st Content Char | Type        | Parsed (id | content)
 *   ------------------+-------------+------------------+-------------+--------------------------
 *   "dig1 8 1 5 1"    | idx = 4     | '8' (digit)      | Digit-Log   | (keep as-is, order #1)
 *   "let1 art can"    | idx = 4     | 'a' (letter)     | Letter-Log  | id="let1" | "art can"
 *   "dig2 3 6"        | idx = 4     | '3' (digit)      | Digit-Log   | (keep as-is, order #2)
 *   "let2 own kit dig"| idx = 4     | 'o' (letter)     | Letter-Log  | id="let2" | "own kit dig"
 *   "let3 art zero"   | idx = 4     | 'a' (letter)     | Letter-Log  | id="let3" | "art zero"
 *
 * Step 2 — Sort ONLY Letter-Logs by (content ASC, then id ASC):
 *   1. "art can"     (id = "let1") -> "let1 art can"
 *   2. "art zero"    (id = "let3") -> "let3 art zero"
 *   3. "own kit dig" (id = "let2") -> "let2 own kit dig"
 *
 * Step 3 — Append Unsorted Digit-Logs in Original Relative Order:
 *   4. "dig1 8 1 5 1"
 *   5. "dig2 3 6"
 *
 * Final Output:
 *   ["let1 art can", "let3 art zero", "let2 own kit dig", "dig1 8 1 5 1", "dig2 3 6"]
 *
 * =================================================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (Non-DP Problem)
 * =================================================================================================
 * - Phase 1  (Optimal - Recommended)    : Partition + Pre-Parsed Letter-Log Sort -> O(N*M + L*M log L)
 * - Phase 2  (Brute Force / Baseline)   : Arrays.sort with Regex split(" ", 2)   -> O(M * N log N)
 * - Phase 3A (Alternative - Streams)    : Java 8 partitioningBy + Stream.concat  -> O(N*M + L*M log L)
 * - Phase 3B (Alternative - Zero-Alloc) : Stable Arrays.sort + Index-Range Cmp   -> O(M * N log N)
 *
 * Complexity Notation:
 * - N = total number of logs (logs.length)
 * - L = number of letter-logs (0 <= L <= N)
 * - M = maximum length of a log string (logs[i].length())
 * =================================================================================================
 */
public class ReorderDataInLogFiles {

    /* =============================================================================================
     * PHASE 1: OPTIMAL APPROACH — Partition + Pre-Parsed Letter-Logs (Zero Regex, Sort Letters Only)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Two hidden inefficiencies slow down naive comparator solutions:
     *   1) Sorting ALL N logs even though digit-logs never need to be compared or moved relative
     *      to each other. If 90% of logs are digit-logs, sorting only L letter-logs saves massive work.
     *   2) Re-splitting strings inside the comparator runs O(L log L) times! Pre-parsing each
     *      letter-log ONCE into a lightweight `LetterLog(raw, id, content)` object using
     *      `indexOf(' ')` avoids both regex overhead (`String.split`) and repeated substring parsing
     *      during sorting.
     * - Additionally, partitioning explicitly guarantees digit-log order preservation regardless of
     *   whether the underlying sort implementation is stable.
     *
     * Steps:
     * 1. Guard against null/empty inputs.
     * 2. Scan `logs` once: locate the first space via `indexOf(' ')`.
     *    - If the next character is a digit -> append raw string to `digitLogs`.
     *    - Otherwise -> pre-parse into `new LetterLog(log, spaceIdx)` and add to `letterLogs`.
     * 3. Sort `letterLogs` by `content` ascending, breaking ties by `id` ascending.
     * 4. Combine sorted `letterLogs` followed by `digitLogs` into the output `String[]`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * M + L * M * log L)
     *   - Partition & pre-parsing: O(N * M) total (each character scanned at most once).
     *   - Sorting L letter-logs:   O(L * M * log L) — each comparison compares up to M chars.
     *   - Merging into result:     O(N).
     *   - Worst case (all letter-logs, L = N): O(M * N log N).
     *   - Best case  (all digit-logs,  L = 0): O(N * M) linear time!
     * - Space Complexity:
     *   - Heap Space:            O(L * M + N) — stores pre-sliced `id`/`content` strings for L
     *                            letter-logs, the two partition lists, TimSort's O(L) merge buffer,
     *                            and the O(N) output array.
     *   - Auxiliary Stack Space: O(1) — iterative partitioning and iterative TimSort.
     * =============================================================================================
     */
    public String[] reorderLogFilesOptimalPartition(String[] logs) {
        if (logs == null || logs.length == 0) {
            return new String[0];
        }

        List<LetterLog> letterLogs = new ArrayList<LetterLog>();
        List<String> digitLogs = new ArrayList<String>();

        // Step 1: Partition logs and pre-parse letter-logs exactly once
        for (String log : logs) {
            int spaceIdx = log.indexOf(' ');
            if (Character.isDigit(log.charAt(spaceIdx + 1))) {
                digitLogs.add(log);
            } else {
                letterLogs.add(new LetterLog(log, spaceIdx));
            }
        }

        // Step 2: Sort ONLY letter-logs (content first, then identifier)
        Comparator<LetterLog> letterLogOrder = (LetterLog a, LetterLog b) -> {
            int contentCmp = a.content.compareTo(b.content);
            if (contentCmp != 0) {
                return contentCmp;
            }
            return a.id.compareTo(b.id);
        };
        letterLogs.sort(letterLogOrder);

        // Step 3: Assemble output -> sorted letter-logs followed by preserved-order digit-logs
        String[] result = new String[logs.length];
        int writeIdx = 0;
        for (LetterLog letterLog : letterLogs) {
            result[writeIdx++] = letterLog.raw;
        }
        for (String digitLog : digitLogs) {
            result[writeIdx++] = digitLog;
        }

        return result;
    }

    /** Pre-parsed wrapper avoiding repeated indexOf/substring calls during sorting. */
    private static final class LetterLog {
        final String raw;
        final String id;
        final String content;

        LetterLog(String raw, int spaceIdx) {
            this.raw = raw;
            this.id = raw.substring(0, spaceIdx);
            this.content = raw.substring(spaceIdx + 1);
        }
    }

    /* =============================================================================================
     * PHASE 2: BRUTE FORCE APPROACH — Arrays.sort with Regex split(" ", 2) Inside Comparator
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition ("Think It" Baseline vs. Phase 1):
     *   The most immediate way candidates solve this problem is to hand the entire `logs` array
     *   to `Arrays.sort()` with a custom comparator that calls `log.split(" ", 2)` on every pair
     *   of logs to separate `[identifier, content]`.
     * - Why it works:
     *   Java's `Arrays.sort(Object[], Comparator)` uses TimSort, which is GUARANTEED STABLE.
     *   Returning `0` whenever two digit-logs are compared preserves their original relative order.
     * - Why Phase 1 beats this:
     *   1) `String.split(" ", 2)` invokes regex parsing and allocates a `String[2]` + 2 substrings
     *      on EVERY comparison (O(N log N) times), creating heavy GC churn.
     *   2) Every digit-log participates in O(N log N) sorting comparisons unnecessarily.
     *   (Note: We copy `logs` first so the caller's input array is not mutated.)
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M * N log N) — up to O(N log N) comparisons, each splitting and
     *                     comparing strings of length up to M.
     * - Space Complexity:
     *   - Heap Space:            O(N) live space for the copied array + TimSort merge buffer,
     *                            plus O(M * N log N) transient garbage from repeated `split()` calls.
     *   - Auxiliary Stack Space: O(1) — iterative TimSort.
     * =============================================================================================
     */
    public String[] reorderLogFilesBruteForceSplitSort(String[] logs) {
        if (logs == null || logs.length == 0) {
            return new String[0];
        }

        String[] result = Arrays.copyOf(logs, logs.length);

        Comparator<String> logComparator = (String log1, String log2) -> {
            String[] split1 = log1.split(" ", 2);
            String[] split2 = log2.split(" ", 2);

            boolean isDigit1 = Character.isDigit(split1[1].charAt(0));
            boolean isDigit2 = Character.isDigit(split2[1].charAt(0));

            // Case 1: Both are letter-logs -> compare content, then identifier
            if (!isDigit1 && !isDigit2) {
                int contentCmp = split1[1].compareTo(split2[1]);
                if (contentCmp != 0) {
                    return contentCmp;
                }
                return split1[0].compareTo(split2[0]);
            }

            // Case 2: One letter-log and one digit-log -> letter-log comes first
            if (!isDigit1 && isDigit2) {
                return -1;
            }
            if (isDigit1 && !isDigit2) {
                return 1;
            }

            // Case 3: Both are digit-logs -> return 0 so stable TimSort keeps relative order
            return 0;
        };

        Arrays.sort(result, logComparator);
        return result;
    }

    /* =============================================================================================
     * PHASE 3A: ALTERNATIVE APPROACH — Idiomatic Java 8 Stream API (partitioningBy + Stream.concat)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Declarative Functional Style of Phase 1):
     *   Expresses Phase 1's partition-then-sort strategy purely with Java 8 Streams:
     *     1) `Collectors.partitioningBy(isLetterLog)` splits the stream into two guaranteed
     *        non-null buckets: `Boolean.TRUE` (letter-logs) and `Boolean.FALSE` (digit-logs),
     *        preserving encounter order in both.
     *     2) Sort ONLY the `Boolean.TRUE` stream using a zero-regex `indexOf(' ')` comparator.
     *     3) Concatenate sorted letter-logs and untouched digit-logs via `Stream.concat(...)` and
     *        materialize directly into `String[]` via `toArray(String[]::new)`.
     * - Trade-off vs. Phase 1: Extremely clean and expressive for Java 8 codebases, with a slight
     *   constant-factor overhead from computing `substring` inside the comparator instead of
     *   pre-parsing once.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N * M + L * M * log L) -> O(M * N log N) worst case.
     * - Space Complexity:
     *   - Heap Space:            O(N) for the partitioned map lists, Stream.sorted() buffer, and
     *                            output array (plus transient substring objects during comparisons).
     *   - Auxiliary Stack Space: O(1) — iterative stream pipeline and TimSort.
     * =============================================================================================
     */
    public String[] reorderLogFilesAlternativeJava8Stream(String[] logs) {
        if (logs == null || logs.length == 0) {
            return new String[0];
        }

        // Step 1: Partition into TRUE (letter-logs) and FALSE (digit-logs), preserving order
        Map<Boolean, List<String>> partitioned = Arrays.stream(logs)
                .collect(Collectors.partitioningBy(ReorderDataInLogFiles::isLetterLog));

        // Step 2: Clean comparator for letter-logs only (using indexOf instead of regex split)
        Comparator<String> letterLogOrder = (String log1, String log2) -> {
            int space1 = log1.indexOf(' ');
            int space2 = log2.indexOf(' ');

            String content1 = log1.substring(space1 + 1);
            String content2 = log2.substring(space2 + 1);

            int contentCmp = content1.compareTo(content2);
            if (contentCmp != 0) {
                return contentCmp;
            }
            return log1.substring(0, space1).compareTo(log2.substring(0, space2));
        };

        // Step 3: Sort only letter-logs and concatenate with untouched digit-logs
        Stream<String> sortedLetters = partitioned.get(Boolean.TRUE)
                .stream()
                .sorted(letterLogOrder);

        Stream<String> preservedDigits = partitioned.get(Boolean.FALSE).stream();

        return Stream.concat(sortedLetters, preservedDigits)
                .toArray(String[]::new);
    }

    private static boolean isLetterLog(String log) {
        int spaceIdx = log.indexOf(' ');
        return Character.isLetter(log.charAt(spaceIdx + 1));
    }

    /* =============================================================================================
     * PHASE 3B: ALTERNATIVE APPROACH — Zero-Allocation Stable Arrays.sort (Character-Range Compare)
     * =============================================================================================
     *
     * Detailed Intuition:
     * - Logical Transition (Memory-Conscious Interview Follow-Up: "Avoid ALL String Allocations!"):
     *   Phase 1 allocates `LetterLog` + substring copies; Phase 2 allocates `split()` arrays;
     *   Phase 3A allocates `substring()` objects during comparisons.
     * - By writing a lightweight helper `compareRange(s1, start1, end1, s2, start2, end2)`, we can
     *   compare both the content slice `[spaceIdx + 1, length)` and the identifier slice
     *   `[0, spaceIdx)` directly via `charAt()` — creating ZERO String/array allocations per
     *   comparison!
     * - If mutating the input array in place is allowed, this requires NO extra lists and NO extra
     *   Strings at all — only TimSort's internal reference merge buffer.
     *   (Here we copy `logs` once solely so the test suite can pass the same input to all phases.)
     *
     * Complexity Analysis:
     * - Time Complexity:  O(M * N log N) — TimSort comparisons with zero allocation overhead.
     * - Space Complexity:
     *   - Heap Space:            O(N) for the defensive output copy and TimSort's reference merge
     *                            buffer; ZERO per-comparison heap allocations.
     *   - Auxiliary Stack Space: O(1) — strictly iterative.
     * =============================================================================================
     */
    public String[] reorderLogFilesAlternativeZeroAllocSort(String[] logs) {
        if (logs == null || logs.length == 0) {
            return new String[0];
        }

        String[] result = Arrays.copyOf(logs, logs.length);

        Comparator<String> zeroAllocComparator = (String log1, String log2) -> {
            int space1 = log1.indexOf(' ');
            int space2 = log2.indexOf(' ');

            boolean isDigit1 = Character.isDigit(log1.charAt(space1 + 1));
            boolean isDigit2 = Character.isDigit(log2.charAt(space2 + 1));

            // Both are letter-logs: compare content range, then identifier range without substrings
            if (!isDigit1 && !isDigit2) {
                int contentCmp = compareRange(
                        log1, space1 + 1, log1.length(),
                        log2, space2 + 1, log2.length()
                );
                if (contentCmp != 0) {
                    return contentCmp;
                }
                return compareRange(log1, 0, space1, log2, 0, space2);
            }

            if (!isDigit1 && isDigit2) {
                return -1;
            }
            if (isDigit1 && !isDigit2) {
                return 1;
            }
            return 0;
        };

        Arrays.sort(result, zeroAllocComparator);
        return result;
    }

    /** Lexicographically compares s1[start1..end1) and s2[start2..end2) with zero heap allocation. */
    private static int compareRange(
            String s1, int start1, int end1,
            String s2, int start2, int end2
    ) {
        int len1 = end1 - start1;
        int len2 = end2 - start2;
        int minLen = Math.min(len1, len2);

        for (int i = 0; i < minLen; i++) {
            char c1 = s1.charAt(start1 + i);
            char c2 = s2.charAt(start2 + i);
            if (c1 != c2) {
                return c1 - c2;
            }
        }
        return Integer.compare(len1, len2);
    }

    /* =============================================================================================
     * 4. TESTING SUITE
     * =============================================================================================
     */
    public static void main(String[] args) {
        ReorderDataInLogFiles solver = new ReorderDataInLogFiles();

        runTest(
                solver,
                "Test 1: LeetCode Example 1 (Standard Mixed Logs)",
                new String[]{
                        "dig1 8 1 5 1", "let1 art can", "dig2 3 6",
                        "let2 own kit dig", "let3 art zero"
                },
                new String[]{
                        "let1 art can", "let3 art zero", "let2 own kit dig",
                        "dig1 8 1 5 1", "dig2 3 6"
                }
        );

        runTest(
                solver,
                "Test 2: LeetCode Example 2 (Alphanumeric Identifiers)",
                new String[]{
                        "a1 9 2 3 1", "g1 act car", "zo4 4 7",
                        "ab1 off key dog", "a8 act zoo"
                },
                new String[]{
                        "g1 act car", "a8 act zoo", "ab1 off key dog",
                        "a1 9 2 3 1", "zo4 4 7"
                }
        );

        runTest(
                solver,
                "Test 3: Edge Case — Identical Contents (Lexicographical ID Tie-Breaker)",
                new String[]{
                        "let2 art can", "let1 art can", "let10 art can", "dig1 9 8"
                },
                new String[]{
                        "let1 art can", "let10 art can", "let2 art can", "dig1 9 8"
                }
        );

        runTest(
                solver,
                "Test 4: Edge Case — Prefix Content Ordering ('b' vs 'b c')",
                new String[]{
                        "a2 b c", "a1 b", "d1 1 2"
                },
                new String[]{
                        "a1 b", "a2 b c", "d1 1 2"
                }
        );

        runTest(
                solver,
                "Test 5: Zero-Letter-Logs Edge Case — All Digit-Logs (Preserve Relative Order)",
                new String[]{
                        "d9 9 9", "d1 1 2", "d5 5 5"
                },
                new String[]{
                        "d9 9 9", "d1 1 2", "d5 5 5"
                }
        );

        runTest(
                solver,
                "Test 6: Zero-Digit-Logs Edge Case — All Letter-Logs",
                new String[]{
                        "id3 zoo", "id1 alpha", "id2 alpha"
                },
                new String[]{
                        "id1 alpha", "id2 alpha", "id3 zoo"
                }
        );

        runTest(
                solver,
                "Test 7: Edge Case — Single Log Entry",
                new String[]{"dig1 0"},
                new String[]{"dig1 0"}
        );

        runTest(
                solver,
                "Test 8: Zero-Value Defensive Edge Case — Empty Logs Array",
                new String[]{},
                new String[]{}
        );
    }

    private static void runTest(
            ReorderDataInLogFiles solver,
            String testName,
            String[] logs,
            String[] expected
    ) {
        String[] resOptimal    = solver.reorderLogFilesOptimalPartition(logs);
        String[] resBruteForce = solver.reorderLogFilesBruteForceSplitSort(logs);
        String[] resJava8      = solver.reorderLogFilesAlternativeJava8Stream(logs);
        String[] resZeroAlloc  = solver.reorderLogFilesAlternativeZeroAllocSort(logs);

        boolean allPassed = Arrays.equals(expected, resOptimal)
                && Arrays.equals(expected, resBruteForce)
                && Arrays.equals(expected, resJava8)
                && Arrays.equals(expected, resZeroAlloc);

        System.out.println(testName + " -> " + (allPassed ? "PASS" : "FAIL"));
        if (!allPassed) {
            System.out.println("  Expected             : " + Arrays.toString(expected));
            System.out.println("  Phase 1 Partition    : " + Arrays.toString(resOptimal));
            System.out.println("  Phase 2 Split Sort   : " + Arrays.toString(resBruteForce));
            System.out.println("  Phase 3A Java8 Stream: " + Arrays.toString(resJava8));
            System.out.println("  Phase 3B Zero-Alloc  : " + Arrays.toString(resZeroAlloc));
        }
    }
}