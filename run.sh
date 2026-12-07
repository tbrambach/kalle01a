#!/bin/sh
# Startet die Simulation ohne IntelliJ (benötigt ein JDK 9 oder neuer, erzeugt Java-8-Klassen).
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac --release 8 -encoding UTF-8 -d out $(find src/main/java -name '*.java') && java -cp out de.kalle.Main
