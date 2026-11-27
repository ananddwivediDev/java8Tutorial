# Java Interview Tutorial (Java 8 → Java 17, with Java 21 notes)

A runnable, topic-wise Java project covering **every major Java feature** and **~570 interview questions & coding problems**.
Each class is a small, self-contained program: it **demonstrates the concept with live output** and then prints the
**interview questions with answers** for that topic (numbered `Q1, Q2 ...`).

- 13 topics · 80 topic classes · runnable one by one or all together
- Packaged as a **Java module** (`com.interview`, see [`module-info.java`](src/main/java/module-info.java))
- No external libraries. Only the JDK is needed.

---

## 1. Requirements

| Tool | Version |
|------|---------|
| JDK  | **17 or newer** (records, sealed classes, text blocks, switch expressions, instanceof patterns) |
| Maven (optional) | 3.8+ |

Check with `java -version` and `javac -version`.

> The project compiles with `--release 17`. Tested on JDK 17 and JDK 21.
> The Java 8 topics (lambdas, streams, Optional, java.time, CompletableFuture...) are all in the
> [`java8`](src/main/java/com/interview/java8) package.
>
> **Java 21 features** (switch pattern matching, record patterns, virtual threads, sequenced collections) are
> still covered: the Java 21 syntax is shown in comments and answers, and the runnable code uses the Java 17
> equivalent. `VirtualThreadsDemo` actually runs virtual threads when you launch it on a Java 21+ JVM.

---

## 2. How to run

### Option A: scripts (plain `javac` + module path, no Maven)

```bat
:: Windows
run.bat                  :: interactive menu
run.bat java8            :: run every class in a topic
run.bat HashMapInternals :: run a single class
run.bat all              :: run everything
run.bat list             :: list topics and classes
```

```bash
# macOS / Linux / Git Bash
chmod +x run.sh
./run.sh java8
```

### Option B: manual commands

```bash
javac -d out $(find src/main/java -name "*.java")
java --module-path out --module com.interview/com.interview.Main            # menu
java --module-path out --module com.interview/com.interview.Main collections
java --module-path out --module com.interview/com.interview.java8.StreamCodingQuestions   # any class directly
```

On Windows PowerShell: `javac -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName`

### Option C: Maven

```bash
mvn compile exec:java                        # menu
mvn compile exec:java -Dexec.args="java8"    # one topic
mvn compile exec:java -Dexec.args="all"      # everything
mvn package && java -jar target/java-interview-tutorial-1.0.0.jar oop
```

### Option D: IntelliJ IDEA

1. Open the `java8Tutorial` folder. When IntelliJ offers to **Load Maven project**, accept it
   (or right-click `pom.xml` → *Add as Maven Project*).
   Without Maven: right-click `src/main/java` → *Mark Directory as → Sources Root*.
2. *File → Project Structure → Project*: set **SDK = 17** (or newer) and **Language level = 17**.
3. Open any class (e.g. `StreamBasics.java`) and click ▶ next to `main`, or run `com.interview.Main`.

### Runner arguments (`com.interview.Main`)

| Argument | Effect |
|----------|--------|
| *(none)* | Interactive menu (type a number, topic key, or class name) |
| `list` | Show all topics and their classes |
| `<topic>` | Run all classes of a topic, e.g. `java8`, `multithreading` |
| `<ClassName>` | Run one class, e.g. `SingletonPattern` |
| `all` | Run every class (about 10 seconds) |

---

## 3. Project structure

```
java8Tutorial/
├── pom.xml
├── run.bat / run.sh
├── README.md
└── src/main/java/
    ├── module-info.java
    └── com/interview/
        ├── Main.java                 <- topic runner / menu
        ├── util/Printer.java         <- console helpers (title, section, qa)
        ├── basics/  oop/  exceptions/  collections/  generics/
        ├── java8/   multithreading/  modernjava/
        ├── designpatterns/  jvm/  io/  reflection/
        └── coding/
```

---

## 4. Topic index: every file and what it covers

Legend: **Q** = number of interview questions or coding problems printed by the class.

### 4.1 Core Java Basics (`basics`)

