package segment_trees_and_fenwick_trees;

import java.util.Arrays;

/**
 * Beginner examples for prefix sums, Fenwick trees, segment trees, and lazy propagation.
 * All public range methods use inclusive indexes: [left, right].
 */
public class RangeQueryStructures {

    /**
     * Static prefix-sum helper. Build once, then answer sum queries in O(1).
     */
    public static class PrefixSums {
        private final long[] prefix;

        public PrefixSums(int[] values) {
            prefix = new long[values.length + 1];
            for (int i = 0; i < values.length; i++) {
                prefix[i + 1] = prefix[i] + values[i];
            }
        }

        public long rangeSum(int left, int right) {
            checkRange(left, right, prefix.length - 1);
            return prefix[right + 1] - prefix[left];
        }
    }

    /**
     * Fenwick tree (Binary Indexed Tree): point additions and prefix/range sums.
     * Indexes given to public methods are zero-based; internal storage is one-based.
     */
    public static class FenwickTree {
        private final long[] tree;

        public FenwickTree(int size) {
            if (size < 0) {
                throw new IllegalArgumentException("Size cannot be negative");
            }
            tree = new long[size + 1];
        }

        public FenwickTree(int[] values) {
            this(values.length);
            for (int i = 0; i < values.length; i++) {
                add(i, values[i]);
            }
        }

        /** Adds delta to one array position. */
        public void add(int index, long delta) {
            checkIndex(index, tree.length - 1);
            for (int i = index + 1; i < tree.length; i += i & -i) {
                tree[i] += delta;
            }
        }

        /** Returns the sum from index 0 through index, inclusive. */
        public long prefixSum(int index) {
            checkIndex(index, tree.length - 1);
            long sum = 0;
            for (int i = index + 1; i > 0; i -= i & -i) {
                sum += tree[i];
            }
            return sum;
        }

        /** Returns the sum from left through right, inclusive. */
        public long rangeSum(int left, int right) {
            checkRange(left, right, tree.length - 1);
            return prefixSum(right) - (left == 0 ? 0 : prefixSum(left - 1));
        }
    }

    /**
     * Segment tree for point assignment and inclusive range-sum queries.
     */
    public static class SegmentTree {
        private final int size;
        private final long[] tree;

        public SegmentTree(int[] values) {
            size = values.length;
            tree = new long[Math.max(1, size * 4)];
            if (size > 0) {
                build(1, 0, size - 1, values);
            }
        }

        private void build(int node, int left, int right, int[] values) {
            if (left == right) {
                tree[node] = values[left];
                return;
            }

            int middle = left + (right - left) / 2;
            build(node * 2, left, middle, values);
            build(node * 2 + 1, middle + 1, right, values);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        public long rangeSum(int queryLeft, int queryRight) {
            checkRange(queryLeft, queryRight, size);
            return rangeSum(1, 0, size - 1, queryLeft, queryRight);
        }

        private long rangeSum(int node, int left, int right, int queryLeft, int queryRight) {
            if (queryLeft <= left && right <= queryRight) {
                return tree[node];
            }

            int middle = left + (right - left) / 2;
            long sum = 0;
            if (queryLeft <= middle) {
                sum += rangeSum(node * 2, left, middle, queryLeft, queryRight);
            }
            if (queryRight > middle) {
                sum += rangeSum(node * 2 + 1, middle + 1, right, queryLeft, queryRight);
            }
            return sum;
        }

        /** Replaces the value at index with newValue. */
        public void update(int index, long newValue) {
            checkIndex(index, size);
            update(1, 0, size - 1, index, newValue);
        }

        private void update(int node, int left, int right, int index, long newValue) {
            if (left == right) {
                tree[node] = newValue;
                return;
            }

            int middle = left + (right - left) / 2;
            if (index <= middle) {
                update(node * 2, left, middle, index, newValue);
            } else {
                update(node * 2 + 1, middle + 1, right, index, newValue);
            }
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }
    }

    /**
     * Lazy segment tree supporting range addition and inclusive range-sum queries.
     * A pending addition is delayed on a node until a query/update needs its children.
     */
    public static class LazySegmentTree {
        private final int size;
        private final long[] tree;
        private final long[] lazy;

