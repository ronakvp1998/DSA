All examples below use Java 8 syntax and this sample `Employee` class:

```java
class Employee {
    String name;
    String dept;
    double salary;
    // constructor, getters (getName, getDept, getSalary)
}
```

---

## 1. Sorting a `List`

Use `.sorted()` for natural order (elements must implement `Comparable`) or `.sorted(Comparator)` for custom ordering.

```java
// 1. Natural order (ascending)
List<String> asc = names.stream()
    .sorted()
    .collect(Collectors.toList());

// 2. Reverse order (descending)
List<String> desc = names.stream()
    .sorted(Comparator.reverseOrder())
    .collect(Collectors.toList());

// 3. Single field (ascending & descending)
List<Employee> bySalaryAsc = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::getSalary))
    .collect(Collectors.toList());

List<Employee> bySalaryDesc = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
    .collect(Collectors.toList());

// 4. Multi-field sorting (Department ASC, then Salary DESC, then Name ASC)
List<Employee> multiSort = employees.stream()
    .sorted(Comparator.comparing(Employee::getDept)
        .thenComparing(Comparator.comparingDouble(Employee::getSalary).reversed())
        .thenComparing(Employee::getName))
    .collect(Collectors.toList());

// 5. Case-insensitive sorting
List<String> caseInsensitive = names.stream()
    .sorted(String.CASE_INSENSITIVE_ORDER)
    .collect(Collectors.toList());

// 6. Null-safe sorting (handles null objects or null fields)
List<Employee> nullSafe = employees.stream()
    .sorted(Comparator.nullsLast(
        Comparator.comparing(Employee::getName, Comparator.nullsFirst(Comparator.naturalOrder()))
    ))
    .collect(Collectors.toList());
```

*Tip:* Prefer `comparingInt`, `comparingLong`, and `comparingDouble` over `comparing` for primitives to avoid autoboxing overhead.

---

## 2. Sorting an `Array`

### Object Arrays (`String[]`, `Employee[]`)
```java
String[] sortedNames = Arrays.stream(nameArray)
    .sorted(Comparator.reverseOrder())
    .toArray(String[]::new);
```

### Primitive Arrays (`int[]`, `double[]`, `long[]`)
`IntStream.sorted()` only supports natural ascending order. To sort in descending order or with a custom comparator, box the stream first:

```java
int[] nums = {5, 1, 9, 3};

// Ascending
int[] asc = Arrays.stream(nums)
    .sorted()
    .toArray();

// Descending (requires boxing)
int[] desc = Arrays.stream(nums)
    .boxed()
    .sorted(Comparator.reverseOrder())
    .mapToInt(Integer::intValue)
    .toArray();
```

---

## 3. Sorting a `Map`

A `HashMap` does not maintain order. To preserve the sorted order after streaming `map.entrySet()`, collect into a **`LinkedHashMap`**.

```java
Map<String, Integer> map = new HashMap<>(); // e.g., name -> score

// 1. Sort by Key (Ascending)
Map<String, Integer> byKeyAsc = map.entrySet().stream()
    .sorted(Map.Entry.comparingByKey())
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (oldVal, newVal) -> oldVal,
        LinkedHashMap::new
    ));

// 2. Sort by Key (Descending / Custom Comparator)
Map<String, Integer> byKeyDesc = map.entrySet().stream()
    .sorted(Map.Entry.comparingByKey(Comparator.reverseOrder()))
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (oldVal, newVal) -> oldVal,
        LinkedHashMap::new
    ));

// 3. Sort by Value (Descending), tie-break by Key (Ascending)
Map<String, Integer> byValueDesc = map.entrySet().stream()
    .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
        .thenComparing(Map.Entry.comparingByKey()))
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (oldVal, newVal) -> oldVal,
        LinkedHashMap::new
    ));
```

---

## 4. Sorting Inside `Collectors.toMap()`

When converting a `List` or `Stream` into a `Map`, there are two ways to sort the resulting map:

### A. Sort by Key Using `TreeMap` (Automatic Key Sorting)
Use the 4-argument `toMap(keyMapper, valueMapper, mergeFunction, mapSupplier)` with `TreeMap::new`:

```java
// Keys sorted alphabetically (ascending)
Map<String, Double> sortedByKey = employees.stream()
    .collect(Collectors.toMap(
        Employee::getName,
        Employee::getSalary,
        (existing, replacement) -> existing,
        TreeMap::new
    ));

// Keys sorted in reverse order
Map<String, Double> sortedByKeyDesc = employees.stream()
    .collect(Collectors.toMap(
        Employee::getName,
        Employee::getSalary,
        (existing, replacement) -> existing,
        () -> new TreeMap<>(Comparator.reverseOrder())
    ));
```

### B. Sort by Value (or Any Field) Before Collecting into `LinkedHashMap`
`TreeMap` can only sort by keys. To sort the map by **values**, sort the stream first and collect into a `LinkedHashMap`:

