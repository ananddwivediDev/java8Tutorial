package com.interview.basics;

import java.util.Arrays;
import java.util.List;

import static com.interview.util.Printer.*;

/**
 * Topic: arrays, multi-dimensional / jagged arrays, Arrays utility class, copying.
 */
public class ArraysDemo {

    public static void main(String[] args) {
        title("Arrays");

        section("Declaration and initialisation");
        int[] numbers = {5, 3, 9, 1, 7};
        String[] names = new String[3];    // filled with null
        show("numbers", Arrays.toString(numbers));
        show("new String[3]", Arrays.toString(names));
        show("length (a field, not a method)", numbers.length);

        section("Arrays utility class");
        int[] sorted = numbers.clone();
        Arrays.sort(sorted);
        show("sorted", Arrays.toString(sorted));
        show("binarySearch(7)", Arrays.binarySearch(sorted, 7));
        int[] filled = new int[4];
        Arrays.fill(filled, 42);
        show("fill(42)", Arrays.toString(filled));
        show("copyOf(sorted, 7)", Arrays.toString(Arrays.copyOf(sorted, 7)));
        show("copyOfRange(1,3)", Arrays.toString(Arrays.copyOfRange(sorted, 1, 3)));
        show("equals", Arrays.equals(new int[]{1, 2}, new int[]{1, 2}));
        show("stream().sum()", Arrays.stream(numbers).sum());

        section("2D and jagged arrays");
        int[][] matrix = {{1, 2, 3}, {4, 5, 6}};
        int[][] jagged = new int[3][];
        for (int i = 0; i < jagged.length; i++) {
            jagged[i] = new int[i + 1];
            Arrays.fill(jagged[i], i + 1);
        }
        show("matrix", Arrays.deepToString(matrix));
        show("jagged", Arrays.deepToString(jagged));
        show("transpose", Arrays.deepToString(transpose(matrix)));

        section("Shallow copy vs deep copy");
        int[][] shallow = matrix.clone();
        shallow[0][0] = 99;                       // inner arrays are shared!
        show("original after modifying shallow clone", Arrays.deepToString(matrix));
        int[][] deep = Arrays.stream(matrix).map(int[]::clone).toArray(int[][]::new);
        deep[0][0] = -1;
        show("original after modifying deep copy", Arrays.deepToString(matrix));

        section("Arrays.asList pitfalls");
        String[] arr = {"a", "b", "c"};
        List<String> fixed = Arrays.asList(arr);
        arr[0] = "CHANGED";                       // backed by the array
        show("asList reflects array change", fixed);
        try {
            fixed.add("d");
        } catch (UnsupportedOperationException e) {
            show("asList.add()", "UnsupportedOperationException (fixed size)");
        }
        int[] primitives = {1, 2, 3};
        show("Arrays.asList(int[]).size()", Arrays.asList(primitives).size() + "  <- a List<int[]>!");

        section("Interview questions");
        qa("What is the default value of array elements?",
                "0 for numeric, false for boolean, '\\u0000' for char, null for references.");
        qa("What happens on arr[arr.length]?", "ArrayIndexOutOfBoundsException at runtime.");
        tryOutOfBounds(numbers);
        qa("Difference between Array and ArrayList?",
                "Array: fixed size, can hold primitives, has length field, covariant.\n"
                        + "ArrayList: resizable, objects only (autoboxing), size() method, generics are invariant.");
        qa("Are arrays covariant? What is ArrayStoreException?",
                "Yes: String[] is an Object[]. Storing an Integer into it fails at runtime.");
        tryArrayStore();
        qa("Is clone() on an array deep or shallow?", "Shallow. Nested arrays/objects are shared.");
        qa("Can array size be zero or negative?",
                "Zero is allowed (new int[0]). Negative gives NegativeArraySizeException.");
    }

    static int[][] transpose(int[][] m) {
        int[][] t = new int[m[0].length][m.length];
        for (int r = 0; r < m.length; r++)
            for (int c = 0; c < m[0].length; c++)
                t[c][r] = m[r][c];
        return t;
    }

    static void tryOutOfBounds(int[] a) {
        try {
            System.out.println("    " + a[a.length]);
        } catch (ArrayIndexOutOfBoundsException e) {
            line("caught: " + e.getMessage());
        }
    }

    static void tryArrayStore() {
        Object[] objects = new String[2];
        try {
            objects[0] = 10;
        } catch (ArrayStoreException e) {
            line("caught ArrayStoreException: " + e.getMessage());
        }
    }
}
