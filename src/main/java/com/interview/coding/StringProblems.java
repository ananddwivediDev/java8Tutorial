package com.interview.coding;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.interview.util.Printer.*;

/**
 * Classic String coding questions solved WITHOUT streams (the way many interviewers want it).
 * For stream-based versions see java8/StreamCodingQuestions.
 */
public class StringProblems {

    static String reverse(String s) {
        char[] c = s.toCharArray();
        for (int i = 0, j = c.length - 1; i < j; i++, j--) {
            char t = c[i]; c[i] = c[j]; c[j] = t;
        }
        return new String(c);
    }

    static String reverseRecursive(String s) {
        return s.isEmpty() ? s : reverseRecursive(s.substring(1)) + s.charAt(0);
    }

    static String reverseWords(String s) {
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = words.length - 1; i >= 0; i--) sb.append(words[i]).append(i > 0 ? " " : "");
        return sb.toString();
    }

    static boolean isPalindrome(String s) {
        String clean = s.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
        for (int i = 0, j = clean.length() - 1; i < j; i++, j--) if (clean.charAt(i) != clean.charAt(j)) return false;
        return true;
    }

    static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] counts = new int[26];
        for (int i = 0; i < a.length(); i++) {
            counts[Character.toLowerCase(a.charAt(i)) - 'a']++;
            counts[Character.toLowerCase(b.charAt(i)) - 'a']--;
        }
        for (int c : counts) if (c != 0) return false;
        return true;
    }

    static char firstNonRepeating(String s) {
        int[] freq = new int[256];
        for (char c : s.toCharArray()) freq[c]++;
        for (char c : s.toCharArray()) if (freq[c] == 1) return c;
        return '-';
    }

    static Map<Character, Integer> charFrequency(String s) {
        Map<Character, Integer> map = new java.util.TreeMap<>();
        for (char c : s.toCharArray()) if (c != ' ') map.put(c, map.getOrDefault(c, 0) + 1);
        return map;
    }

    static String removeDuplicates(String s) {
        StringBuilder sb = new StringBuilder();
        Set<Character> seen = new HashSet<>();
        for (char c : s.toCharArray()) if (seen.add(c)) sb.append(c);
        return sb.toString();
    }

    static int[] countVowelsConsonants(String s) {
        int v = 0, c = 0;
        for (char ch : s.toLowerCase().toCharArray()) {
            if (!Character.isLetter(ch)) continue;
            if ("aeiou".indexOf(ch) >= 0) v++;
            else c++;
        }
        return new int[]{v, c};
    }

    /** Longest substring without repeating characters - sliding window O(n). */
    static String longestUniqueSubstring(String s) {
        Map<Character, Integer> lastSeen = new HashMap<>();
        int start = 0, bestStart = 0, bestLen = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (lastSeen.containsKey(c) && lastSeen.get(c) >= start) start = lastSeen.get(c) + 1;
            lastSeen.put(c, i);
            if (i - start + 1 > bestLen) { bestLen = i - start + 1; bestStart = start; }
        }
        return s.substring(bestStart, bestStart + bestLen);
    }

    /** Longest palindromic substring - expand around centre O(n^2). */
    static String longestPalindrome(String s) {
        int bestL = 0, bestR = 0;
        for (int centre = 0; centre < s.length(); centre++) {
            for (int odd = 0; odd <= 1; odd++) {
                int l = centre, r = centre + odd;
                while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
                if (r - l - 1 > bestR - bestL) { bestL = l + 1; bestR = r; }
            }
        }
        return s.substring(bestL, bestR);
    }

    static boolean isRotation(String a, String b) {
        return a.length() == b.length() && (a + a).contains(b);
    }

    /** Run-length compression: aaabbc -> a3b2c1 */
    static String compress(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int j = i;
            while (j < s.length() && s.charAt(j) == s.charAt(i)) j++;
            sb.append(s.charAt(i)).append(j - i);
            i = j;
        }
        return sb.toString();
    }

    static void permutations(String prefix, String rest, java.util.List<String> out) {
        if (rest.isEmpty()) { out.add(prefix); return; }
        for (int i = 0; i < rest.length(); i++)
            permutations(prefix + rest.charAt(i), rest.substring(0, i) + rest.substring(i + 1), out);
    }

    static int stringToInt(String s) {                 // implement Integer.parseInt (atoi)
        s = s.trim();
        int i = 0, sign = 1;
        long result = 0;
        if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) sign = s.charAt(i++) == '-' ? -1 : 1;
        while (i < s.length() && Character.isDigit(s.charAt(i))) {
            result = result * 10 + (s.charAt(i++) - '0');
            if (result * sign > Integer.MAX_VALUE) return Integer.MAX_VALUE;
            if (result * sign < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        }
        return (int) (result * sign);
    }

    public static void main(String[] args) {
        title("String Coding Problems");
        qa("Reverse a string (two pointers / recursion / StringBuilder).",
                reverse("interview") + " | " + reverseRecursive("java") + " | " + new StringBuilder("abc").reverse());
        qa("Reverse the words in a sentence.", reverseWords("  Java is   awesome "));
        qa("Check palindrome (ignore case and punctuation).",
                "'A man, a plan, a canal: Panama' -> " + isPalindrome("A man, a plan, a canal: Panama"));
        qa("Check anagram (counting array O(n)).", "listen/silent -> " + isAnagram("listen", "silent")
                + ", rat/car -> " + isAnagram("rat", "car"));
        qa("First non-repeating character.", "'aabbcdd' -> " + firstNonRepeating("aabbcdd"));
        qa("Character frequency.", charFrequency("hello world").toString());
        qa("Remove duplicate characters.", "'programming' -> " + removeDuplicates("programming"));
        int[] vc = countVowelsConsonants("Hello World");
        qa("Count vowels and consonants.", "'Hello World' -> vowels=" + vc[0] + " consonants=" + vc[1]);
        qa("Longest substring without repeating characters.", "'abcabcbb' -> " + longestUniqueSubstring("abcabcbb")
                + ", 'pwwkew' -> " + longestUniqueSubstring("pwwkew"));
        qa("Longest palindromic substring.", "'babad' -> " + longestPalindrome("babad")
                + ", 'forgeeksskeegfor' -> " + longestPalindrome("forgeeksskeegfor"));
        qa("Is one string a rotation of another?", "waterbottle/erbottlewat -> " + isRotation("waterbottle", "erbottlewat"));
        qa("String compression.", "'aaabbcdddd' -> " + compress("aaabbcdddd"));
        java.util.List<String> perms = new java.util.ArrayList<>();
        permutations("", "abc", perms);
        qa("All permutations of a string.", "abc -> " + perms);
        qa("Implement atoi / parseInt.", "' -42abc' -> " + stringToInt(" -42abc") + ", '99999999999' -> " + stringToInt("99999999999"));
        qa("Sort characters of a string.", "'banana' -> " + sortChars("banana"));
        qa("Count words in a sentence.", "'the quick  brown fox' -> " + "the quick  brown fox".trim().split("\\s+").length);
        qa("Check if string contains only digits.", "'12345' -> " + "12345".matches("\\d+") + ", '12a' -> " + "12a".matches("\\d+"));
    }

    static String sortChars(String s) {
        char[] c = s.toCharArray();
        Arrays.sort(c);
        return new String(c);
    }
}