| File | Covers | Q |
|------|--------|---|
| [DataTypesAndVariables](src/main/java/com/interview/basics/DataTypesAndVariables.java) | 8 primitives & ranges, default values, widening/narrowing casts, overflow, floating-point precision, BigDecimal, literals, `var`, **pass-by-value** | 5 |
| [OperatorsAndControlFlow](src/main/java/com/interview/basics/OperatorsAndControlFlow.java) | `i++` vs `++i` tricks, `%` with negatives, `&&` vs `&`, bitwise & shift operators, labelled break/continue, switch fall-through | 5 |
| [StringDemo](src/main/java/com/interview/basics/StringDemo.java) | String pool, `==` vs `equals`, `intern()`, compile-time constants, immutability, StringBuilder vs StringBuffer, Java 11+ String methods | 8 |
| [ArraysDemo](src/main/java/com/interview/basics/ArraysDemo.java) | Arrays utility class, 2D/jagged arrays, shallow vs deep copy, `Arrays.asList` pitfalls, covariance & `ArrayStoreException` | 6 |
| [WrapperClassesAndAutoboxing](src/main/java/com/interview/basics/WrapperClassesAndAutoboxing.java) | Autoboxing, **Integer cache (-128..127)**, NPE on unboxing, overload resolution (widening > boxing > varargs), `remove(int)` vs `remove(Object)` | 5 |
| [BasicsInterviewQuestions](src/main/java/com/interview/basics/BasicsInterviewQuestions.java) | JDK vs JRE vs JVM, platform independence, `main` method, JIT, access modifiers, **initialisation order**, final/finally/finalize, marker interfaces, keywords | 18 |

### 4.2 Object-Oriented Programming (`oop`)

| File | Covers | Q |
|------|--------|---|
| [ClassesAndObjects](src/main/java/com/interview/oop/ClassesAndObjects.java) | Constructors, constructor chaining `this(...)`, copy constructor, static counter, ways to create objects | 6 |
| [InheritanceDemo](src/main/java/com/interview/oop/InheritanceDemo.java) | Constructor order, `super`, field & static method hiding, **diamond problem** with default methods, composition vs inheritance | 8 |
| [PolymorphismDemo](src/main/java/com/interview/oop/PolymorphismDemo.java) | Overloading vs overriding, overriding rules, covariant return, dynamic dispatch, `print(null)` puzzle, up/downcasting | 6 |
| [AbstractionDemo](src/main/java/com/interview/oop/AbstractionDemo.java) | **Abstract class vs interface**, template method, Java 8 default/static & Java 9 private interface methods | 7 |
| [EncapsulationAndImmutability](src/main/java/com/interview/oop/EncapsulationAndImmutability.java) | Encapsulation with validation, **how to write an immutable class** (defensive copies), records | 6 |
| [StaticAndFinalDemo](src/main/java/com/interview/oop/StaticAndFinalDemo.java) | static vs instance, blank final, final reference vs final object, effectively final, static call on null reference | 9 |
| [InnerClassesDemo](src/main/java/com/interview/oop/InnerClassesDemo.java) | Static nested, inner, local, anonymous classes; `Outer.this`; anonymous class vs lambda; memory leaks | 5 |
| [EqualsAndHashCodeDemo](src/main/java/com/interview/oop/EqualsAndHashCodeDemo.java) | **equals/hashCode contract**, what breaks in HashSet/HashMap, mutable keys, getClass vs instanceof | 6 |
| [ObjectClassAndCloning](src/main/java/com/interview/oop/ObjectClassAndCloning.java) | Methods of `Object`, Cloneable, **shallow vs deep clone**, alternatives to clone | 5 |
| [EnumDemo](src/main/java/com/interview/oop/EnumDemo.java) | Enum fields/constructors, constant-specific methods, `valueOf`/`ordinal`, EnumSet/EnumMap, enum singleton | 6 |
| [OopInterviewQuestions](src/main/java/com/interview/oop/OopInterviewQuestions.java) | 4 pillars, **SOLID with code**, association/aggregation/composition, coupling & cohesion, DI/IoC, POJO vs JavaBean | 10 |

### 4.3 Exception Handling (`exceptions`)

