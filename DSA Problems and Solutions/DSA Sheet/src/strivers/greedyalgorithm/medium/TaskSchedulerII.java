package strivers.greedyalgorithm.medium;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ============================================================================
 * 1. HEADER & PROBLEM CONTEXT
 * ============================================================================
 *
 * Problem: 2365. Task Scheduler II (LeetCode - Medium)
 *
 * Formal Problem Statement:
 * You are given a 0-indexed array of positive integers `tasks`, representing
 * tasks that need to be completed in order, where `tasks[i]` represents the
 * type of the ith task.
 *
 * You are also given a positive integer `space`, which represents the minimum
 * number of days that must pass after the completion of a task before another
 * task of the same type can be performed.
 *
 * Each day, until all tasks have been completed, you must either:
 * - Complete the next task from `tasks`, or
 * - Take a break.
 *
 * Return the minimum number of days needed to complete all tasks.
 *
 * Input Format:
 * - int[] tasks : 0-indexed array of positive integers representing task types.
 * - int space   : Positive integer representing the required cooldown days
 *                 between two tasks of the same type.
 *
 * Output Format:
 * - long        : Minimum number of days needed to complete all tasks.
 *                 (Must be `long` because with `tasks.length = 10^5` and
 *                 `space = 10^5`, total days can reach ~10^10, overflowing
 *                 32-bit `Integer.MAX_VALUE`).
 *
 * Constraints:
 * - 1 <= tasks.length <= 10^5
 * - 1 <= tasks[i] <= 10^9
 * - 1 <= space <= tasks.length
 *
 * Examples:
 *
 * Example 1:
 *   Input:  tasks = [1,2,1,2,3,1], space = 3
 *   Output: 9
 *   Explanation:
 *     One way to complete all tasks in 9 days is as follows:
 *     - Day 1: Complete the 0th task (type 1). Next valid day for type 1: 1 + 3 + 1 = 5.
 *     - Day 2: Complete the 1st task (type 2). Next valid day for type 2: 2 + 3 + 1 = 6.
 *     - Day 3: Take a break.
 *     - Day 4: Take a break.
 *     - Day 5: Complete the 2nd task (type 1). Next valid day for type 1: 5 + 3 + 1 = 9.
 *     - Day 6: Complete the 3rd task (type 2). Next valid day for type 2: 6 + 3 + 1 = 10.
 *     - Day 7: Complete the 4th task (type 3). (Or break Day 7 & complete Day 8).
 *     - Day 8: Take a break.
 *     - Day 9: Complete the 5th task (type 1).
 *     It can be shown that the tasks cannot be completed in less than 9 days.
 *
 * Example 2:
 *   Input:  tasks = [5,8,8,5], space = 2
 *   Output: 6
 *   Explanation:
 *     - Day 1: Complete the 0th task (type 5). Next valid day for type 5: 4.
 *     - Day 2: Complete the 1st task (type 8). Next valid day for type 8: 5.
 *     - Day 3: Take a break.
 *     - Day 4: Take a break.
 *     - Day 5: Complete the 2nd task (type 8).
 *     - Day 6: Complete the 3rd task (type 5).
 *     Total days = 6.
 *
 * ============================================================================
 * 2.2. PROGRESSIVE IMPLEMENTATION ROADMAP (NON-DP PROBLEM)
 * ============================================================================
 * - Phase 1: Optimal Approach     -> Greedy single-pass scheduling with a
 *                                    HashMap storing each task's next valid day.
 * - Phase 2: Brute Force Approach -> Backward linear scan over previously
 *                                    completed days to enforce cooldowns.
 * - Phase 3: Alternative Approach -> Declarative Java 8 Stream API pipeline
 *                                    with stateful clock tracking.
 */
public class TaskSchedulerII {

