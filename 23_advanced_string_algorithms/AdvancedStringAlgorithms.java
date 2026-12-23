package advanced_string_algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Advanced pattern-matching examples.
 *
 * The sample methods find every occurrence and intentionally verify Rabin-Karp
 * candidates. The first list-style match is at index 0 for an empty pattern.
 */
public class AdvancedStringAlgorithms {

    private static final long BASE = 256;
    private static final long MOD1 = 1_000_000_007L;
    private static final long MOD2 = 1_000_000_009L;

    // 1. Naive Matching: try every possible starting position.
    public static List<Integer> naiveSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();

        if (pattern.isEmpty()) {
            addEmptyPatternMatches(matches, text.length());
            return matches;
        }

        for (int i = 0; i <= text.length() - pattern.length(); i++) {
            int j = 0;
            while (j < pattern.length()
                    && text.charAt(i + j) == pattern.charAt(j)) {
                j++;
            }
            if (j == pattern.length()) {
                matches.add(i);
            }
        }
        return matches;
    }

    // 2. Failure Function (LPS/pi): longest proper prefix matching a suffix.
    public static int[] failureFunction(String pattern) {
        int[] lps = new int[pattern.length()];
        int matched = 0;

        for (int i = 1; i < pattern.length(); ) {
            if (pattern.charAt(i) == pattern.charAt(matched)) {
                lps[i++] = ++matched;
            } else if (matched > 0) {
                matched = lps[matched - 1];
            } else {
                lps[i++] = 0;
            }
        }
        return lps;
    }

    // Retained descriptive alias for the same failure-function concept.
    public static int[] lpsArray(String pattern) {
        return failureFunction(pattern);
    }

    // 3. KMP Search: use the failure table to avoid rescanning text.
    public static List<Integer> kmpSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();

        if (pattern.isEmpty()) {
            addEmptyPatternMatches(matches, text.length());
            return matches;
        }

        int[] lps = failureFunction(pattern);
        int textIndex = 0;
        int patternIndex = 0;

        while (textIndex < text.length()) {
            if (text.charAt(textIndex) == pattern.charAt(patternIndex)) {
                textIndex++;
                patternIndex++;

                if (patternIndex == pattern.length()) {
                    matches.add(textIndex - patternIndex);
                    patternIndex = lps[patternIndex - 1];
                }
            } else if (patternIndex > 0) {
                patternIndex = lps[patternIndex - 1];
            } else {
                textIndex++;
            }
        }
        return matches;
    }

    // 4. Rolling Hash: remove the outgoing character and add the incoming one.
    // This method demonstrates the O(1) hash-window update after initial hashing.
    public static long rollHash(long oldHash, char outgoing, char incoming,
                                long highestPower, long modulus) {
        long result = BASE * (oldHash - outgoing * highestPower) + incoming;
        result %= modulus;
        return result < 0 ? result + modulus : result;
    }

    // 5. Rabin-Karp: double hashes reduce false positives; exact verification is required.
    public static List<Integer> rabinKarpSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();

        if (pattern.isEmpty()) {
            addEmptyPatternMatches(matches, text.length());
            return matches;
        }
        if (pattern.length() > text.length()) {
            return matches;
        }

        long patternHash1 = 0;
        long patternHash2 = 0;
        long windowHash1 = 0;
        long windowHash2 = 0;
        long highestPower1 = 1;
        long highestPower2 = 1;

        for (int i = 0; i < pattern.length() - 1; i++) {
            highestPower1 = highestPower1 * BASE % MOD1;
            highestPower2 = highestPower2 * BASE % MOD2;
        }

        for (int i = 0; i < pattern.length(); i++) {
            patternHash1 = (patternHash1 * BASE + (int) pattern.charAt(i)) % MOD1;
            patternHash2 = (patternHash2 * BASE + (int) pattern.charAt(i)) % MOD2;
            windowHash1 = (windowHash1 * BASE + (int) text.charAt(i)) % MOD1;
            windowHash2 = (windowHash2 * BASE + (int) text.charAt(i)) % MOD2;
        }

        for (int i = 0; i <= text.length() - pattern.length(); i++) {
            if (patternHash1 == windowHash1 && patternHash2 == windowHash2
                    && matchesExactly(text, i, pattern)) {
                matches.add(i);
            }

            if (i < text.length() - pattern.length()) {
                windowHash1 = rollHash(windowHash1, text.charAt(i),
                        text.charAt(i + pattern.length()), highestPower1, MOD1);
                windowHash2 = rollHash(windowHash2, text.charAt(i),
                        text.charAt(i + pattern.length()), highestPower2, MOD2);
            }
        }
        return matches;
    }

    private static boolean matchesExactly(String text, int start, String pattern) {
        for (int i = 0; i < pattern.length(); i++) {
            if (text.charAt(start + i) != pattern.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    // 6. Z Algorithm: combinedString = pattern + separator + text.
    public static int[] zArray(String value) {
        int[] z = new int[value.length()];
        if (value.isEmpty()) {
            return z;
        }

        z[0] = value.length();
        int left = 0;
        int right = 0;

        for (int i = 1; i < value.length(); i++) {
            if (i <= right) {
                z[i] = Math.min(right - i + 1, z[i - left]);
            }

            while (i + z[i] < value.length()
                    && value.charAt(z[i]) == value.charAt(i + z[i])) {
                z[i]++;
            }

            if (i + z[i] - 1 > right) {
                left = i;
                right = i + z[i] - 1;
            }
        }
        return z;
    }

    public static List<Integer> zSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();

        if (pattern.isEmpty()) {
            addEmptyPatternMatches(matches, text.length());
            return matches;
        }

        char separator = chooseSeparator(text, pattern);
        String combined = pattern + separator + text;
        int[] z = zArray(combined);

        for (int i = pattern.length() + 1; i < combined.length(); i++) {
            if (z[i] >= pattern.length()) {
                matches.add(i - pattern.length() - 1);
            }
        }
        return matches;
    }

    private static char chooseSeparator(String text, String pattern) {
        boolean[] used = new boolean[Character.MAX_VALUE + 1];
        for (int i = 0; i < text.length(); i++) used[text.charAt(i)] = true;
        for (int i = 0; i < pattern.length(); i++) used[pattern.charAt(i)] = true;

        for (int i = 0; i < used.length; i++) {
            if (!used[i]) return (char) i;
        }
        throw new IllegalArgumentException("No separator character is available");
    }

    private static void addEmptyPatternMatches(List<Integer> matches, int textLength) {
        for (int i = 0; i <= textLength; i++) matches.add(i);
    }

    // 7. Algorithm Comparison: observe the same result from several strategies.
    public static void compareAlgorithms(String text, String pattern) {
        List<Integer> naive = naiveSearch(text, pattern);
        List<Integer> kmp = kmpSearch(text, pattern);
        List<Integer> rabinKarp = rabinKarpSearch(text, pattern);
        List<Integer> z = zSearch(text, pattern);

        System.out.println("Text: " + text + ", Pattern: " + pattern);
        System.out.println("Naive:      " + naive);
        System.out.println("KMP:        " + kmp);
        System.out.println("Rabin-Karp: " + rabinKarp);
        System.out.println("Z-algorithm:" + z);
        System.out.println("All methods agree: "
                + (naive.equals(kmp) && kmp.equals(rabinKarp) && rabinKarp.equals(z)));
    }

    public static void main(String[] args) {
        String text = "ababcababcabc";
        String pattern = "abc";

        System.out.println("LPS for 'ababaca': "
                + Arrays.toString(failureFunction("ababaca")));
        compareAlgorithms(text, pattern);

        System.out.println("\nOverlapping match test:");
        compareAlgorithms("aaaaaa", "aaa");

        System.out.println("\nRabin-Karp exact verification test:");
        System.out.println(rabinKarpSearch("collision-check", "z"));

        System.out.println("\nZ-array for 'aabcaabxaaaz': "
                + Arrays.toString(zArray("aabcaabxaaaz")));
    }
}