| File | Covers | Q |
|------|--------|---|
| [ExceptionBasics](src/main/java/com/interview/exceptions/ExceptionBasics.java) | Hierarchy, checked vs unchecked, multi-catch, chaining, helpful NPE, StackOverflowError, ClassNotFoundException vs NoClassDefFoundError | 7 |
| [CustomExceptions](src/main/java/com/interview/exceptions/CustomExceptions.java) | Custom checked & unchecked exceptions with error codes, best practices | 4 |
| [TryWithResourcesDemo](src/main/java/com/interview/exceptions/TryWithResourcesDemo.java) | AutoCloseable, closing order, **suppressed exceptions**, Java 9 effectively-final resources | 4 |
| [FinallyTrickyQuestions](src/main/java/com/interview/exceptions/FinallyTrickyQuestions.java) | **"What is the output?"**: return in finally, modifying the returned value, swallowed exceptions, overriding & exceptions, precise rethrow | 8 |

### 4.4 Collections Framework (`collections`)

| File | Covers | Q |
|------|--------|---|
| [ListDemo](src/main/java/com/interview/collections/ListDemo.java) | **ArrayList vs LinkedList vs Vector**, growth, ListIterator, CopyOnWriteArrayList, immutable lists | 7 |
| [SetDemo](src/main/java/com/interview/collections/SetDemo.java) | HashSet vs LinkedHashSet vs TreeSet, set algebra, NavigableSet, how HashSet works internally | 4 |
| [MapDemo](src/main/java/com/interview/collections/MapDemo.java) | HashMap/LinkedHashMap/TreeMap/Hashtable, **Java 8 Map API** (merge, compute...), word frequency, IdentityHashMap, WeakHashMap | 5 |
| [HashMapInternals](src/main/java/com/interview/collections/HashMapInternals.java) | **HashMap internal working + a HashMap built from scratch**: buckets, hashing, collisions, resize, Java 8 treeify | 8 |
| [ComparableVsComparator](src/main/java/com/interview/collections/ComparableVsComparator.java) | Comparable vs Comparator, Java 8 `comparing().thenComparing().reversed()`, nullsFirst, subtraction-overflow bug | 5 |
| [IteratorFailFastFailSafe](src/main/java/com/interview/collections/IteratorFailFastFailSafe.java) | **Fail-fast vs fail-safe**, ConcurrentModificationException, modCount, safe removal | 4 |
| [QueueAndDequeDemo](src/main/java/com/interview/collections/QueueAndDequeDemo.java) | Queue/Deque, ArrayDeque as stack, PriorityQueue min/max heap, balanced parentheses, top-K | 5 |
| [ConcurrentCollectionsDemo](src/main/java/com/interview/collections/ConcurrentCollectionsDemo.java) | **ConcurrentHashMap internals** vs synchronizedMap, lost updates demo, LongAdder, ConcurrentSkipListMap | 5 |
| [CollectionsInterviewQuestions](src/main/java/com/interview/collections/CollectionsInterviewQuestions.java) | Hierarchy, Collection vs Collections, **LRU cache (2 ways)**, sort map by value, null support, Big-O table | 9 |

### 4.5 Generics (`generics`)

| File | Covers | Q |
|------|--------|---|
| [GenericsDemo](src/main/java/com/interview/generics/GenericsDemo.java) | Generic classes/methods/interfaces, bounded & multiple bounds, raw types | 7 |
| [WildcardsAndErasure](src/main/java/com/interview/generics/WildcardsAndErasure.java) | `?`, `? extends`, `? super`, **PECS**, invariance, **type erasure**, bridge methods | 6 |

### 4.6 Java 8 Features (`java8`)

