package com.interview.java8;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.interview.util.Printer.*;

/**
 * The Java 8 Stream coding questions asked most often in interviews (40 problems),
 * on numbers, strings and the Employee dataset.
 */
public class StreamCodingQuestions {

    public static void main(String[] args) {
        title("Java 8 Stream Coding Questions");
        List<Integer> nums = List.of(10, 15, 8, 49, 25, 98, 32, 15, 8, 3);
        show("numbers", nums);

        section("Numbers");
        qa("Find even numbers.", nums.stream().filter(n -> n % 2 == 0).toList().toString());
        qa("Find numbers starting with 1.",
                nums.stream().map(String::valueOf).filter(s -> s.startsWith("1")).map(Integer::valueOf).toList().toString());
        qa("Find duplicate elements.", findDuplicates(nums).toString());
        qa("Remove duplicates keeping order.", nums.stream().distinct().toList().toString());
        qa("Find first element.", nums.stream().findFirst().map(String::valueOf).orElse("none"));
        qa("Count elements.", String.valueOf(nums.stream().count()));
        qa("Find max and min.", nums.stream().max(Integer::compare).get() + " / "
                + nums.stream().mapToInt(Integer::intValue).min().getAsInt());
        qa("Sort ascending and descending.", nums.stream().sorted().toList() + "\n"
                + nums.stream().sorted(Comparator.reverseOrder()).toList());
        qa("Find the second highest number.", nums.stream().distinct().sorted(Comparator.reverseOrder())
                .skip(1).findFirst().map(String::valueOf).orElse("none"));
        qa("Find the 3 smallest distinct numbers.", nums.stream().distinct().sorted().limit(3).toList().toString());
        qa("Sum and average.", nums.stream().mapToInt(Integer::intValue).sum() + " / "
                + nums.stream().mapToInt(Integer::intValue).average().orElse(0));
        qa("Square each number, keep those > 100, average them.", String.valueOf(
                nums.stream().map(n -> n * n).filter(n -> n > 100).mapToInt(Integer::intValue).average().orElse(0)));
        qa("Partition into even and odd.", nums.stream().collect(Collectors.partitioningBy(n -> n % 2 == 0)).toString());
        qa("Frequency of each number.", nums.stream()
                .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting())).toString());
        qa("Check if list contains any number > 90.", String.valueOf(nums.stream().anyMatch(n -> n > 90)));
        qa("Sum of digits of 98765.", String.valueOf(String.valueOf(98765).chars().map(c -> c - '0').sum()));
        qa("Generate first 10 Fibonacci numbers.", Stream.iterate(new long[]{0, 1}, f -> new long[]{f[1], f[0] + f[1]})
                .limit(10).map(f -> f[0]).toList().toString());
        qa("Prime numbers up to 50.", IntStream.rangeClosed(2, 50)
                .filter(n -> IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(d -> n % d == 0))
                .boxed().toList().toString());
        qa("Merge two arrays and sort.", Arrays.toString(IntStream.concat(
                Arrays.stream(new int[]{5, 1, 9}), Arrays.stream(new int[]{4, 2})).sorted().toArray()));
        qa("Reverse an int array with streams.", Arrays.toString(reverse(new int[]{1, 2, 3, 4, 5})));
        qa("Find common elements of two lists.", List.of(1, 2, 3, 4).stream().filter(List.of(3, 4, 5)::contains)
                .toList().toString());

        section("Strings");
        String text = "programming in java";
        show("text", text);
        qa("Count occurrences of each character.", text.chars().filter(c -> c != ' ').mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting())).toString());
        qa("Find the first non-repeated character.", firstNonRepeated(text).map(String::valueOf).orElse("none"));
        qa("Find the first repeated character.", firstRepeated(text).map(String::valueOf).orElse("none"));
        qa("Find duplicate characters.", text.chars().filter(c -> c != ' ').mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() > 1).map(Map.Entry::getKey).toList().toString());
        qa("Reverse a string.", Stream.of(text.split("")).reduce("", (acc, ch) -> ch + acc));
        qa("Reverse each word.", Arrays.stream(text.split(" "))
                .map(w -> new StringBuilder(w).reverse().toString()).collect(Collectors.joining(" ")));
        qa("Count vowels.", String.valueOf(text.chars().filter(c -> "aeiou".indexOf(c) >= 0).count()));
        qa("Is 'madam' a palindrome?", String.valueOf(IntStream.range(0, "madam".length() / 2)
                .allMatch(i -> "madam".charAt(i) == "madam".charAt("madam".length() - 1 - i))));
        qa("Are 'listen' and 'silent' anagrams?", String.valueOf(sortChars("listen").equals(sortChars("silent"))));
        List<String> words = List.of("apple", "banana", "kiwi", "cherry", "fig", "banana", "avocado");
        show("words", words);
        qa("Find the longest word.", words.stream().max(Comparator.comparingInt(String::length)).orElse(""));
        qa("Group words by length.", words.stream().distinct()
                .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.toList())).toString());
        qa("Join words starting with 'a' in uppercase, comma separated.", words.stream()
                .filter(w -> w.startsWith("a")).map(String::toUpperCase).collect(Collectors.joining(",")));
        qa("Sort strings by length then alphabetically.", words.stream().distinct()
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).toList().toString());
        qa("Capitalize first letter of each word.", Arrays.stream("hello stream world".split(" "))
                .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1)).collect(Collectors.joining(" ")));

        section("Employees");
        List<Employee> emps = Employee.sample();
        qa("Count employees by gender.", emps.stream()
                .collect(Collectors.groupingBy(Employee::gender, Collectors.counting())).toString());
        qa("Average salary by department.", new TreeMap<>(emps.stream().collect(Collectors.groupingBy(
                Employee::department, Collectors.averagingDouble(Employee::salary)))).toString());
        qa("Highest paid employee overall.", emps.stream().max(Comparator.comparingDouble(Employee::salary))
                .map(Employee::toString).orElse(""));
        qa("Highest paid employee in each department.", new TreeMap<>(emps.stream().collect(Collectors.toMap(
                Employee::department, Function.identity(),
                (a, b) -> a.salary() >= b.salary() ? a : b))).toString());
        qa("Second highest salary.", emps.stream().map(Employee::salary).distinct()
                .sorted(Comparator.reverseOrder()).skip(1).findFirst().map(String::valueOf).orElse("none"));
        qa("Nth (3rd) highest salary employee.", emps.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed()).skip(2).findFirst()
                .map(Employee::toString).orElse(""));
        qa("Top 3 earners.", emps.stream().sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .limit(3).map(Employee::name).toList().toString());
        qa("Youngest female employee.", emps.stream().filter(e -> e.gender().equals("F"))
                .min(Comparator.comparingInt(Employee::age)).map(Employee::name).orElse(""));
        qa("Most senior employee (earliest joining).", emps.stream()
                .min(Comparator.comparing(Employee::joiningDate)).map(Employee::name).orElse(""));
        qa("Employees who joined after 2018.", emps.stream().filter(e -> e.joiningDate().getYear() > 2018)
                .map(Employee::name).toList().toString());
        qa("Names of employees in each department.", new TreeMap<>(emps.stream().collect(Collectors.groupingBy(
                Employee::department, Collectors.mapping(Employee::name, Collectors.joining(","))))).toString());
        qa("Department with most employees.", emps.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(""));
        qa("Total salary expense per department, sorted by expense desc.", emps.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.summingDouble(Employee::salary)))
                .entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(e -> e.getKey() + "=" + e.getValue().intValue()).toList().toString());
        qa("All unique skills across employees (flatMap).", emps.stream().flatMap(e -> e.skills().stream())
                .collect(Collectors.toCollection(java.util.TreeSet::new)).toString());
        qa("Employees who know Java, sorted by name.", emps.stream().filter(e -> e.skills().contains("Java"))
                .map(Employee::name).sorted().toList().toString());
        qa("Give a 10% raise to Engineering and list new salaries.", emps.stream()
                .filter(e -> e.department().equals("Engineering"))
                .map(e -> e.name() + "=" + (int) (e.salary() * 1.1)).toList().toString());
        qa("Average age of male and female employees.", emps.stream().collect(Collectors.groupingBy(
                Employee::gender, Collectors.averagingInt(Employee::age))).toString());
        qa("Convert list to Map<id, name>.", emps.stream().limit(4)
                .collect(Collectors.toMap(Employee::id, Employee::name)).toString());
    }

    static Set<Integer> findDuplicates(List<Integer> list) {
        Set<Integer> seen = new java.util.HashSet<>();
        return list.stream().filter(n -> !seen.add(n)).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    static Optional<Character> firstNonRepeated(String s) {
        return s.chars().filter(c -> c != ' ').mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() == 1).map(Map.Entry::getKey).findFirst();
    }

    static Optional<Character> firstRepeated(String s) {
        Set<Character> seen = new java.util.HashSet<>();
        return s.chars().filter(c -> c != ' ').mapToObj(c -> (char) c).filter(c -> !seen.add(c)).findFirst();
    }

    static String sortChars(String s) {
        return s.chars().sorted().mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
    }

    static int[] reverse(int[] arr) {
        return IntStream.range(0, arr.length).map(i -> arr[arr.length - 1 - i]).toArray();
    }
}
