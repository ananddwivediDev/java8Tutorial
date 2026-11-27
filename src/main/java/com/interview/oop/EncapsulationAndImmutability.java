package com.interview.oop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: encapsulation (private state + validated access) and writing a truly immutable class.
 * "How do you create an immutable class?" is one of the most asked Java interview questions.
 */
public class EncapsulationAndImmutability {

    // ---------- Encapsulation ----------
    static class BankAccount {
        private double balance;                     // hidden state

        public double getBalance() { return balance; }

        public void deposit(double amount) {        // controlled mutation with validation
            if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
            balance += amount;
        }

        public void withdraw(double amount) {
            if (amount > balance) throw new IllegalStateException("Insufficient funds");
            balance -= amount;
        }
    }

    // ---------- Immutable class: the 5 rules ----------
    // 1. class is final (no subclass can add mutable state / override)
    public static final class ImmutablePerson {
        // 2. all fields private final
        private final String name;
        private final Date birthDate;           // mutable type!
        private final List<String> skills;      // mutable type!

        // 3. initialise everything in constructor, DEFENSIVE COPY of mutable inputs
        public ImmutablePerson(String name, Date birthDate, List<String> skills) {
            this.name = name;
            this.birthDate = new Date(birthDate.getTime());
            this.skills = new ArrayList<>(skills);
        }

        // 4. no setters
        public String getName() { return name; }

        // 5. getters return copies / unmodifiable views of mutable fields
        public Date getBirthDate() { return new Date(birthDate.getTime()); }

        public List<String> getSkills() { return Collections.unmodifiableList(skills); }

        // "modification" returns a NEW object (like String, BigDecimal, LocalDate)
        public ImmutablePerson withSkill(String skill) {
            List<String> copy = new ArrayList<>(skills);
            copy.add(skill);
            return new ImmutablePerson(name, birthDate, copy);
        }

        @Override
        public String toString() { return name + " " + skills; }
    }

    // Java 16+: records are a concise way to declare (shallowly) immutable data carriers
    record Point(int x, int y) { }

    public static void main(String[] args) {
        title("Encapsulation & Immutable Class");

        section("Encapsulation");
        BankAccount acc = new BankAccount();
        acc.deposit(500);
        acc.withdraw(200);
        show("balance", acc.getBalance());
        try {
            acc.withdraw(1000);
        } catch (IllegalStateException e) {
            show("withdraw(1000)", e.getMessage());
        }

        section("Immutable class - attempts to break it");
        Date dob = new Date(0);
        List<String> skills = new ArrayList<>(List.of("Java"));
        ImmutablePerson person = new ImmutablePerson("Asha", dob, skills);

        dob.setTime(999_999_999_999L);       // mutate the original input
        skills.add("HACKED");
        person.getBirthDate().setTime(0);    // mutate the returned copy
        try {
            person.getSkills().add("HACKED AGAIN");
        } catch (UnsupportedOperationException e) {
            line("getSkills().add -> UnsupportedOperationException");
        }
        show("person still", person);
        show("withSkill returns new object", person.withSkill("Spring"));
        show("original unchanged", person);

        section("Records");
        Point p = new Point(1, 2);
        show("record", p + " x=" + p.x());

        section("Interview questions");
        qa("How do you make a class immutable?",
                "final class; private final fields; no setters; set everything in constructor;\n"
                        + "defensive copies of mutable params in constructor AND in getters; methods return new objects.");
        qa("Benefits of immutable objects?",
                "Thread-safe without synchronization, safe HashMap keys (hashCode stable), cacheable,\n"
                        + "easy to reason about, no defensive copies needed when sharing.");
        qa("Examples of immutable classes in JDK?",
                "String, all wrappers (Integer...), BigDecimal, BigInteger, LocalDate/LocalDateTime, UUID, records, List.of.");
        qa("Is a final reference to a List immutable?",
                "No. final only stops reassignment; the list's contents can still change.");
        qa("What is encapsulation and why use it?",
                "Bundling data with methods and hiding internal state (private fields + public methods).\n"
                        + "Allows validation, invariants, changing internals without breaking callers.");
        qa("Collections.unmodifiableList vs List.copyOf / List.of?",
                "unmodifiableList is a read-only VIEW: changes to the backing list are visible.\n"
                        + "List.copyOf/List.of produce truly immutable lists (and reject nulls).");
    }
}