| File | Covers | Q |
|------|--------|---|
| [LambdaExpressions](src/main/java/com/interview/java8/LambdaExpressions.java) | Lambda syntax, effectively final capture, `this` in lambda vs anonymous class, currying | 6 |
| [FunctionalInterfacesDemo](src/main/java/com/interview/java8/FunctionalInterfacesDemo.java) | Predicate, Function, Consumer, Supplier, Bi-variants, operators, primitive specialisations, `andThen` vs `compose` | 7 |
| [MethodReferencesDemo](src/main/java/com/interview/java8/MethodReferencesDemo.java) | The **4 kinds of method references** | 4 |
| [DefaultAndStaticMethods](src/main/java/com/interview/java8/DefaultAndStaticMethods.java) | Default/static interface methods and the 3 **conflict resolution rules** | 5 |
| [StreamBasics](src/main/java/com/interview/java8/StreamBasics.java) | Creating streams, intermediate vs terminal ops, **laziness**, execution order, single-use streams | 6 |
| [StreamCollectorsDemo](src/main/java/com/interview/java8/StreamCollectorsDemo.java) | toMap with merge, **groupingBy / partitioningBy**, downstream collectors, statistics, filtering/flatMapping, teeing | 5 |
| [StreamAdvanced](src/main/java/com/interview/java8/StreamAdvanced.java) | **map vs flatMap**, 3 forms of reduce, primitive streams, **parallel streams** & pitfalls, mapMulti | 5 |
| [OptionalDemo](src/main/java/com/interview/java8/OptionalDemo.java) | Optional API, **orElse vs orElseGet**, safe navigation with map/flatMap, Java 9–11 additions, anti-patterns | 6 |
| [DateTimeApiDemo](src/main/java/com/interview/java8/DateTimeApiDemo.java) | LocalDate/Time, ZonedDateTime, Instant, Period vs Duration, formatting, TemporalAdjusters | 5 |
| [CompletableFutureDemo](src/main/java/com/interview/java8/CompletableFutureDemo.java) | supplyAsync, thenApply/thenCompose/thenCombine, allOf/anyOf, exceptionally/handle, timeouts | 6 |
| [StreamCodingQuestions](src/main/java/com/interview/java8/StreamCodingQuestions.java) | **53 stream coding problems** on numbers, strings and an Employee dataset (2nd highest salary, group by dept, first non-repeated char...) | 53 |
| [Java8InterviewQuestions](src/main/java/com/interview/java8/Java8InterviewQuestions.java) | Java 8 feature list, Metaspace vs PermGen, StringJoiner, Base64, internal vs external iteration, Spliterator | 16 |
| [Employee](src/main/java/com/interview/java8/Employee.java) | Sample dataset (record) shared by the stream demos | – |

### 4.7 Multithreading & Concurrency (`multithreading`)

| File | Covers | Q |
|------|--------|---|
| [ThreadBasics](src/main/java/com/interview/multithreading/ThreadBasics.java) | 5 ways to create threads, **start vs run**, all **thread states** shown live, join, interrupt, daemon | 10 |
| [SynchronizationDemo](src/main/java/com/interview/multithreading/SynchronizationDemo.java) | Race condition demo, synchronized method/block/static, object vs class lock, reentrancy | 8 |
| [VolatileAndAtomic](src/main/java/com/interview/multithreading/VolatileAndAtomic.java) | Visibility problem, **volatile is not atomic**, AtomicInteger, CAS, ABA, Java Memory Model | 7 |
| [ProducerConsumer](src/main/java/com/interview/multithreading/ProducerConsumer.java) | **Producer-consumer** with wait/notifyAll and with BlockingQueue (poison pill) | 5 |
| [ExecutorServiceDemo](src/main/java/com/interview/multithreading/ExecutorServiceDemo.java) | Thread pools, Future, invokeAll/Any, scheduling, **ThreadPoolExecutor parameters & rejection policies** | 8 |
| [LocksDemo](src/main/java/com/interview/multithreading/LocksDemo.java) | ReentrantLock, tryLock, fairness, Condition, ReadWriteLock, StampedLock | 5 |
| [DeadlockDemo](src/main/java/com/interview/multithreading/DeadlockDemo.java) | **Creates a real deadlock, detects it with ThreadMXBean**, then fixes with lock ordering and tryLock | 5 |
| [ConcurrencyUtilities](src/main/java/com/interview/multithreading/ConcurrencyUtilities.java) | **CountDownLatch vs CyclicBarrier**, Semaphore, Phaser, Exchanger | 4 |
| [ThreadLocalAndForkJoin](src/main/java/com/interview/multithreading/ThreadLocalAndForkJoin.java) | ThreadLocal (and its leak), InheritableThreadLocal, Fork/Join RecursiveTask, work stealing | 5 |
| [ThreadCodingProblems](src/main/java/com/interview/multithreading/ThreadCodingProblems.java) | **Print odd/even with 2 threads**, print sequence with 3 threads, ping-pong with semaphores | 3 |
| [MultithreadingInterviewQuestions](src/main/java/com/interview/multithreading/MultithreadingInterviewQuestions.java) | Process vs thread, concurrency vs parallelism, happens-before, monitors, UncaughtExceptionHandler, thread dumps | 13 |

