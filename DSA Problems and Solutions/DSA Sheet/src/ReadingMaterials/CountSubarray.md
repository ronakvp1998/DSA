# Sliding Window Counting Patterns: A Complete Guide

Sliding window problems generally fall into two categories:

1. **Optimization** (Find the *longest* or *shortest* valid subarray/substring).
2. **Counting** (Find the *total number* of valid subarrays/substrings).

While optimization problems are straightforward, **counting problems** are notoriously tricky because it is easy to double-count or skip valid subarrays. The secret to mastering them is recognizing that **almost every sliding window counting problem maps to one of five core patterns**.

---

## Core Principle: Monotonicity

Sliding window counting relies on **monotonicity**—a predictable relationship between the window size and its validity:

* **Downward Monotonic ("At Most"):** If a window `[left..right]` is valid, then every smaller sub-window inside it is also valid.
* **Upward Monotonic ("At Least"):** If a window `[left..right]` is valid, then every larger super-window containing it is also valid.

> **Important Note on Return Types:** For an array or string of length $N$, the total number of subarrays is $\frac{N(N + 1)}{2}$. When $N = 10^5$ or $10^6$, this exceeds a 32-bit signed `int` ($\approx 2.14 \times 10^9$). Always use `long` for the counter unless the problem explicitly guarantees the answer fits in an `int`.

---

## Pattern 1: Fixed-Size Window Counting

### When to Use

The problem specifies an exact length $k$ for every subarray or substring (e.g., *"substrings of size 3"*, *"subarrays of length $k$"*).

### Intuition

Maintain a window of exact length $k$. Slide it one step to the right at a time by:

1. Adding the incoming element at `right`.
2. Removing the outgoing element at `right - k` (once `right >= k`).
3. Checking if the window is valid (once `right >= k - 1`) and incrementing `count`.

### Java Template

```java
public long countFixedSize(int[] nums, int k) {
    if (nums == null || nums.length < k || k <= 0) return 0;

    long count = 0;
    long windowSum = 0; // Or a frequency array/map depending on the condition

    for (int right = 0; right < nums.length; right++) {
        // 1. Add incoming element
        windowSum += nums[right];

        // 2. Remove outgoing element when window exceeds size k
        if (right >= k) {
            windowSum -= nums[right - k];
        }

        // 3. Evaluate window once it reaches size k
        if (right >= k - 1 && isValid(windowSum)) {
            count++;
        }
    }
    return count;
}
```

### Complexity

* **Time:** $O(N)$
* **Space:** $O(1)$ (or $O(k)$ if using a HashMap)

### Practice Problems

* **LC 1876:** Substrings of Size Three with Distinct Characters
* **LC 1343:** Number of Sub-arrays of Size K and Average Greater than or Equal to Threshold

---

## Pattern 2: "At Most K" (Monotonic Variable Window)

### When to Use

The problem asks for subarrays where a metric (sum, product, distinct count, score) is **less than** or **at most** $k$, and all elements are non-negative (so expanding the window only increases or maintains the metric).

### Intuition & The Magic Formula: `count += (right - left + 1)`

Fix the right endpoint at `right`, and shrink `left` until the window `[left..right]` is valid. Because the condition is downward monotonic, **every subarray ending at `right` and starting anywhere from `left` to `right` is also valid**:

* `[left .. right]`
* `[left + 1 .. right]`
* ...
* `[right .. right]`

How many such subarrays are there? Exactly `right - left + 1`. Because we group subarrays strictly by their unique ending index `right`, **nothing is ever double-counted**.

### Java Template

```java
public long countAtMostK(int[] nums, int k) {
    if (k < 0) return 0; // Adjust to <= 0 if strict "less than" with positive numbers

    int left = 0;
    long count = 0;
    // State variables (e.g., windowSum, windowProduct, distinctCount)

    for (int right = 0; right < nums.length; right++) {
        // 1. Expand window by including nums[right]
        add(nums[right]);

        // 2. Shrink window from the left while it violates the condition
        while (left <= right && isInvalid()) {
            remove(nums[left]);
            left++;
        }

        // 3. All subarrays ending at 'right' with start in [left..right] are valid
        count += (right - left + 1);
    }
    return count;
}
```

### Complexity