        public LazySegmentTree(int[] values) {
            size = values.length;
            tree = new long[Math.max(1, size * 4)];
            lazy = new long[Math.max(1, size * 4)];
            if (size > 0) {
                build(1, 0, size - 1, values);
            }
        }

        private void build(int node, int left, int right, int[] values) {
            if (left == right) {
                tree[node] = values[left];
                return;
            }
            int middle = left + (right - left) / 2;
            build(node * 2, left, middle, values);
            build(node * 2 + 1, middle + 1, right, values);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        public void addToRange(int queryLeft, int queryRight, long delta) {
            checkRange(queryLeft, queryRight, size);
            addToRange(1, 0, size - 1, queryLeft, queryRight, delta);
        }

        private void addToRange(int node, int left, int right,
                                int queryLeft, int queryRight, long delta) {
            if (queryLeft <= left && right <= queryRight) {
                apply(node, left, right, delta);
                return;
            }

            pushDown(node, left, right);
            int middle = left + (right - left) / 2;
            if (queryLeft <= middle) {
                addToRange(node * 2, left, middle, queryLeft, queryRight, delta);
            }
            if (queryRight > middle) {
                addToRange(node * 2 + 1, middle + 1, right, queryLeft, queryRight, delta);
            }
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        public long rangeSum(int queryLeft, int queryRight) {
            checkRange(queryLeft, queryRight, size);
            return rangeSum(1, 0, size - 1, queryLeft, queryRight);
        }

        private long rangeSum(int node, int left, int right, int queryLeft, int queryRight) {
            if (queryLeft <= left && right <= queryRight) {
                return tree[node];
            }

            pushDown(node, left, right);
            int middle = left + (right - left) / 2;
            long sum = 0;
            if (queryLeft <= middle) {
                sum += rangeSum(node * 2, left, middle, queryLeft, queryRight);
            }
            if (queryRight > middle) {
                sum += rangeSum(node * 2 + 1, middle + 1, right, queryLeft, queryRight);
            }
            return sum;
        }

        private void apply(int node, int left, int right, long delta) {
            tree[node] += (right - left + 1L) * delta;
            lazy[node] += delta;
        }

        private void pushDown(int node, int left, int right) {
            if (lazy[node] == 0 || left == right) {
                return;
            }

            int middle = left + (right - left) / 2;
            apply(node * 2, left, middle, lazy[node]);
            apply(node * 2 + 1, middle + 1, right, lazy[node]);
            lazy[node] = 0;
        }
    }

    private static void checkIndex(int index, int size) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " outside size " + size);
        }
    }

    private static void checkRange(int left, int right, int size) {
        if (left < 0 || right < left || right >= size) {
            throw new IndexOutOfBoundsException(
                    "Invalid inclusive range [" + left + ", " + right + "] for size " + size);
        }
    }

    public static void main(String[] args) {
        int[] values = {2, 1, 3, 4, 5};
        System.out.println("Array: " + Arrays.toString(values));

        PrefixSums prefixSums = new PrefixSums(values);
        System.out.println("Prefix sum [1, 3]: " + prefixSums.rangeSum(1, 3));

        FenwickTree fenwick = new FenwickTree(values);
        System.out.println("Fenwick sum [1, 3]: " + fenwick.rangeSum(1, 3));
        fenwick.add(2, 2);
        System.out.println("After adding 2 at index 2, sum [1, 3]: " + fenwick.rangeSum(1, 3));

        SegmentTree segment = new SegmentTree(values);
        System.out.println("Segment-tree sum [1, 3]: " + segment.rangeSum(1, 3));
        segment.update(2, 5);
        System.out.println("After setting index 2 to 5, sum [1, 3]: " + segment.rangeSum(1, 3));

        LazySegmentTree lazySegment = new LazySegmentTree(values);
        lazySegment.addToRange(1, 3, 2);
        System.out.println("After adding 2 to range [1, 3], sum [1, 3]: "
                + lazySegment.rangeSum(1, 3));
    }
}
