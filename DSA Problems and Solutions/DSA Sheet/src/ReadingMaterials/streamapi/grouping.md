# Java Stream API: `Collectors.groupingBy` Guide

The `Collectors.groupingBy` method in Java's Stream API is used to group elements of a stream based on a specific property or condition. It functions similarly to the `GROUP BY` clause in SQL, returning a `Map` where the keys are the grouping criteria and the values are the grouped elements (or aggregated results).

---

## Sample Data Model

All examples in this guide use the following `Employee` record and sample list:

```java
import java.util.*;
import java.util.stream.Collectors;

record Employee(String name, String department, String city, double salary) {}

List<Employee> employees = List.of(
        new Employee("Alice", "Engineering", "New York", 95000),
        new Employee("Bob", "Engineering", "San Francisco", 110000),
        new Employee("Charlie", "HR", "New York", 65000),
        new Employee("Diana", "HR", "Chicago", 70000),
        new Employee("Eve", "Sales", "San Francisco", 85000),
        new Employee("Frank", "Engineering", "New York", 105000)
);
```

---

## The 3 Variations of `Collectors.groupingBy`

`Collectors.groupingBy` has three overloaded signatures:

1. `groupingBy(classifier)`
2. `groupingBy(classifier, downstream)`
3. `groupingBy(classifier, mapFactory, downstream)`

---

### Variation 1: Single Argument (`classifier`)

```java
public static <T, K> Collector<T, ?, Map<K, List<T>>> groupingBy(
        Function<? super T, ? extends K> classifier
)
```

* **What it does:** Groups elements by the key returned by the `classifier` function.
* **Default behavior:** Returns a `HashMap` where each value is a `List` of matching elements (`Map<K, List<T>>`).

#### Example: Group Employees by Department

```java
Map<String, List<Employee>> byDepartment = employees.stream()
        .collect(Collectors.groupingBy(Employee::department));

byDepartment.forEach((dept, empList) ->
        System.out.println(dept + ": " + empList)
);
```

**Output:**

```text
Engineering: [Employee[name=Alice...], Employee[name=Bob...], Employee[name=Frank...]]
HR: [Employee[name=Charlie...], Employee[name=Diana...]]
Sales: [Employee[name=Eve...]]
```

---

### Variation 2: Two Arguments (`classifier`, `downstream`)

```java
public static <T, K, A, D> Collector<T, ?, Map<K, D>> groupingBy(
        Function<? super T, ? extends K> classifier,
        Collector<? super T, A, D> downstream
)
```

* **What it does:** Groups elements using the `classifier` and then applies a **downstream collector** to reduce or transform the values in each group.
* **Default behavior:** Returns a `HashMap<K, D>`, where `D` is the result type of the downstream collector.

#### Example A: Counting Elements per Group (`Collectors.counting()`)

```java
Map<String, Long> countByDept = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.counting()
        ));
// Output: {Engineering=3, HR=2, Sales=1}
```

#### Example B: Summing or Averaging (`summingDouble` / `averagingDouble`)

```java
Map<String, Double> avgSalaryByDept = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
        ));
// Output: {Engineering=103333.33, HR=67500.0, Sales=85000.0}
```

#### Example C: Transforming Grouped Values (`Collectors.mapping()`)

If you only want the names of employees in each department rather than the full `Employee` objects:

```java
Map<String, List<String>> namesByDept = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.mapping(Employee::name, Collectors.toList())
        ));
// Output: {Engineering=[Alice, Bob, Frank], HR=[Charlie, Diana], Sales=[Eve]}
```

#### Example D: Multi-Level Grouping (Nested `groupingBy`)

You can pass another `groupingBy` as the downstream collector to create nested maps (e.g., group by department, then by city):

```java
Map<String, Map<String, List<Employee>>> byDeptAndCity = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.groupingBy(Employee::city)
        ));
```

#### Example E: Finding Max/Min per Group (`maxBy` + `collectingAndThen`)

```java
Map<String, Employee> highestPaidByDept = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                Collectors.collectingAndThen(
                        Collectors.maxBy(Comparator.comparingDouble(Employee::salary)),
                        Optional::orElseThrow
                )
        ));
```

---

### Variation 3: Three Arguments (`classifier`, `mapFactory`, `downstream`)

```java
public static <T, K, D, A, M extends Map<K, D>> Collector<T, ?, M> groupingBy(
        Function<? super T, ? extends K> classifier,
        Supplier<M> mapFactory,
        Collector<? super T, A, D> downstream
)
```