* **Time:** $O(N)$ — both `left` and `right` move at most $N$ times.
* **Space:** $O(1)$ or $O(K)$ depending on state tracking.

### Practice Problems

* **LC 713:** Subarray Product Less Than K
* **LC 2302:** Count Subarrays With Score Less Than K
* **LC 2743:** Count Substrings Without Repeating Character

---

## Pattern 3: "Exactly K" (Inclusion-Exclusion & Three Pointers)

### When to Use

The problem asks for subarrays/substrings with **exactly** $k$ distinct elements, **exactly** $k$ odd numbers, or **exactly** a target sum $k$ (with non-negative numbers).

### Why Standard Sliding Window Fails

When you reach a valid window with exactly $k$ items, you face a dilemma: if you expand `right`, you might miss valid subarrays formed by shrinking `left`; if you shrink `left`, you might lose valid extensions for the next `right`.

There are two clean ways to solve this:

### Approach A: Inclusion-Exclusion (`AtMost(k) - AtMost(k - 1)`)

Every subarray with *at most $k$* items has either $\le k - 1$ items or *exactly $k$* items. Therefore:

$$
\text{Exactly}(k) = \text{AtMost}(k) - \text{AtMost}(k - 1)
$$

```java
public long countExactlyK(int[] nums, int k) {
    return countAtMostK(nums, k) - countAtMostK(nums, k - 1);
}
```

* **Pros:** Extremely easy to write, hard to mess up, reuses Pattern 2 directly.
* **Cons:** Requires two passes over the array ($O(2N) = O(N)$).

### Approach B: Single-Pass Three Pointers (`leftFar`, `leftNear`, `right`)

For each `right`, maintain two left boundaries:

* `leftFar`: The **leftmost** index such that `[leftFar..right]` has exactly $k$ items.
* `leftNear`: The **rightmost** index such that `[leftNear..right]` still has exactly $k$ items.

Every starting index $i \in [\text{leftFar}, \text{leftNear}]$ forms a valid subarray ending at `right`, giving `leftNear - leftFar + 1` subarrays in a single pass.

```java
public long countExactlyKThreePointers(int[] nums, int k) {
    if (k <= 0) return 0;

    Map<Integer, Integer> freq = new HashMap<>();
    int leftFar = 0, leftNear = 0;
    long count = 0;

    for (int right = 0; right < nums.length; right++) {
        freq.merge(nums[right], 1, Integer::sum);

        // If window exceeds k distinct elements, shrink until it has k again
        if (freq.size() > k) {
            while (freq.size() > k) {
                freq.computeIfPresent(nums[leftNear], (key, val) -> val == 1 ? null : val - 1);
                leftNear++;
            }
            // All previous starting positions are now invalid
            leftFar = leftNear;
        }

        // If window has exactly k distinct elements, push leftNear to minimal valid window
        if (freq.size() == k) {
            while (freq.get(nums[leftNear]) > 1) {
                freq.merge(nums[leftNear], -1, Integer::sum);
                leftNear++;
            }
            count += (leftNear - leftFar + 1);
        }
    }
    return count;
}
```

### Practice Problems

* **LC 992:** Subarrays with K Different Integers
* **LC 1248:** Count Number of Nice Subarrays
* **GFG:** Substrings with K Distinct

---

## Pattern 4: "At Least K" (Extension Counting)

### When to Use

The problem asks for subarrays/substrings that contain **at least** $k$ occurrences of something (e.g., *at least one `'a'`, `'b'`, and `'c'`*, *at least $k$ pairs*, *max element appears at least $k$ times*).

### Intuition

This is upward monotonic: once `[left..right]` is valid, **extending `right` all the way to the end of the array (`n - 1`) keeps the window valid**.

There are two equivalent ways to accumulate the count:

1. **Right-Extension Method (`count += n - right`):** While `[left..right]` is valid, every subarray starting at `left` and ending at `right, right + 1, ..., n - 1` is valid. That's `n - right` subarrays. Add `n - right` and shrink `left`.
2. **Left-Prefix Method (`count += left`):** Shrink `left` until `[left..right]` becomes *invalid*. Now `left - 1` was the last valid start index, meaning all start indices `0, 1, ..., left - 1` form valid subarrays ending at `right`. That's `left` subarrays.

