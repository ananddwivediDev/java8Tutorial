package com.interview.java8;

import java.time.LocalDate;
import java.util.List;

/**
 * Shared sample data used by the stream / collector demos and the stream coding questions.
 */
public record Employee(int id, String name, int age, String gender, String department,
                       double salary, LocalDate joiningDate, List<String> skills) {

    public static List<Employee> sample() {
        return List.of(
                new Employee(1, "Asha", 32, "F", "Engineering", 120_000, LocalDate.of(2015, 3, 10), List.of("Java", "Spring", "AWS")),
                new Employee(2, "Ravi", 28, "M", "Engineering", 95_000, LocalDate.of(2019, 7, 1), List.of("Java", "Kafka")),
                new Employee(3, "Kiran", 45, "M", "Sales", 70_000, LocalDate.of(2010, 1, 15), List.of("Negotiation", "Excel")),
                new Employee(4, "Meera", 26, "F", "HR", 55_000, LocalDate.of(2021, 11, 20), List.of("Recruiting", "Excel")),
                new Employee(5, "Arjun", 38, "M", "Engineering", 150_000, LocalDate.of(2012, 5, 5), List.of("Java", "Go", "Kubernetes")),
                new Employee(6, "Priya", 30, "F", "Sales", 82_000, LocalDate.of(2018, 9, 9), List.of("CRM", "Excel")),
                new Employee(7, "Vikram", 50, "M", "Finance", 130_000, LocalDate.of(2008, 2, 28), List.of("SAP", "Excel")),
                new Employee(8, "Neha", 24, "F", "Engineering", 75_000, LocalDate.of(2023, 6, 12), List.of("Python", "Java")),
                new Employee(9, "Rahul", 35, "M", "Finance", 98_000, LocalDate.of(2016, 4, 18), List.of("Excel", "Tally")),
                new Employee(10, "Sneha", 29, "F", "HR", 60_000, LocalDate.of(2020, 8, 25), List.of("Payroll")));
    }

    @Override
    public String toString() {
        return name + "(" + department + ", " + (int) salary + ")";
    }
}