    /**
     * ========================================================================
     * PHASE 1: OPTIMAL APPROACH (Greedy Scheduling + HashMap)
     * ========================================================================
     *
     * Detailed Intuition:
     * Because tasks must be executed in strict sequential order, there is no
     * reordering choice—only the decision of whether to execute the next task
     * immediately or take breaks until its cooldown expires. Greedily executing
     * every task on its earliest valid day is always optimal because delaying
     * a task can never reduce the completion time of subsequent tasks.
     *
     * Maintain:
     * 1. `currentDay`: tracks the current day (starts at 0).
     * 2. `nextAvailableDay`: a `Map<Integer, Long>` mapping each `taskType` to
     *    the earliest day it can next be performed (`completedDay + space + 1`).
     *
     * HashMap<Integer, Long> nextAvailableDay saves:
     * Key (Integer): The task type (tasks[i]).
     * Value (Long): The earliest next valid day that task type is allowed to run again (currentDay + space + 1).
     *
     * For each `task` in `tasks`:
     * - Advance `currentDay` by 1.
     * - Check `nextAvailableDay.getOrDefault(task, 0L)`.
     * - Fast-forward `currentDay = Math.max(currentDay, earliestValidDay)` to
     *   skip all required break days in O(1) time.
     * - Record `nextAvailableDay.put(task, currentDay + space + 1L)`.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N) average, where N = tasks.length (one O(1)
     *                     HashMap lookup and insertion per task).
     * - Space Complexity: O(U) total, where U <= N is the number of distinct
     *                     task types.
     *                     - Auxiliary Stack Space: O(1) (fixed primitive locals).
     *                     - Heap Space: O(U) for the `HashMap<Integer, Long>`.
     */
    public long taskSchedulerIIOptimal(int[] tasks, int space) {
        Map<Integer, Long> nextAvailableDay = new HashMap<>();
        long currentDay = 0L;

        for (int task : tasks) {
            currentDay = Math.max(currentDay + 1L, nextAvailableDay.getOrDefault(task, 0L));
            nextAvailableDay.put(task, currentDay + space + 1L);
        }

        return currentDay;
    }

    /**
     * ========================================================================
     * PHASE 2: BRUTE FORCE APPROACH (Backward Linear Scan)
     * ========================================================================
     *
     * Detailed Intuition:
     * The "Think It" approach avoids hashing by storing the exact day each
     * task `i` was completed in an array `completedDay[i]`.
     *
     * When scheduling `tasks[i]`:
     * - Start with `day = (i == 0) ? 1 : completedDay[i - 1] + 1`.
     * - Scan backwards from `j = i - 1` down to `0` to find the most recent
     *   occurrence of `tasks[i]`.
     * - If found at index `j`, enforce `day = Math.max(day, completedDay[j] + space + 1L)`
     *   and stop scanning.
     *
     * Transition to Optimal (Phase 1):
     * Scanning backwards takes O(N) per task, leading to O(N^2) worst-case
     * time (which will TLE for `N = 10^5`). Phase 1 replaces the backward scan
     * with an O(1) `HashMap` lookup.
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N^2) worst-case (e.g., all tasks are distinct, so
     *                     every backward scan traverses to index 0).
     * - Space Complexity: O(N) total.
     *                     - Auxiliary Stack Space: O(1) (primitive loop locals).
     *                     - Heap Space: O(N) for the `long[] completedDay` array.
     */
    public long taskSchedulerIIBruteForce(int[] tasks, int space) {
        int n = tasks.length;
        long[] completedDay = new long[n];

        for (int i = 0; i < n; i++) {
            long day = (i == 0) ? 1L : completedDay[i - 1] + 1L;

            for (int j = i - 1; j >= 0; j--) {
                if (tasks[j] == tasks[i]) {
                    day = Math.max(day, completedDay[j] + space + 1L);
                    break;
                }
            }

            completedDay[i] = day;
        }

        return completedDay[n - 1];
    }