```java
Map<String, Double> sortedBySalaryDesc = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
    .collect(Collectors.toMap(
        Employee::getName,
        Employee::getSalary,
        (existing, replacement) -> existing,
        LinkedHashMap::new
    ));
```

---

## 5. Sorting Inside `Collectors.groupingBy()`

You can sort the **outer keys**, the **grouped values**, or **both** (including nested groups).

### A. Sort Outer Keys (using `TreeMap`)
```java
// Groups sorted by department name (descending)
Map<String, List<Employee>> sortedKeys = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::getDept,
        () -> new TreeMap<>(Comparator.reverseOrder()),
        Collectors.toList()
    ));
```

### B. Sort Grouped Lists (Inner Values)
**Approach 1: Pre-sort the stream (Cleanest)**
`groupingBy` preserves encounter order when collecting into a `List`:
```java
Map<String, List<Employee>> sortedValues = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
    .collect(Collectors.groupingBy(Employee::getDept));
```

**Approach 2: Post-sort inside downstream (`collectingAndThen`)**
Useful when you can't pre-sort or want sorting encapsulated inside the collector:
```java
Map<String, List<Employee>> sortedValues = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::getDept,
        Collectors.collectingAndThen(
            Collectors.toList(),
            list -> {
                list.sort(Comparator.comparingDouble(Employee::getSalary).reversed());
                return list;
            }
        )
    ));
```

**Approach 3: Collect into a `TreeSet` (Sorted + Deduplicated)**
```java
Map<String, Set<Employee>> sortedUnique = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::getDept,
        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(Employee::getName)))
    ));
```

### C. Sort Both Keys and Values (Including Nested `groupingBy`)
```java
// Outer key: Dept (ASC), Inner key: Salary tier (DESC), Inner list: Name (ASC)
Map<String, Map<String, List<Employee>>> nestedSorted = employees.stream()
    .sorted(Comparator.comparing(Employee::getName)) // sorts innermost lists
    .collect(Collectors.groupingBy(
        Employee::getDept,
        TreeMap::new, // sorts outer keys
        Collectors.groupingBy(
            e -> e.getSalary() > 100_000 ? "High" : "Standard",
            () -> new TreeMap<>(Comparator.reverseOrder()), // sorts inner keys
            Collectors.toList()
        )
    ));
```

### D. Sort Groups by an Aggregated Value (e.g., Count or Sum)
Because `groupingBy` produces a `HashMap`, stream its `entrySet()` afterward to sort by the aggregated result:

```java
// Departments sorted by headcount (descending)
Map<String, Long> deptByCountDesc = employees.stream()
    .collect(Collectors.groupingBy(Employee::getDept, Collectors.counting()))
    .entrySet().stream()
    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (a, b) -> a,
        LinkedHashMap::new
    ));
```

---

## 6. Sorting into a `Set`

`Collectors.toSet()` returns an unordered `HashSet` (discarding any `.sorted()` step). Use `Collectors.toCollection(...)` instead:

```java
// Preserves stream's sorted order (insertion order)
Set<Employee> linkedSet = employees.stream()
    .sorted(Comparator.comparingDouble(Employee::getSalary))
    .collect(Collectors.toCollection(LinkedHashSet::new));

// Sorted directly by TreeSet (deduplicates based on the Comparator!)
Set<Employee> treeSet = employees.stream()
    .collect(Collectors.toCollection(
        () -> new TreeSet<>(Comparator.comparing(Employee::getName))
    ));
```
*Watch out:* `TreeSet` treats two elements as duplicates if the comparator returns `0`. If two employees have the same salary and you use `Comparator.comparingDouble(Employee::getSalary)`, one will be dropped unless you add a tie-breaker like `.thenComparing(Employee::getName)`.

---

## Quick Reference

| Target | Best Approach | Preserves Order? |
| :--- | :--- | :--- |
| `List<T>` | `.sorted(comp).collect(Collectors.toList())` | Yes (`ArrayList`) |
| `T[]` | `.sorted(comp).toArray(T[]::new)` | Yes |
| `int[]` (desc) | `.boxed().sorted(reverseOrder()).mapToInt(Integer::intValue).toArray()` | Yes |
| `Map` by Key | `TreeMap::new` in `toMap` / `groupingBy`, or `entrySet().stream().sorted(comparingByKey())` + `LinkedHashMap` | Yes |
| `Map` by Value | `.sorted(...)` before `toMap(..., LinkedHashMap::new)` or `entrySet().stream().sorted(comparingByValue())` | Yes |
| `groupingBy` Lists | Pre-sort stream before `groupingBy`, or `collectingAndThen` | Yes |
| `Set<T>` | `.sorted().collect(Collectors.toCollection(LinkedHashSet::new))` or `TreeSet::new` | Yes |

Let me know if you'd like this exported as a `.md` file as well!