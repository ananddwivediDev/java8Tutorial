package com.interview.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static com.interview.util.Printer.*;

/**
 * Topic: java.io streams vs readers, buffering, NIO.2 Files/Path API, walking directories.
 * Everything happens in a temp directory that is deleted at the end.
 */
public class FileIoAndNio {

    public static void main(String[] args) throws IOException {
        title("File I/O & NIO.2");
        Path dir = Files.createTempDirectory("interview-io");

        section("Classic java.io: BufferedWriter / BufferedReader");
        Path txt = dir.resolve("notes.txt");
        try (BufferedWriter w = new BufferedWriter(new FileWriter(txt.toFile()))) {
            w.write("line one");
            w.newLine();
            w.write("line two");
        }
        try (BufferedReader r = new BufferedReader(new FileReader(txt.toFile()))) {
            String line;
            while ((line = r.readLine()) != null) line("read: " + line);
        }

        section("Byte streams: copy bytes");
        Path copy = dir.resolve("copy.txt");
        try (InputStream in = Files.newInputStream(txt); OutputStream out = Files.newOutputStream(copy)) {
            show("bytes copied (transferTo, Java 9)", in.transferTo(out));
        }

        section("NIO.2 Files helpers");
        Files.write(txt, List.of("line three"), StandardOpenOption.APPEND);
        show("readAllLines", Files.readAllLines(txt, StandardCharsets.UTF_8));
        try (Stream<String> lines = Files.lines(txt)) {          // lazy, must be closed
            show("lines().filter(contains two)", lines.filter(l -> l.contains("two")).toList());
        }
        show("size bytes", Files.size(txt));
        show("exists / isDirectory", Files.exists(txt) + " / " + Files.isDirectory(dir));
        Path moved = Files.move(copy, dir.resolve("renamed.txt"));
        show("moved to", moved.getFileName());

        section("Path operations");
        Path p = Path.of("/home/user/docs/../report.pdf");
        show("normalize", p.normalize());
        show("getFileName", p.getFileName());
        show("getParent", p.normalize().getParent());
        show("resolve", Path.of("/data").resolve("img/a.png"));
        show("relativize", Path.of("/a/b").relativize(Path.of("/a/b/c/d")));

        section("Walking a directory tree");
        Files.createDirectories(dir.resolve("sub/deeper"));
        Files.writeString(dir.resolve("sub/deeper/x.log"), "log");
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.map(dir::relativize).map(Path::toString).filter(s -> !s.isEmpty()).sorted()
                    .forEach(s -> line("  " + s));
        }

        // cleanup: delete children before parents
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        }
        show("temp dir deleted", !Files.exists(dir));

        section("Interview questions");
        qa("Byte streams vs character streams?",
                "Byte streams (InputStream/OutputStream) handle raw bytes (images, binary). Character streams\n"
                        + "(Reader/Writer) handle text with charset encoding. InputStreamReader bridges bytes -> chars.");
        qa("Why use BufferedReader/BufferedWriter?",
                "They reduce expensive system calls by reading/writing in chunks (default 8KB buffer); readLine() helper.");
        qa("java.io vs java.nio?",
                "java.io: stream-oriented, blocking. java.nio (Java 4): buffer & channel oriented, non-blocking I/O with\n"
                        + "Selectors (one thread many connections - used by Netty). NIO.2 (Java 7): Path, Files, WatchService.");
        qa("File vs Path?",
                "Path (NIO.2) is the modern replacement: better error reporting (exceptions instead of booleans),\n"
                        + "symbolic links, file attributes, works with Files utility methods.");
        qa("Why must Files.lines() be closed?", "It keeps the file handle open while the stream is consumed lazily.");
        qa("What is the Decorator pattern in java.io?",
                "new BufferedReader(new InputStreamReader(new FileInputStream(f))) - each wrapper adds behaviour.");
    }
}
