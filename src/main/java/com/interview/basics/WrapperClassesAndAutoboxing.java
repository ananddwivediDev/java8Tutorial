package com.interview.basics;

import java.util.ArrayList;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: wrapper classes, autoboxing/unboxing, Integer cache, NPE on unboxing.
 */
public class WrapperClassesAndAutoboxing {

    public static void main(String[] args) {
        title("Wrapper Classes & Autoboxing");

        section("Autoboxing / unboxing");
        Integer boxed = 10;            // Integer.valueOf(10)
        int unboxed = boxed;           // boxed.intValue()
        show("boxed", boxed);
        show("unboxed", unboxed);

        section("Integer cache (-128 to 127)");
        Integer a = 127, b = 127;
        Integer c = 128, d = 128;
        show("127 == 127", a == b);
        show("128 == 128", c == d);
        show("128 equals 128", c.equals(d));
        show("new Integer is deprecated; valueOf uses cache", Integer.valueOf(100) == Integer.valueOf(100));

        section("NullPointerException while unboxing");
        Integer nothing = null;
        try {
            int value = nothing;
            show("value", value);
        } catch (NullPointerException e) {
            show("int value = (Integer) null", "NullPointerException");
        }

        section("Overloading: widening beats boxing beats varargs");
        call(5);

        section("List.remove(int) vs remove(Object)");
        List<Integer> list = new ArrayList<>(List.of(10, 20, 30, 1));
        list.remove(1);                      // removes INDEX 1 -> 20
        show("after remove(1)", list);
        list.remove(Integer.valueOf(1));     // removes VALUE 1
        show("after remove(Integer.valueOf(1))", list);

        section("Parsing and conversion");
        show("Integer.parseInt(\"42\")", Integer.parseInt("42"));
        show("Integer.valueOf(\"42\")", Integer.valueOf("42"));
        show("Integer.toBinaryString(10)", Integer.toBinaryString(10));
        show("Integer.toHexString(255)", Integer.toHexString(255));
        show("Integer.parseInt(\"ff\", 16)", Integer.parseInt("ff", 16));
        show("Character.isDigit('7')", Character.isDigit('7'));
        show("Boolean.parseBoolean(\"TRUE\")", Boolean.parseBoolean("TRUE"));
        show("Integer.compare(3, 7)", Integer.compare(3, 7));
        show("Integer.bitCount(7)", Integer.bitCount(7));

        section("Interview questions");
        qa("What is the output of Integer a=1000, b=1000; a==b ?",
                "false. Only -128..127 are cached (upper bound tunable via -XX:AutoBoxCacheMax).\n"
                        + "Always compare wrappers with equals().");
        qa("Which wrapper classes have caches?",
                "Byte, Short, Integer, Long (-128..127), Character (0..127), Boolean (TRUE/FALSE).\n"
                        + "Float and Double have no cache.");
        qa("Why can't generics use primitives?",
                "Generics are implemented with type erasure to Object; primitives are not Objects.");
        qa("parseInt vs valueOf?", "parseInt returns primitive int; valueOf returns Integer (may be cached).");
        qa("Performance issue with autoboxing?",
                "Boxing in hot loops creates garbage, e.g. Long sum = 0L; sum += i; creates a Long per iteration.");
    }

    static void call(long x) {
        line("call(long) chosen  -> widening wins");
    }

    static void call(Integer x) {
        line("call(Integer) chosen");
    }

    static void call(int... x) {
        line("call(int...) chosen");
    }
}