* **What it does:** Same as Variation 2, but allows you to specify the exact `Map` implementation via `mapFactory` (e.g., `TreeMap` for sorted keys, or `LinkedHashMap` to preserve insertion order).

#### Example: Group by Department Sorted Alphabetically (`TreeMap`)

```java
TreeMap<String, List<String>> sortedNamesByDept = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::department,
                TreeMap::new, // Custom Map implementation
                Collectors.mapping(Employee::name, Collectors.toList())
        ));
// Keys are guaranteed to be sorted: Engineering, HR, Sales
```

---

## Nested `groupingBy` with Sorting

When working with multi-level grouping, you often need to sort the outer map keys, the inner map keys, and/or the lists of elements inside each group.

### Example 1: Sorting Both Outer and Inner Keys (`TreeMap`)

Use `TreeMap::new` as the `mapFactory` in both the outer and inner `groupingBy` calls to sort departments and cities alphabetically.

```java
Map<String, Map<String, List<Employee>>> sortedByDeptAndCity = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        TreeMap::new, // Sorts outer keys (Departments) alphabetically
        Collectors.groupingBy(
            Employee::city,
            TreeMap::new, // Sorts inner keys (Cities) alphabetically
            Collectors.toList()
        )
    ));
```

### Example 2: Sorting Outer Keys, Inner Keys (Reverse), and Grouped Lists

To sort the `List<Employee>` inside each nested group (e.g., by salary descending), you can either sort the stream *before* collecting or use `Collectors.collectingAndThen`.

#### Approach A: Pre-sorting the Stream (Cleanest)

Because `Collectors.toList()` preserves the encounter order of the stream, sorting the stream first ensures every inner list is already sorted.

```java
Map<String, Map<String, List<Employee>>> fullySorted = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::salary).reversed()) // Sorts inner lists by salary (High to Low)
    .collect(Collectors.groupingBy(
        Employee::department,
        TreeMap::new, // Outer keys: A -> Z
        Collectors.groupingBy(
            Employee::city,
            () -> new TreeMap<>(Comparator.reverseOrder()), // Inner keys: Z -> A
            Collectors.toList()
        )
    ));
```

#### Approach B: Sorting Inside the Collector (`collectingAndThen`)

If you prefer to keep all logic inside the `collect()` call:

```java
Map<String, Map<String, List<Employee>>> fullySortedInCollector = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::department,
        TreeMap::new,
        Collectors.groupingBy(
            Employee::city,
            TreeMap::new,
            Collectors.collectingAndThen(
                Collectors.toList(),
                list -> {
                    list.sort(Comparator.comparing(Employee::name)); // Sorts inner lists by name (A -> Z)
                    return list;
                }
            )
        )
    ));
```

**Output (Approach A):**

```text
Engineering:
  San Francisco: [Bob (110000.0)]
  New York:      [Frank (105000.0), Alice (95000.0)]
HR:
  New York:      [Charlie (65000.0)]
  Chicago:       [Diana (70000.0)]
Sales:
  San Francisco: [Eve (85000.0)]
```

---

## Bonus: Parallel Streams (`groupingByConcurrent`)

If you are working with **parallel streams** and don't care about the encounter order, use `Collectors.groupingByConcurrent`. It uses a `ConcurrentHashMap` internally and has the exact same three overloaded variations as `groupingBy`.

```java
ConcurrentMap<String, List<Employee>> concurrentByDept = employees.parallelStream()
    .collect(Collectors.groupingByConcurrent(Employee::department));
```

---

## Important Caveats

1. **No `null` Keys:** The `classifier` function must **not** return `null`. If it does, `Collectors.groupingBy` will throw a `NullPointerException` (even though `HashMap` normally allows one `null` key).
    * *Fix:* Filter out nulls beforehand or map `null` to a default string like `"Unknown"`.
2. **Custom Grouping Keys:** You aren't limited to simple getter methods. You can use lambda expressions to create custom buckets (e.g., grouping salaries into `"Low"`, `"Medium"`, and `"High"`).

```java
Map<String, List<Employee>> bySalaryTier = employees.stream()
        .collect(Collectors.groupingBy(emp -> {
            if (emp.salary() < 75000) return "Low";
            else if (emp.salary() <= 100000) return "Medium";
            else return "High";
        }));
```