    /**
     * ========================================================================
     * PHASE 3: ALTERNATIVE APPROACH (Java 8 Stream API)
     * ========================================================================
     *
     * Detailed Intuition:
     * Transitioning from the imperative loop in Phase 1 to a Java 8 Stream
     * pipeline, we stream `tasks` sequentially via `Arrays.stream(tasks)` and
     * maintain the running clock in an `AtomicLong` alongside the cooldown
     * `HashMap`.
     *
     * Note: Because each task's execution day depends strictly on the previous
     * task's completion day, this stream must remain sequential (never `.parallel()`).
     *
     * Complexity Analysis:
     * - Time Complexity:  O(N) average, where N = tasks.length.
     * - Space Complexity: O(U) total, where U <= N is the number of distinct
     *                     task types.
     *                     - Auxiliary Stack Space: O(1) (constant stream depth).
     *                     - Heap Space: O(U) for the `HashMap` + O(1) for the
     *                       `AtomicLong` and stream pipeline objects.
     */
    public long taskSchedulerIIStream(int[] tasks, int space) {
        Map<Integer, Long> nextAvailableDay = new HashMap<>();
        AtomicLong currentDay = new AtomicLong(0L);

        Arrays.stream(tasks).forEach(task -> {
            long scheduledDay = Math.max(
                    currentDay.get() + 1L,
                    nextAvailableDay.getOrDefault(task, 0L)
            );
            currentDay.set(scheduledDay);
            nextAvailableDay.put(task, scheduledDay + space + 1L);
        });

        return currentDay.get();
    }

    /**
     * ========================================================================
     * 4. TESTING SUITE
     * ========================================================================
     * Tests all approaches on standard LeetCode examples, boundary cases
     * (single task, all distinct, all identical), and a 32-bit int overflow
     * stress test.
     */
    public static void main(String[] args) {
        TaskSchedulerII solver = new TaskSchedulerII();

        Object[][] testCases = {
                // { Test Name, tasks, space, expectedDays }
                { "Example 1 (Standard)",      new int[]{1, 2, 1, 2, 3, 1}, 3,  9L },
                { "Example 2 (Standard)",      new int[]{5, 8, 8, 5},       2,  6L },
                { "Edge: Single Task",         new int[]{1000000000},       1,  1L },
                { "Edge: All Distinct",        new int[]{1, 2, 3, 4, 5},    5,  5L },
                { "Edge: All Identical",       new int[]{7, 7, 7, 7},       3, 13L },
                { "Edge: Space == 1",          new int[]{4, 4, 4},          1,  5L }
        };

        System.out.println("Running Test Suite for 2365. Task Scheduler II...\n");

        Arrays.stream(testCases).forEach(tc -> {
            String name = (String) tc[0];
            int[] tasks = (int[]) tc[1];
            int space = (int) tc[2];
            long expected = (long) tc[3];

            long resOpt = solver.taskSchedulerIIOptimal(tasks, space);
            long resBrute = solver.taskSchedulerIIBruteForce(tasks, space);
            long resStream = solver.taskSchedulerIIStream(tasks, space);

            boolean passed = (resOpt == expected)
                    && (resBrute == expected)
                    && (resStream == expected);

            System.out.printf("[%s] %-24s | Expected: %4d | Opt: %4d | Brute: %4d | Stream: %4d%n",
                    passed ? "PASS" : "FAIL", name, expected, resOpt, resBrute, resStream);
        });

        // Stress Test: 32-bit Integer Overflow Case
        // 100,000 identical tasks with space = 100,000 -> 1 + (99,999 * 100,001) = 10,000,000,000
        int n = 100_000;
        int[] overflowTasks = new int[n];
        Arrays.fill(overflowTasks, 1);
        long expectedOverflow = 1L + (long) (n - 1) * (n + 1);

        long optOverflow = solver.taskSchedulerIIOptimal(overflowTasks, n);
        long streamOverflow = solver.taskSchedulerIIStream(overflowTasks, n);
        boolean overflowPassed = (optOverflow == expectedOverflow) && (streamOverflow == expectedOverflow);

        System.out.printf("[%s] %-24s | Expected: %d | Opt: %d | Brute: SKIP | Stream: %d%n",
                overflowPassed ? "PASS" : "FAIL", "Edge: Int Overflow (10^5)",
                expectedOverflow, optOverflow, streamOverflow);
    }
}