### 4.8 Modern Java: 9 to 17, plus Java 21 notes (`modernjava`)

| File | Covers | Q |
|------|--------|---|
| [Java9To17Features](src/main/java/com/interview/modernjava/Java9To17Features.java) | Version-by-version tour: `List.of`, `var`, new String/Files/Optional/Stream methods, Process API, **features by LTS** | 5 |
| [RecordsDemo](src/main/java/com/interview/modernjava/RecordsDemo.java) | **Records**: compact constructors, validation, defensive copies, generic & local records | 6 |
| [SealedClassesDemo](src/main/java/com/interview/modernjava/SealedClassesDemo.java) | **Sealed** classes/interfaces (Java 17), `permits`, final/sealed/non-sealed, Java 21 exhaustive switch (in comments) | 5 |
| [PatternMatchingDemo](src/main/java/com/interview/modernjava/PatternMatchingDemo.java) | instanceof patterns (Java 16/17), `yield`; Java 21 **switch patterns, `when` guards, record patterns** shown side by side | 6 |
| [VirtualThreadsDemo](src/main/java/com/interview/modernjava/VirtualThreadsDemo.java) | **Virtual threads**: platform-pool baseline; runs 10,000 virtual threads when launched on Java 21+ | 6 |
| [SequencedCollectionsDemo](src/main/java/com/interview/modernjava/SequencedCollectionsDemo.java) | First/last access the Java 17 way vs Java 21 `getFirst/getLast/reversed` | 3 |
| [ModulesDemo](src/main/java/com/interview/modernjava/ModulesDemo.java) | **JPMS** (this project is a module): requires/exports/opens, unnamed & automatic modules | 6 |

### 4.9 Design Patterns (`designpatterns`)

| File | Covers | Q |
|------|--------|---|
| [SingletonPattern](src/main/java/com/interview/designpatterns/SingletonPattern.java) | Eager, lazy, synchronized, **double-checked locking**, holder, enum, and breaking it via concurrency, reflection and serialization | 6 |
| [CreationalPatterns](src/main/java/com/interview/designpatterns/CreationalPatterns.java) | Factory (with lambda registry), Abstract Factory, **Builder**, Prototype | 4 |
| [StructuralPatterns](src/main/java/com/interview/designpatterns/StructuralPatterns.java) | Adapter, **Decorator**, Proxy (incl. **JDK dynamic proxy** as used by Spring AOP), Facade | 4 |
| [BehavioralPatterns](src/main/java/com/interview/designpatterns/BehavioralPatterns.java) | **Strategy**, **Observer**, Template Method, Chain of Responsibility, Command with undo | 5 |

### 4.10 JVM, Memory & GC (`jvm`)

| File | Covers | Q |
|------|--------|---|
| [JvmMemoryDemo](src/main/java/com/interview/jvm/JvmMemoryDemo.java) | JVM architecture, **heap vs stack vs metaspace** (live MXBean stats), JVM flags, OOM types, JIT, escape analysis | 7 |
| [GarbageCollectionDemo](src/main/java/com/interview/jvm/GarbageCollectionDemo.java) | GC eligibility, GC roots, generational GC, collectors (G1/ZGC...), **strong/soft/weak/phantom references** | 9 |
| [ClassLoadingDemo](src/main/java/com/interview/jvm/ClassLoadingDemo.java) | Class loader hierarchy, **parent delegation**, what triggers initialisation, `Class.forName` vs `loadClass` | 6 |

### 4.11 I/O & Serialization (`io`)

| File | Covers | Q |
|------|--------|---|
| [FileIoAndNio](src/main/java/com/interview/io/FileIoAndNio.java) | Byte vs character streams, buffering, **NIO.2 Files/Path**, walking directories, io vs nio | 6 |
| [SerializationDemo](src/main/java/com/interview/io/SerializationDemo.java) | Serializable, **serialVersionUID**, transient vs static, non-serializable parent, writeObject/readObject, Externalizable | 7 |

### 4.12 Reflection & Annotations (`reflection`)

