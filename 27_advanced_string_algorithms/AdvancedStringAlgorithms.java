package advanced_string_algorithms;

import java.util.ArrayList;
import java.util.List;

/*
 * Advanced string matching: naive search, KMP, Rabin-Karp, and Z-algorithm.
 */
public class AdvancedStringAlgorithms {

    public static List<Integer> naiveSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (pattern.isEmpty()) {
            for (int i = 0; i <= text.length(); i++) matches.add(i);
            return matches;
        }

        for (int i = 0; i <= text.length() - pattern.length(); i++) {
            int j = 0;
            while (j < pattern.length() && text.charAt(i + j) == pattern.charAt(j)) j++;
            if (j == pattern.length()) matches.add(i);
        }
        return matches;
    }

    public static int[] lpsArray(String pattern) {
        int[] lps = new int[pattern.length()];
        int length = 0;
        for (int i = 1; i < pattern.length(); ) {
            if (pattern.charAt(i) == pattern.charAt(length)) {
                lps[i++] = ++length;
            } else if (length > 0) {
                length = lps[length - 1];
            } else {
                lps[i++] = 0;
            }
        }
        return lps;
    }

    public static List<Integer> kmpSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (pattern.isEmpty()) {
            for (int i = 0; i <= text.length(); i++) matches.add(i);
            return matches;
        }

        int[] lps = lpsArray(pattern);
        int i = 0;
        int j = 0;
        while (i < text.length()) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++;
                j++;
                if (j == pattern.length()) {
                    matches.add(i - j);
                    j = lps[j - 1];
                }
            } else if (j > 0) {
                j = lps[j - 1];
            } else {
                i++;
            }
        }
        return matches;
    }

    public static List<Integer> rabinKarpSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (pattern.isEmpty()) {
            for (int i = 0; i <= text.length(); i++) matches.add(i);
            return matches;
        }
        if (pattern.length() > text.length()) return matches;

        final long BASE = 256;
        final long MOD1 = 1_000_000_007L;
        final long MOD2 = 1_000_000_009L;

        long patternHash1 = 0;
        long patternHash2 = 0;
        long windowHash1 = 0;
        long windowHash2 = 0;
        long highestPower1 = 1;
        long highestPower2 = 1;

        for (int i = 0; i < pattern.length() - 1; i++) {
            highestPower1 = (highestPower1 * BASE) % MOD1;
            highestPower2 = (highestPower2 * BASE) % MOD2;
        }

        for (int i = 0; i < pattern.length(); i++) {
            patternHash1 = (patternHash1 * BASE + pattern.charAt(i)) % MOD1;
            patternHash2 = (patternHash2 * BASE + pattern.charAt(i)) % MOD2;
            windowHash1 = (windowHash1 * BASE + text.charAt(i)) % MOD1;
            windowHash2 = (windowHash2 * BASE + text.charAt(i)) % MOD2;
        }

        for (int i = 0; i <= text.length() - pattern.length(); i++) {
            if (patternHash1 == windowHash1 && patternHash2 == windowHash2) {
                boolean exact = true;
                for (int j = 0; j < pattern.length(); j++) {
                    if (text.charAt(i + j) != pattern.charAt(j)) {
                        exact = false;
                        break;
                    }
                }
                if (exact) matches.add(i);
            }

            if (i < text.length() - pattern.length()) {
                windowHash1 = (BASE * (windowHash1 - text.charAt(i) * highestPower1) + text.charAt(i + pattern.length())) % MOD1;
                windowHash2 = (BASE * (windowHash2 - text.charAt(i) * highestPower2) + text.charAt(i + pattern.length())) % MOD2;
                if (windowHash1 < 0) windowHash1 += MOD1;
                if (windowHash2 < 0) windowHash2 += MOD2;
            }
        }
        return matches;
    }

    public static int[] zArray(String value) {
        int[] z = new int[value.length()];
        int left = 0;
        int right = 0;

        for (int i = 1; i < value.length(); i++) {
            if (i <= right) z[i] = Math.min(right - i + 1, z[i - left]);

            while (i + z[i] < value.length()
                    && value.charAt(z[i]) == value.charAt(i + z[i])) {
                z[i]++;
            }

            if (i + z[i] - 1 > right) {
                left = i;
                right = i + z[i] - 1;
            }
        }
        z[0] = value.length();
        return z;
    }

    public static List<Integer> zSearch(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (pattern.isEmpty()) {
            for (int i = 0; i <= text.length(); i++) matches.add(i);
            return matches;
        }

        String combined = pattern + '\u0000' + text;
        int[] z = zArray(combined);
        for (int i = pattern.length() + 1; i < combined.length(); i++) {
            if (z[i] >= pattern.length()) matches.add(i - pattern.length() - 1);
        }
        return matches;
    }

    public static void main(String[] args) {
        String text = "ababcababcabc";
        String pattern = "abc";

        System.out.println("Naive: " + naiveSearch(text, pattern));
        System.out.println("KMP: " + kmpSearch(text, pattern));
        System.out.println("Rabin-Karp: " + rabinKarpSearch(text, pattern));
        System.out.println("Z-algorithm: " + zSearch(text, pattern));

        System.out.println("Pattern with hash collision is verified exactly: "
                + rabinKarpSearch("aaa", "aa"));
    }
}
