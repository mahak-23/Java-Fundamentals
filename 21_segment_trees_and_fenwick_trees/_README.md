# Segment Trees and Fenwick Trees

This module teaches data structures for answering range queries when an array can change. It starts with prefix sums, then builds up to a Fenwick tree, a segment tree, and lazy propagation.

Runnable examples are in [RangeQueryStructures.java](RangeQueryStructures.java). Public range operations use **zero-based, inclusive** indexes: `[left, right]`.

## Lesson roadmap

| Time | Topic |
| --- | --- |
| 0:00 | Introduction and motivation |
| 0:37 | Why prefix sums fail when values change |
| 1:27 | Comparing data structures |
| 3:06 | Fenwick tree: structure and operations |
| 4:37 | Segment tree: build, query, update |
| 6:00 | Lazy propagation |

## 1. Prefix sums

A prefix-sum array stores the sum from the beginning through each position. To avoid special handling at index 0, the Java example stores an extra leading zero.

```text
values: [2, 1, 3, 4, 5]
prefix: [0, 2, 3, 6, 10, 15]
```

The sum from index `left` to `right`, inclusive, is:

```text
prefix[right + 1] - prefix[left]
```

For `[1, 3]`, the sum is `prefix[4] - prefix[1] = 10 - 2 = 8`.

- Build: $O(n)$ time and $O(n)$ space.
- Range sum: $O(1)$ time.

## 2. Why prefix sums fail with updates

Prefix sums are excellent for a static array. Suppose `values[2]` changes from `3` to `5`. Every prefix value at index 3 and beyond must also change. Updating one array element can therefore require $O(n)$ work.

If the array changes often, rebuilding or repairing the prefix array can cost more than the range queries save. Fenwick and segment trees keep partial sums so updates only touch a small number of stored nodes.

## 3. Comparing data structures

| Structure | Build | Range sum | Point update | Range add |
| --- | ---: | ---: | ---: | ---: |
| Prefix sums | $O(n)$ | $O(1)$ | $O(n)$ | $O(n)$ |
| Fenwick tree | $O(n\log n)$ in this teaching constructor | $O(\log n)$ | $O(\log n)$ | Not directly supported by this basic version |
| Segment tree | $O(n)$ | $O(\log n)$ | $O(\log n)$ | $O(\log n)$ with lazy propagation |
| Lazy segment tree | $O(n)$ | $O(\log n)$ | Not provided in this example | $O(\log n)$ |

Use prefix sums when the array is static. A Fenwick tree is compact and works well for point additions and prefix/range sums. Use a segment tree when you need more flexible queries or updates. Lazy propagation is useful when one update changes an entire interval.

## 4. Fenwick tree structure

A Fenwick tree, also called a Binary Indexed Tree (BIT), stores sums for carefully chosen index ranges. The public array indexes are zero-based, but the internal tree uses one-based indexes.

The size of the range stored at internal index `i` is its lowest set bit:

```text
lowbit(i) = i & -i
```

For the values `[2, 1, 3, 4, 5]`, the one-based Fenwick buckets are:

| Internal index | Covered values | Stored sum |
| ---: | --- | ---: |
| 1 | `[0, 0]` | 2 |
| 2 | `[0, 1]` | 3 |
| 3 | `[2, 2]` | 3 |
| 4 | `[0, 3]` | 10 |
| 5 | `[4, 4]` | 5 |

Each bucket is a partial sum, not a copy of the original array.

## 5. Fenwick tree operations

### Add a value at one index

To add `delta` at zero-based index `index`, start at internal index `index + 1`. Repeatedly move by the low bit:

```text
internalIndex += lowbit(internalIndex)
```

Example: add `2` at array index `2`. Start at internal index `3`; update buckets `3`, then `4`, then stop. Those are exactly the partial sums that include array index 2.

### Query a prefix sum

To find the sum from array index 0 through index `i`, start at internal index `i + 1` and move backward:

```text
internalIndex -= lowbit(internalIndex)
```

Add each visited bucket. A range sum is the difference of two prefixes:

```text
sum(left..right) = prefixSum(right) - prefixSum(left - 1)
```

The code treats `left == 0` as a special case, where the second prefix is zero.

- Add: $O(\log n)$.
- Prefix sum: $O(\log n)$.
- Range sum: $O(\log n)$.
- Space: $O(n)$.

