package com.interview.java8;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static com.interview.util.Printer.*;

/**
 * Topic: Collectors - toList/toSet/toMap, joining, groupingBy (+ downstream), partitioningBy,
 * counting, summing, averaging, summarizing, mapping, filtering, flatMapping, collectingAndThen, teeing.
 */
public class StreamCollectorsDemo {

    public static void main(String[] args) {
        title("Collectors");
        List<Employee> emps = Employee.sample();

        section("toList / toSet / toCollection / joining");
        show("names", emps.stream().map(Employee::name).collect(Collectors.toList()));
        show("departments (toSet)", emps.stream().map(Employee::department).collect(Collectors.toSet()));
        show("departments (TreeSet)", emps.stream().map(Employee::department)
                .collect(Collectors.toCollection(java.util.TreeSet::new)));
        show("joining", emps.stream().map(Employee::name).limit(4).collect(Collectors.joining(" | ")));

        section("toMap (with merge function and map supplier)");
        Map<Integer, String> idToName = emps.stream().limit(3)
                .collect(Collectors.toMap(Employee::id, Employee::name));
        show("id -> name", idToName);
        Map<String, Double> maxSalaryByDept = emps.stream()
                .collect(Collectors.toMap(Employee::department, Employee::salary, Math::max, TreeMap::new));
        show("dept -> max salary (merge = Math::max)", maxSalaryByDept);
        try {
            emps.stream().collect(Collectors.toMap(Employee::department, Employee::name));
        } catch (IllegalStateException e) {
            show("toMap duplicate keys without merge", "IllegalStateException: Duplicate key");
        }

        section("groupingBy");
        Map<String, List<Employee>> byDept = emps.stream().collect(Collectors.groupingBy(Employee::department));
        show("groupingBy(dept)", new TreeMap<>(byDept));
        show("groupingBy(dept, counting())", new TreeMap<>(emps.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.counting()))));
        show("groupingBy(dept, averagingDouble(salary))", new TreeMap<>(emps.stream()
                .collect(Collectors.groupingBy(Employee::department, Collectors.averagingDouble(Employee::salary)))));
        show("groupingBy(dept, TreeMap::new, mapping(name, toList()))", emps.stream()
                .collect(Collectors.groupingBy(Employee::department, TreeMap::new,
                        Collectors.mapping(Employee::name, Collectors.toList()))));
        Map<String, Optional<Employee>> topPaid = emps.stream()
                .collect(Collectors.groupingBy(Employee::department,
                        Collectors.maxBy(java.util.Comparator.comparingDouble(Employee::salary))));
        show("highest paid per dept (maxBy)", new TreeMap<>(topPaid));
        show("multi-level: dept -> gender -> count", emps.stream()
                .collect(Collectors.groupingBy(Employee::department, TreeMap::new,
                        Collectors.groupingBy(Employee::gender, Collectors.counting()))));

        section("partitioningBy (always 2 keys: true/false)");
        Map<Boolean, List<String>> highEarners = emps.stream().collect(Collectors.partitioningBy(
                e -> e.salary() > 90_000, Collectors.mapping(Employee::name, Collectors.toList())));
        show("salary > 90k", highEarners);

        section("Statistics");
        DoubleSummaryStatistics stats = emps.stream().collect(Collectors.summarizingDouble(Employee::salary));
        show("summarizingDouble", String.format("count=%d min=%.0f max=%.0f avg=%.1f sum=%.0f",
                stats.getCount(), stats.getMin(), stats.getMax(), stats.getAverage(), stats.getSum()));
        show("summingDouble", emps.stream().collect(Collectors.summingDouble(Employee::salary)));
        show("averagingInt(age)", emps.stream().collect(Collectors.averagingInt(Employee::age)));

        section("Java 9 filtering / flatMapping");
        show("filtering: engineers > 100k per dept", new TreeMap<>(emps.stream().collect(Collectors.groupingBy(
                Employee::department, Collectors.filtering(e -> e.salary() > 100_000,
                        Collectors.mapping(Employee::name, Collectors.toList()))))));
        show("flatMapping: skills per dept", new TreeMap<>(emps.stream().collect(Collectors.groupingBy(
                Employee::department, Collectors.flatMapping(e -> e.skills().stream(), Collectors.toSet())))));

        section("collectingAndThen and teeing (Java 12)");
        List<String> unmodifiable = emps.stream().map(Employee::name)
                .collect(Collectors.collectingAndThen(Collectors.toList(), java.util.Collections::unmodifiableList));
        show("collectingAndThen -> unmodifiable", unmodifiable.getClass().getSimpleName());
        String range = emps.stream().collect(Collectors.teeing(
                Collectors.minBy(java.util.Comparator.comparingDouble(Employee::salary)),
                Collectors.maxBy(java.util.Comparator.comparingDouble(Employee::salary)),
                (min, max) -> min.get().name() + " .. " + max.get().name()));
        show("teeing(min, max)", range);

        section("Interview questions");
        qa("groupingBy vs partitioningBy?",
                "groupingBy: any number of groups keyed by a classifier function.\n"
                        + "partitioningBy: exactly two groups keyed by true/false from a Predicate (both keys always present).");
        qa("What happens with duplicate keys in Collectors.toMap?",
                "IllegalStateException. Pass a merge function: toMap(k, v, (a, b) -> a).");
        qa("How do you get a sorted map from groupingBy?", "Pass a map factory: groupingBy(fn, TreeMap::new, downstream).");
        qa("What is a downstream collector?",
                "A collector applied to each group: counting(), mapping(), summingInt(), maxBy(), toSet()...");
        qa("How to count occurrences of each element?",
                "stream.collect(groupingBy(Function.identity(), counting())).");
    }
}
