# Advanced String Algorithms

This module explains and demonstrates specialist techniques for finding patterns in text. It complements the basic [string examples](../10_strings/) and the focused [KMP walkthrough](../10_strings/KMP.java).

## Learning roadmap

| Topic | Key idea |
| --- | --- |
| Naive Matching | Try every possible starting position. |
| KMP | Preprocess the pattern with a failure function and never rescan text characters. |
| Failure Function | Store the longest proper prefix that is also a suffix. |
| Rabin-Karp | Use a rolling hash to select candidate windows. |
| Rolling Hash | Remove the outgoing character and add the incoming character. |
| Hash Design | Use a suitable base/modulus and always verify candidate matches exactly. |
| Z Algorithm | Preprocess `pattern + separator + text` to reuse prefix matches. |
| Algorithm Comparison | Compare behavior, guarantees, preprocessing, and memory. |

## 1. Naive matching

For each possible text index `i`, compare it with the pattern from left to right.

```text
text:    a b a b c
pattern:     a b c
             i = 2
```

- Finds overlapping matches if it continues across every possible start index.
- Simple and useful for small inputs or as a correctness reference.
- Time: $O(n \times m)$ in the worst case.
- Space: $O(k)$ for the returned match list, or $O(1)$ additional space.

## 2. Failure function

The failure function (also called LPS or the prefix function) is an array `lps` for the pattern. At index `i`, `lps[i]` is the length of the longest proper prefix of `pattern[0..i]` that is also a suffix.

Example:

```text
pattern: a b a b a c
lps:     0 0 1 2 3 0
```

When a mismatch occurs after `j` characters have matched, KMP uses `j = lps[j - 1]` rather than restarting from zero.

- Building the failure function takes $O(m)$ time.
- It uses $O(m)$ space.
- It is useful for KMP, repeated-string problems, minimum periodic length, and prefix/suffix analysis.

## 3. KMP search

KMP uses the failure table to scan the text with one forward-moving text pointer and one pattern pointer.

```text
Preprocess pattern -> failure table
Scan text once       -> compare and reuse matched prefixes
On full match        -> record index and fall back by lps[j - 1]
```

- Time: $O(n + m)$.
- Space: $O(m)$.
- Guarantee: linear time in the worst case.
- It handles overlapping matches correctly because the pattern pointer falls back instead of restarting.

## 4. Rabin-Karp and rolling hash

Rabin-Karp converts a pattern and each text window into polynomial hashes:

$$H = (c_1 \times b^{m-1} + c_2 \times b^{m-2} + \dots + c_m) \bmod q$$

A rolling hash updates a matching-length window in $O(1)$ time:

$$H_{new} = (b \times (H_{old} - c_{out} \times b^{m-1}) + c_{in}) \bmod q$$

The Java example calculates a high power once, subtracts the outgoing character, adds the incoming character, and normalizes negative modulo results.

### Hash verification

Hash equality is only a candidate check. Two different strings can have the same hash. Therefore, every candidate must be compared character by character.

- Average time: $O(n + m)$.
- Worst-case verification: $O(n \times m)$ when many collisions occur.
- Space: $O(1)$ for one pattern and $O(k)$ for returned matches.
- Useful for multiple-pattern/multi-window designs and when hashing is a natural part of the problem.

## 5. Rolling-hash design choices

> A good rolling hash makes collisions rare and arithmetic overflow-safe. Three choices determine whether it works well.

<table>
<tr>
<th width="33%">Base <code>B</code></th>
<th width="33%">Modulus <code>M</code></th>
<th width="34%">Collisions</th>
</tr>
<tr>
<td valign="top">

- Treat the string as a base-<code>B</code> number.
- Pick <code>B</code> larger than the alphabet; for example, <code>B = 256</code>.
- Use polynomial order:
  <code>(c₁×Bⁿ⁻¹ + c₂×Bⁿ⁻² + … + cₙ) mod M</code>

</td>
<td valign="top">

- Prefer a large prime modulus.
- Values near <code>10⁹</code> fit safely in a 64-bit calculation.
- A larger modulus alone does not eliminate collisions.

</td>
<td valign="top">

- Equal hash values do not prove equal strings.
- Double hashing can reduce accidental collisions.
- An adversary can deliberately create collisions.
- Always verify matching characters exactly.

</td>
</tr>
</table>

**Remember:** a hash identifies candidates. Character-by-character verification makes the result correct.

## 6. Z algorithm

Given `combined = pattern + separator + text`, `Z[i]` is the longest substring beginning at `i` that matches the prefix beginning at index 0.

```text
combined: a b c $ a b a b c
Z:        4 0 0 0 3 0 0 2 ...
```

For this module, `Z[i] >= pattern.length()` means the pattern occurs at:

```text
i - pattern.length() - 1
```

The implementation chooses a separator character that does not occur in either input. The Z-array uses previous matches inside the Z-box to avoid repeated character comparisons.

- Time: $O(n + m)$.
- Space: $O(n + m)$ for the combined string and Z-array.
- Helpful for prefix reuse and pattern matching problems that already need Z-values.

## 7. Compare naive, KMP, Rabin-Karp, and Z-algorithm

> Same goal, different trade-offs. Match the algorithm to the constraints.

| Algorithm | Time | Core idea | Best when |
| --- | ---: | --- | --- |
| Naive | $O(n \times m)$ | Shift by 1, then recompute | Tiny inputs or one-off use |
| KMP | $O(n + m)$ | Store pattern prefixes; never backtrack text | A single pattern needs guaranteed linear time |
| Rabin-Karp | $O(n + m)$ average; $O(n \times m)$ collision-heavy | Roll a hash, then verify candidates exactly | Many patterns or window-based matching |
| Z-algorithm | $O(n + m)$ | Build the Z-array and reuse prefix matches | One pattern plus prefix-style analysis |

**Note:** Rabin-Karp's worst case is $O(n \times m)$ under repeated hash collisions. KMP and Z-algorithm retain $O(n + m)$ worst-case guarantees.

### Which one should you choose?

- Choose **naive matching** for short text, short patterns, or a correctness baseline.
- Choose **KMP** when worst-case linear behavior matters.
- Choose **Rabin-Karp** when a rolling-hash window is already useful or when checking several patterns through hashes.
- Choose **Z-algorithm** for linear prefix reuse or when Z-values are needed beyond matching.


## Interview checklist

- Define `n` as text length and `m` as pattern length.
- Explain how KMP's failure table represents reusable prefix/suffix matches.
- Explain why KMP's text pointer never goes backward.
- Explain that Rabin-Karp hashes identify candidates, not final matches.
- Explain how the outgoing, incoming, and highest-power values update a rolling hash.
- Explain the Z-box reuse and the combined-string separator.
- Distinguish average Rabin-Karp behavior from worst-case verification behavior.
- Test empty patterns, overlapping matches, complete matches, and no matches.
