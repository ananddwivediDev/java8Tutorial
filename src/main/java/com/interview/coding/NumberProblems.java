package com.interview.coding;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Classic number / math programs asked in fresher and experienced interviews.
 */
public class NumberProblems {

    static long fibonacciIterative(int n) {
        long a = 0, b = 1;
        for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
        return a;
    }

    static long[] memo = new long[100];

    static long fibonacciMemo(int n) {               // recursion + memoisation (DP)
        if (n < 2) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibonacciMemo(n - 1) + fibonacciMemo(n - 2);
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n % 2 == 0) return n == 2;
        for (int i = 3; (long) i * i <= n; i += 2) if (n % i == 0) return false;
        return true;
    }

    static List<Integer> sieve(int n) {               // Sieve of Eratosthenes O(n log log n)
        boolean[] composite = new boolean[n + 1];
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i <= n; i++) {
            if (composite[i]) continue;
            primes.add(i);
            for (long j = (long) i * i; j <= n; j += i) composite[(int) j] = true;
        }
        return primes;
    }

    static BigInteger factorial(int n) {
        BigInteger r = BigInteger.ONE;
        for (int i = 2; i <= n; i++) r = r.multiply(BigInteger.valueOf(i));
        return r;
    }

    static long factorialRecursive(int n) { return n <= 1 ? 1 : n * factorialRecursive(n - 1); }

    static boolean isArmstrong(int n) {
        int digits = String.valueOf(n).length(), sum = 0, t = n;
        while (t > 0) { sum += (int) Math.pow(t % 10, digits); t /= 10; }
        return sum == n;
    }

    static int reverseNumber(int n) {
        int rev = 0;
        while (n != 0) { rev = rev * 10 + n % 10; n /= 10; }
        return rev;
    }

    static boolean isPalindromeNumber(int n) { return n >= 0 && n == reverseNumber(n); }

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }   // Euclid

    static int lcm(int a, int b) { return a / gcd(a, b) * b; }

    static boolean isPerfect(int n) {
        int sum = 1;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) sum += i + (i != n / i ? n / i : 0);
        return n > 1 && sum == n;
    }

    static String toBinary(int n) {
        if (n == 0) return "0";
        StringBuilder sb = new StringBuilder();
        while (n > 0) { sb.append(n % 2); n /= 2; }
        return sb.reverse().toString();
    }

    static long power(long base, int exp) {            // fast exponentiation O(log n)
        long result = 1;
        while (exp > 0) {
            if ((exp & 1) == 1) result *= base;
            base *= base;
            exp >>= 1;
        }
        return result;
    }

    static String fizzBuzz(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= n; i++)
            sb.append(i % 15 == 0 ? "FizzBuzz" : i % 3 == 0 ? "Fizz" : i % 5 == 0 ? "Buzz" : String.valueOf(i)).append(' ');
        return sb.toString().trim();
    }

    static String pyramid(int rows) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= rows; i++) sb.append(" ".repeat(rows - i)).append("* ".repeat(i)).append('\n');
        return sb.toString();
    }

    public static void main(String[] args) {
        title("Number & Math Problems");
        qa("Fibonacci series (iterative and memoised recursion).", "first 10: " + Arrays.toString(
                java.util.stream.IntStream.range(0, 10).mapToLong(NumberProblems::fibonacciIterative).toArray())
                + "\nfib(50) memo = " + fibonacciMemo(50));
        qa("Check prime.", "29 -> " + isPrime(29) + ", 91 -> " + isPrime(91));
        qa("Primes up to 50 (Sieve of Eratosthenes).", sieve(50).toString());
        qa("Factorial (recursive and BigInteger for large n).", "10! = " + factorialRecursive(10) + "\n30! = " + factorial(30));
        qa("Armstrong number.", "153 -> " + isArmstrong(153) + ", 9474 -> " + isArmstrong(9474) + ", 123 -> " + isArmstrong(123));
        qa("Reverse a number / palindrome number.", "12345 -> " + reverseNumber(12345) + ", 121 palindrome -> " + isPalindromeNumber(121));
        qa("GCD and LCM.", "gcd(48,18)=" + gcd(48, 18) + ", lcm(4,6)=" + lcm(4, 6));
        qa("Perfect number.", "28 -> " + isPerfect(28) + ", 12 -> " + isPerfect(12));
        qa("Decimal to binary without library.", "10 -> " + toBinary(10) + ", 255 -> " + toBinary(255));
        qa("Swap two numbers without a temp variable.", swapDemo());
        qa("Power using fast exponentiation.", "2^30 = " + power(2, 30) + ", 3^13 = " + power(3, 13));
        qa("Count digits / sum of digits.", "98765 -> digits=" + String.valueOf(98765).length() + " sum=" + digitSum(98765));
        qa("FizzBuzz 1..15.", fizzBuzz(15));
        qa("Print a star pyramid.", pyramid(4));
        qa("Check even/odd without % operator.", "7 -> " + ((7 & 1) == 0 ? "even" : "odd"));
        qa("Is a number a power of two?", "64 -> " + ((64 & 63) == 0) + ", 48 -> " + ((48 & 47) == 0));
    }

    static String swapDemo() {
        int a = 5, b = 9;
        a = a + b; b = a - b; a = a - b;           // arithmetic
        int x = 3, y = 7;
        x ^= y; y ^= x; x ^= y;                    // XOR
        return "arithmetic: a=" + a + " b=" + b + " | XOR: x=" + x + " y=" + y;
    }

    static int digitSum(int n) {
        int s = 0;
        while (n > 0) { s += n % 10; n /= 10; }
        return s;
    }
}
