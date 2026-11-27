package com.interview.oop;

import java.util.ArrayList;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: java.lang.Object methods, Cloneable, shallow vs deep clone, copy constructor.
 */
public class ObjectClassAndCloning {

    static class Address implements Cloneable {
        String city;
        Address(String city) { this.city = city; }

        @Override
        protected Address clone() throws CloneNotSupportedException {
            return (Address) super.clone();
        }
    }

    static class Person implements Cloneable {
        String name;
        Address address;
        List<String> phones = new ArrayList<>();

        Person(String name, Address address) { this.name = name; this.address = address; }

        // shallow clone: field-by-field copy, references shared
        Person shallowClone() throws CloneNotSupportedException {
            return (Person) super.clone();
        }

        // deep clone: also clone mutable referenced objects
        @Override
        protected Person clone() throws CloneNotSupportedException {
            Person copy = (Person) super.clone();
            copy.address = address.clone();
            copy.phones = new ArrayList<>(phones);
            return copy;
        }

        @Override
        public String toString() { return name + " @ " + address.city + " " + phones; }
    }

    static class NotCloneable {
        Object tryClone() throws CloneNotSupportedException { return super.clone(); }
    }

    public static void main(String[] args) throws Exception {
        title("Object Class & Cloning");

        section("Methods of java.lang.Object");
        line("equals, hashCode, toString, getClass, clone, finalize (deprecated),");
        line("wait(), wait(long), wait(long,int), notify(), notifyAll()");
        Object o = new Object();
        show("default toString", o.toString().replaceAll("@.*", "@<hash in hex>"));
        show("getClass()", "abc".getClass().getName());

        section("Shallow clone");
        Person original = new Person("Asha", new Address("Pune"));
        original.phones.add("111");
        Person shallow = original.shallowClone();
        shallow.address.city = "Delhi";
        shallow.phones.add("222");
        show("original after changing shallow copy", original);

        section("Deep clone");
        Person deep = original.clone();
        deep.address.city = "Mumbai";
        deep.phones.add("333");
        show("original after changing deep copy", original);
        show("deep copy", deep);

        section("Clone without Cloneable");
        try {
            new NotCloneable().tryClone();
        } catch (CloneNotSupportedException e) {
            show("result", "CloneNotSupportedException");
        }

        section("Interview questions");
        qa("Why is Cloneable a marker interface with no clone() method?",
                "Design flaw: Cloneable only changes Object.clone()'s behaviour (else CloneNotSupportedException).\n"
                        + "clone() is protected in Object, so you must override and widen it.");
        qa("Does clone() call the constructor?", "No. It copies the object memory field-by-field.");
        qa("Alternatives to clone()?",
                "Copy constructor, static factory (copyOf), serialization-based deep copy, or immutable objects.\n"
                        + "Effective Java recommends copy constructors.");
        qa("What are the methods of Object used for inter-thread communication?",
                "wait(), notify(), notifyAll() - must be called while holding the object's monitor.");
        qa("Why are wait/notify in Object and not in Thread?",
                "Because locks (monitors) belong to objects, and any object can be a lock.");
    }
}
