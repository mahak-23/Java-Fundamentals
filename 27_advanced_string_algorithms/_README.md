# Advanced String Algorithms

This module compares specialist pattern-matching techniques that reuse information instead of repeatedly restarting a search.

## Roadmap

| Topic | Key idea |
| --- | --- |
| Naive matching | Test every possible starting position. |
| KMP failure function | Store the longest prefix of the pattern that is also a suffix. |
| KMP search | Scan the text once and fall back through the failure table. |
| Rabin-Karp | Use rolling hashes to compare candidate windows. |
| Rolling-hash design | Update a window in O(1), but verify hash matches character by character. |
| Z-algorithm | Build an array describing the longest matching prefix beginning at every position. |
| Test yourself | Choose between O(n×m), O(n+m), and probabilistic hash-based matching. |
| Interview drills | Explain tradeoffs, duplicates, collisions, and edge cases. |

The runnable examples are in [AdvancedStringAlgorithms.java](AdvancedStringAlgorithms.java). The existing [KMP walkthrough](../10_strings/KMP.java) also demonstrates a detailed LPS implementation.

## Naive pattern matching

For every text position `i`, compare the pattern from left to right. This is easy to understand but repeated mismatches can restart the comparison many times.

- Time: O(n × m) in the worst case
- Space: O(1)
- Suitable for: short strings or a simple baseline

## KMP failure function

The KMP preprocessing table is called `lps` or `pi`. At pattern index `i`, it stores the longest proper prefix of `pattern[0..i]` that is also a suffix.

During a mismatch, the pattern pointer moves to `lps[j - 1]`. The text pointer never moves backward. Preprocessing takes O(m); searching takes O(n).

- Preprocessing time: O(m)
- Search time: O(n)
- Total: O(n + m)
- Space: O(m)

## Rabin-Karp and rolling hash

Rabin-Karp treats each string window as a polynomial hash:

`hash = (first char × base^(m-1) + ... + last char) mod modulus`

When the window moves right, remove the outgoing character and add the incoming character. The update avoids rehashing the whole window.

Hashes only form a candidate check. Equal hashes do not prove an exact match, so compare the candidate text and pattern character by character. The Java example uses a second modulus to reduce the chance of false positives, but its practical algorithmic complexity remains O(n + m) average time and O(n×m) worst-case time if many colliding candidate positions require verification.

- Average time: O(n + m)
- Worst-case hash verification: O(n × m)
- Space: O(1) for one result
- Best for: multiple patterns or a hash-based window problem

## Z-algorithm

Given the combined string `pattern + separator + text`, `z[i]` is the length of the longest substring starting at `i` that matches the beginning of the combined string.

A value `z[i] >= pattern.length()` means the pattern begins at text position `i - pattern.length() - 1`, assuming the separator cannot occur in either input.

- Preprocessing/search: O(n + m)
- Space: O(n + m)
- Helpful for: prefix reuse and multiple prefix-style problems

## Choosing the right tool

| Situation | Preferred approach |
| --- | --- |
| One pattern, guaranteed linear behavior | KMP |
| Many patterns | Hashing, suffix structures, or an appropriate trie/automaton |
| Sliding window over strings | Rolling hash or an application-specific linear scan |
| Prefix/suffix analysis | Z-algorithm or KMP failure function |
| Very small inputs | Naive matching is often simplest |

## Interview checklist

- Define `n` and `m` explicitly.
- Explain why KMP never needs to rescan text characters.
- Explain that Rabin-Karp hash equality is only a candidate check.
- Explain LPS versus Z-array: both use prefix reuse, but their stored value and construction differ.
- Choose an implementation for the constraints rather than defaulting to the most complex algorithm.

## Common interview drills

- Find the first pattern occurrence.
- Find all pattern occurrences.
- Repeated string or minimum periodic length.
- String matching on very large text streams.
- Compare naive, KMP, Rabin-Karp, and Z-algorithm tradeoffs.
