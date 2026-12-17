#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/ru/edu/pr11/*.java
java -cp out ru.edu.pr11.SelfCheck "$@"
