package com.interview.oop;

import static com.interview.util.Printer.*;

/**
 * Topic: classes, objects, constructors, constructor chaining, this, object counting with static.
 */
public class ClassesAndObjects {

    static class Employee {
        private static int count = 0;        // shared by all objects (class level)

        private final int id;                // per object
        private String name;
        private double salary;

        Employee() {
            this("Unknown");                 // constructor chaining with this(...)
        }

        Employee(String name) {
            this(name, 30_000);
        }

        Employee(String name, double salary) {
            this.id = ++count;               // 'this' resolves field vs parameter
            this.name = name;
            this.salary = salary;
        }

        // copy constructor (Java alternative to clone)
        Employee(Employee other) {
            this(other.name, other.salary);
        }

        Employee raise(double percent) {     // returning this enables method chaining
            salary += salary * percent / 100;
            return this;
        }

        static int getCount() {
            return count;
        }

        @Override
        public String toString() {
            return "Employee{id=" + id + ", name=" + name + ", salary=" + salary + "}";
        }
    }

    public static void main(String[] args) {
        title("Classes & Objects");

        section("Constructors and chaining");
        Employee e1 = new Employee();
        Employee e2 = new Employee("Asha");
        Employee e3 = new Employee("Ravi", 50_000).raise(10).raise(10);
        Employee e4 = new Employee(e2);
        line(e1);
        line(e2);
        line(e3);
        line("copy of e2 -> " + e4);
        show("objects created (static counter)", Employee.getCount());

        section("Reference semantics");
        Employee alias = e2;
        alias.name = "Asha Changed";
        show("e2 after changing alias", e2.name);
        show("alias == e2", alias == e2);

        section("Ways to create an object");
        line("1. new keyword");
        line("2. Class.getDeclaredConstructor().newInstance() (reflection)");
        line("3. clone()");
        line("4. Deserialization (ObjectInputStream.readObject)");
        line("5. Factory / builder methods (e.g. List.of, LocalDate.of)");

        section("Interview questions");
        qa("What is the difference between a class and an object?",
                "A class is a blueprint (type definition). An object is a runtime instance of it living on the heap.");
        qa("What is a default constructor?",
                "No-arg constructor added by the compiler ONLY when you declare no constructor at all.");
        qa("Can constructors be inherited?", "No. Subclass must call them via super(...).");
        qa("Does a constructor return a value?",
                "No return type, but it implicitly 'returns' the initialised object to the new expression.");
        qa("What is constructor chaining?",
                "Calling one constructor from another with this(...) (same class) or super(...) (parent).");
        qa("Where are objects and references stored?",
                "Objects live in the heap. Local reference variables live on the thread's stack.");
    }
}
