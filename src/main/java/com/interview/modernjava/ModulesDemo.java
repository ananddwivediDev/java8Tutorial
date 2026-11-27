package com.interview.modernjava;

import static com.interview.util.Printer.*;

/**
 * Topic: Java Platform Module System (JPMS, Java 9). This project itself is a named module:
 * see src/main/java/module-info.java.
 */
public class ModulesDemo {

    public static void main(String[] args) {
        title("Java Platform Module System (Java 9)");

        Module module = ModulesDemo.class.getModule();
        section("This class's module");
        show("module name", module.getName() == null ? "unnamed (classpath run)" : module.getName());
        show("isNamed", module.isNamed());
        if (module.isNamed()) {
            show("requires", module.getDescriptor().requires().stream()
                    .map(r -> r.name()).sorted().toList());
            show("exported packages", module.getDescriptor().exports().size());
        }
        show("java.base module of String", String.class.getModule().getName());
        show("modules in boot layer", ModuleLayer.boot().modules().size());

        section("Interview questions");
        qa("What is a Java module?",
                "A named, self-describing group of packages with a module-info.java declaring what it requires\n"
                        + "and what it exports. Gives strong encapsulation and reliable configuration.");
        qa("Key directives in module-info.java?",
                "module name { requires X; requires transitive Y; exports pkg; exports pkg to M;\n"
                        + "opens pkg (for reflection); uses Service; provides Service with Impl; }");
        qa("exports vs opens?",
                "exports: public types accessible at compile and run time. opens: deep reflective access at runtime\n"
                        + "(needed by frameworks like Hibernate/Jackson for private fields).");
        qa("What problems does JPMS solve?",
                "'JAR hell' / classpath conflicts, no real encapsulation (public = everyone), huge monolithic JDK.\n"
                        + "Enables jlink to build minimal custom runtimes.");
        qa("What is the unnamed module / automatic module?",
                "Unnamed: all classpath code (reads everything). Automatic: a plain JAR on the module path, named\n"
                        + "from its file name/manifest, exports all packages.");
        qa("How do you run this project as a module?",
                "javac -d out $(find src -name '*.java')\n"
                        + "java --module-path out --module com.interview/com.interview.Main");
    }
}
