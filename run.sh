#!/bin/sh
# Startet die Simulation ohne IntelliJ (benötigt ein JDK 11 oder neuer).
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac --release 11 -encoding UTF-8 -d out $(find src/main/java -name '*.java') && java -cp out de.kalle.Main