### Java Template (Left-Prefix Method — Cleanest)

```java
public long countAtLeastK(int[] nums, int k) {
    int left = 0;
    long count = 0;
    int n = nums.length;

    for (int right = 0; right < n; right++) {
        // 1. Expand window
        add(nums[right]);

        // 2. Shrink while the window is STILL valid
        while (isValid()) {
            // Option A (Right-Extension): count += (n - right);
            remove(nums[left]);
            left++;
        }

        // Option B (Left-Prefix): all start indices in [0 .. left - 1] are valid
        count += left;
    }
    return count;
}
```

*(Use **either** Option A inside the `while` loop **or** Option B after the `while` loop—never both!)*

### Complexity

* **Time:** $O(N)$
* **Space:** $O(1)$ or $O(K)$

### Practice Problems

* **LC 1358:** Number of Substrings Containing All Three Characters
* **LC 2962:** Count Subarrays Where Max Element Appears at Least K Times
* **LC 2537:** Count the Number of Good Subarrays
* **LC 2799:** Count Complete Subarrays in an Array

---

## Pattern 5: Fixed Bounds / Boundary-Index Tracking

### When to Use

The problem asks for subarrays that must **contain** specific required elements (e.g., `minK` and `maxK`) and must **not contain** any forbidden/out-of-bounds elements.

### Intuition

Instead of a `while` loop shrinking `left`, track the **most recent index** of:

* `lastBad`: The most recent out-of-bounds element.
* `lastMin`: The most recent occurrence of `minK`.
* `lastMax`: The most recent occurrence of `maxK`.

For a subarray ending at `right` to be valid, its starting index must be:

* Strictly greater than `lastBad`.
* Less than or equal to `Math.min(lastMin, lastMax)` (so it includes both `minK` and `maxK`).

Therefore, the number of valid subarrays ending at `right` is:

$$
\max(0, \min(\text{lastMin}, \text{lastMax}) - \text{lastBad})
$$

### Java Template

```java
public long countSubarraysWithFixedBounds(int[] nums, int minK, int maxK) {
    long count = 0;
    int lastBad = -1, lastMin = -1, lastMax = -1;

    for (int right = 0; right < nums.length; right++) {
        if (nums[right] < minK || nums[right] > maxK) {
            lastBad = right;
        }
        if (nums[right] == minK) {
            lastMin = right;
        }
        if (nums[right] == maxK) {
            lastMax = right;
        }

        int validStartBound = Math.min(lastMin, lastMax);
        if (validStartBound > lastBad) {
            count += (validStartBound - lastBad);
        }
    }
    return count;
}
```

### Practice Problems

* **LC 2444:** Count Subarrays With Fixed Bounds

---

## When Sliding Window FAILS (Critical Pitfall)

Sliding window **only works when the window condition is monotonic**.

If an array contains **negative numbers** and asks for *"Subarray Sum Equals K"* (e.g., **LC 560**), expanding `right` can decrease the sum and shrinking `left` can increase the sum. You can no longer decide when to move `left`.

* **What to use instead:** **Prefix Sum + HashMap** (count how many previous prefix sums equal `currentPrefixSum - k`).

---

## Quick-Reference Cheat Sheet

| Pattern | Trigger Keywords | Core Formula | Time |
| --- | --- | --- | --- |
| **1. Fixed Size** | "of size $k$", "length $k$" | `if (right >= k - 1 && valid) count++` | $O(N)$ |
| **2. At Most K** | "at most $k$", "less than $k$", "without repeating" | `count += (right - left + 1)` | $O(N)$ |
| **3. Exactly K** | "exactly $k$" (non-negative / counts) | `atMost(k) - atMost(k - 1)` OR `leftNear - leftFar + 1` | $O(N)$ |
| **4. At Least K** | "at least $k$", "contains all", "complete" | `count += left` (after shrink) OR `count += n - right` (during shrink) | $O(N)$ |
| **5. Fixed Bounds** | "min is `minK` and max is `maxK`" | `count += Math.max(0, Math.min(lastMin, lastMax) - lastBad)` | $O(N)$ |
| **Non-Monotonic** | Negative numbers + target sum | **Prefix Sum + HashMap** (Not Sliding Window) | $O(N)$ |