package com.interview.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Externalizable;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutput;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;

import static com.interview.util.Printer.*;

/**
 * Topic: Serializable, serialVersionUID, transient, static fields, inheritance rules,
 * custom writeObject/readObject, Externalizable.
 */
public class SerializationDemo {

    static class Base {                         // NOT serializable parent
        String baseField = "base-default";
        Base() { line("   Base() no-arg constructor called during deserialization"); }
    }

    static class User extends Base implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        static String company = "Acme";         // static: belongs to class, not serialized
        String name;
        transient String password;              // skipped
        transient int loginCount;               // custom-serialized below
        Address address;                        // must also be Serializable

        User(String name, String password) {
            this.name = name;
            this.password = password;
            this.loginCount = 7;
            this.address = new Address("Pune");
            this.baseField = "base-changed";
        }

        @Serial
        private void writeObject(ObjectOutputStream out) throws IOException {
            out.defaultWriteObject();
            out.writeInt(loginCount * 100);      // e.g. encrypt / transform
        }

        @Serial
        private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            loginCount = in.readInt() / 100;
        }
    }

    record Address(String city) implements Serializable { }

    static class NotSerializable { }

    static class Holder implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        NotSerializable ref = new NotSerializable();
    }

    static class Config implements Externalizable {
        String env;
        int port;

        public Config() { }                     // REQUIRED public no-arg constructor

        Config(String env, int port) { this.env = env; this.port = port; }

        @Override
        public void writeExternal(ObjectOutput out) throws IOException {
            out.writeUTF(env);
            out.writeInt(port);
        }

        @Override
        public void readExternal(ObjectInput in) throws IOException {
            env = in.readUTF();
            port = in.readInt();
        }
    }

    public static void main(String[] args) throws Exception {
        title("Serialization");

        section("Serialize & deserialize");
        User u = new User("asha", "secret");
        byte[] bytes = serialize(u);
        show("serialized bytes", bytes.length);
        User.company = "Changed Corp";
        User copy = (User) deserialize(bytes);
        show("name", copy.name);
        show("password (transient)", copy.password);
        show("loginCount (custom readObject)", copy.loginCount);
        show("address (nested serializable)", copy.address);
        show("baseField (non-serializable parent re-initialised)", copy.baseField);
        show("static company (current class value)", User.company);
        show("same object?", copy == u);

        section("NotSerializableException");
        try {
            serialize(new Holder());
        } catch (NotSerializableException e) {
            show("error", e.getMessage());
        }

        section("Externalizable");
        Config cfg = (Config) deserialize(serialize(new Config("prod", 8080)));
        show("config", cfg.env + ":" + cfg.port);

        section("Interview questions");
        qa("What is serialization?",
                "Converting an object graph into a byte stream (ObjectOutputStream) to store or send it;\n"
                        + "deserialization rebuilds it (ObjectInputStream).");
        qa("What is serialVersionUID? What if you don't declare it?",
                "A version id checked on deserialization. If absent, the JVM computes one from the class structure, so\n"
                        + "any change (new field) gives InvalidClassException. Always declare it explicitly.");
        qa("transient vs static fields?",
                "Neither is serialized. transient gets the default value (null/0) after deserialization;\n"
                        + "static belongs to the class and shows whatever the class currently holds.");
        qa("What if the parent class is not Serializable?",
                "Its fields aren't saved; its no-arg constructor runs during deserialization (must exist and be accessible).\n"
                        + "If the parent IS Serializable, the child is automatically serializable.");
        qa("Serializable vs Externalizable?",
                "Serializable: marker interface, JVM handles everything (customise with writeObject/readObject).\n"
                        + "Externalizable: you write all fields manually (writeExternal/readExternal), needs public no-arg\n"
                        + "constructor, can be faster and more compact.");
        qa("Is the constructor called on deserialization?",
                "Not for the Serializable class itself - only for the first non-serializable superclass.");
        qa("Security concerns with Java serialization?",
                "Deserializing untrusted data can execute gadget chains (RCE). Use ObjectInputFilter (Java 9), or\n"
                        + "safer formats like JSON/Protobuf.");
    }

    static byte[] serialize(Object o) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) { out.writeObject(o); }
        return bos.toByteArray();
    }

    static Object deserialize(byte[] b) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(b))) { return in.readObject(); }
    }
}