**Important:** this BIT exposes `add(index, delta)`, which adds a difference. For assignment `values[index] = newValue`, first find the old value and add `newValue - oldValue`.

## 6. Segment tree: build, query, update

A segment tree stores information about intervals. The root represents the whole array; each node's children represent the left and right halves. Leaves represent individual values. This implementation stores sums, but the same shape can store minimums, maximums, or other mergeable summaries.

For `[2, 1, 3, 4, 5]`:

```text
                         [0..4] sum=15
                       /                 \
             [0..2] sum=6             [3..4] sum=9
              /       \                 /      \
       [0..1] sum=3  [2] sum=3      [3] sum=4  [4] sum=5
         /    \
    [0]=2    [1]=1
```

### Build

1. If an interval contains one index, store that array value at its leaf.
2. Otherwise, split it in half.
3. Build both child intervals.
4. Merge them; for sums, add the child sums.

Build takes $O(n)$ time and the example allocates up to `4*n` tree slots.

### Query

For a query interval, a node interval is either:

- Fully covered: use the node's stored answer immediately.
- Partly covered: query the child intervals that overlap the requested range.
- Not covered: skip it.

Dry run: query `[1, 3]` in `[2, 1, 3, 4, 5]`. The answer includes values `1 + 3 + 4 = 8`; the tree combines only the fully covered pieces.

### Point update

To set index `2` from `3` to `5`, follow the root-to-leaf path for index 2. Change that leaf, then recompute each ancestor as the sum of its children. The update touches only $O(\log n)$ nodes.

- Build: $O(n)$.
- Range sum: $O(\log n)$.
- Point assignment: $O(\log n)$.
- Space: $O(n)$.

## 7. Lazy propagation

A normal segment tree updates one point efficiently, but changing every value in a large range one by one could take $O(n)$. Lazy propagation delays work for child intervals.

When a node is fully covered by a range addition `delta`:

1. Increase its sum by `delta * intervalLength`.
2. Record `delta` in the node's lazy value.
3. Do not visit its children yet.
4. Before a later partial query or update enters its children, push the pending addition down.

Dry run: add `2` to `[1, 3]` in `[2, 1, 3, 4, 5]`. The values in the range become `[3, 5, 6]`; their sum changes from 8 to 14. A fully covered segment with 3 elements can update its stored sum immediately by `2 * 3 = 6`.

- Range addition: $O(\log n)$.
- Range sum: $O(\log n)$.
- Space: $O(n)$.

The Java demo includes range addition and sum queries. It keeps the same inclusive range convention as the basic segment tree.

## 8. Interview applications

- Range sum, minimum, or maximum with frequent point updates.
- Counting values in a prefix or interval.
- Frequency tables and order-statistic selection with a Fenwick tree.
- Interval additions and interval queries with a lazy segment tree.
- Inversion counting and offline query processing.
- Coordinate-compressed values when original keys are very large.

The query's operation matters: segment trees work when answers from adjacent intervals can be merged. For sums, merge means addition. For a more advanced operation, define and test the merge rule before coding the tree.

## 9. Common pitfalls

- Mixing zero-based public indexes with one-based Fenwick indexes.
- Confusing inclusive `[left, right]` ranges with half-open `[left, right)` ranges.
- Using `add(index, newValue)` when the Fenwick API expects a delta.
- Forgetting that a range addition changes a segment sum by `delta * length`.
- Forgetting to push a pending lazy value before descending into children.
- Recomputing a segment-tree parent incorrectly after an update.
- Using `int` sums when accumulated values can overflow; this example stores sums as `long`.
- Forgetting to handle empty arrays or invalid ranges; this example rejects invalid queries and updates.
- Using prefix sums for a workload with many updates without accounting for the $O(n)$ repair cost.

## Run the examples

From the repository root:

```powershell
javac -d . 21_segment_trees_and_fenwick_trees\RangeQueryStructures.java
java -cp . segment_trees_and_fenwick_trees.RangeQueryStructures
```

Expected key results:

```text
Prefix sum [1, 3]: 8
Fenwick sum [1, 3]: 8
After adding 2 at index 2, sum [1, 3]: 10
Segment-tree sum [1, 3]: 8
After setting index 2 to 5, sum [1, 3]: 10
After adding 2 to range [1, 3], sum [1, 3]: 14
```
