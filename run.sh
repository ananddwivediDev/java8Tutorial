#!/usr/bin/env bash
# Compile and run the Java Interview Tutorial as a Java module (needs JDK 17+).
# Usage:  ./run.sh               -> interactive menu
#         ./run.sh java8         -> run one topic
#         ./run.sh StreamBasics  -> run one class
#         ./run.sh all           -> run everything
set -e
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java --module-path out --module com.interview/com.interview.Main "$@"