| File | Covers | Q |
|------|--------|---|
| [ReflectionDemo](src/main/java/com/interview/reflection/ReflectionDemo.java) | Class objects, inspecting members, private field/method access, constructors, drawbacks | 5 |
| [AnnotationsDemo](src/main/java/com/interview/reflection/AnnotationsDemo.java) | Custom annotations, retention/target, **a mini validator and a mini JUnit runner**, repeatable annotations | 5 |

### 4.13 Coding Problems: DSA (`coding`)

| File | Covers | Q |
|------|--------|---|
| [StringProblems](src/main/java/com/interview/coding/StringProblems.java) | Reverse, palindrome, anagram, first non-repeating, longest unique substring, longest palindrome, rotation, compression, permutations, atoi | 17 |
| [ArrayProblems](src/main/java/com/interview/coding/ArrayProblems.java) | Two Sum, missing number, second largest, **Kadane**, rotate, move zeros, merge sorted, Boyer-Moore, stock profit, Dutch flag | 15 |
| [NumberProblems](src/main/java/com/interview/coding/NumberProblems.java) | Fibonacci (DP), prime & sieve, factorial (BigInteger), Armstrong, GCD/LCM, swap without temp, fast power, FizzBuzz, pyramid | 16 |
| [SortingAndSearching](src/main/java/com/interview/coding/SortingAndSearching.java) | Bubble, selection, insertion, **merge, quick, heap sort**, binary search variants, complexity table | 4 |
| [DataStructureProblems](src/main/java/com/interview/coding/DataStructureProblems.java) | Reverse linked list, cycle detection, middle node, stack via queue, queue via stacks, min-stack, tree traversals, BST validation, LCA | 13 |

---

## 5. Quick topic finder: popular interview questions → file

| Question | File |
|----------|------|
| How does HashMap work internally? | `collections/HashMapInternals` |
| equals() and hashCode() contract | `oop/EqualsAndHashCodeDemo` |
| How do you create an immutable class? | `oop/EncapsulationAndImmutability` |
| Why is String immutable? String pool? | `basics/StringDemo` |
| Abstract class vs interface | `oop/AbstractionDemo` |
| Fail-fast vs fail-safe iterators | `collections/IteratorFailFastFailSafe` |
| ConcurrentHashMap vs synchronizedMap | `collections/ConcurrentCollectionsDemo` |
| Comparable vs Comparator | `collections/ComparableVsComparator` |
| Implement an LRU cache | `collections/CollectionsInterviewQuestions` |
| map vs flatMap, parallel streams | `java8/StreamAdvanced` |
| groupingBy / partitioningBy | `java8/StreamCollectorsDemo` |
| Second highest salary with streams | `java8/StreamCodingQuestions` |
| orElse vs orElseGet | `java8/OptionalDemo` |
| Future vs CompletableFuture | `java8/CompletableFutureDemo` |
| volatile vs synchronized vs Atomic | `multithreading/VolatileAndAtomic` |
| Producer-consumer problem | `multithreading/ProducerConsumer` |
| Deadlock: create, detect, prevent | `multithreading/DeadlockDemo` |
| CountDownLatch vs CyclicBarrier | `multithreading/ConcurrencyUtilities` |
| ThreadPoolExecutor parameters | `multithreading/ExecutorServiceDemo` |
| Print odd/even using two threads | `multithreading/ThreadCodingProblems` |
| Singleton: thread-safe & unbreakable | `designpatterns/SingletonPattern` |
| JVM memory areas, heap vs stack | `jvm/JvmMemoryDemo` |
| Types of references, GC algorithms | `jvm/GarbageCollectionDemo` |
| What is the output of try/finally with return? | `exceptions/FinallyTrickyQuestions` |
| serialVersionUID, transient | `io/SerializationDemo` |
| Records, sealed classes, virtual threads | `modernjava/*` |

---

## 6. Adding your own topic

1. Create a class with a `public static void main(String[] args)` in a package under `com.interview`.
2. Use `Printer.title(...)`, `Printer.section(...)` and `Printer.qa(question, answer)` for consistent output.
3. For a new package, add `exports com.interview.<pkg>;` to `module-info.java`.
4. Register the class in the `static {}` block of `Main.java` so `run.bat <topic>` and `all` pick it up.
