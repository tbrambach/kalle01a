# KALL-E – Roboter-Simulation

Ein kleiner Roboter steht in der Mitte eines Fußballfelds. Ihr programmiert ihn so, dass er den Ball
ins Tor stupst. Eure Aufgaben stehen in zwei Dateien:

- `src/main/java/de/kalle/Roboter.java` – hier schreibt ihr die Methoden des Roboters.
- `src/main/java/de/kalle/Main.java` – hier baut ihr den Ablauf in `programm(...)`.

Alles andere (Spielfeld, Physik, Anzeige) gehört zur Simulation und muss nicht angefasst werden.

Starten: `./run.sh` (braucht ein JDK 17 oder neuer) oder `Main` in IntelliJ ausführen.

## Klassendiagramm der Steuerung

Mit ★ sind die Befehle der `Robotersteuerung` markiert, die ihr in euren Methoden aufruft.

```mermaid
classDiagram
    direction LR

    class Roboter {
    }

    class Robotersteuerung {
        <<interface>>
        ★ +fahre(geschwindigkeit double, strecke double) void
        ★ +drehe(richtung Direction, grad double) void
        ★ +scan() ScanErgebnis
        ★ +stopp() void
    }

    Roboter --> Robotersteuerung : steuert über

    classDef aufgabe fill:#ffe08a,stroke:#b8860b,stroke-width:2px
    class Roboter:::aufgabe
    class Robotersteuerung:::aufgabe
```

## Was ihr schreiben müsst

| Methode in `Roboter` | Aufgabe | Benutzt |
|---|---|---|
| `fahre(double strecke)` | Strecke in cm geradeaus fahren, negativ = rückwärts | `steuerung.fahre(geschwindigkeit, strecke)` |
| `drehe(double grad)` | Auf der Stelle drehen, positiv = rechts, negativ = links | `steuerung.drehe(richtung, grad)` |
| `scan()` | Spielfeld scannen und das Ergebnis zurückgeben | `steuerung.scan()` |

Jeder Befehl der Steuerung kehrt erst zurück, wenn der Roboter fertig ist.

## Spielfeld und Maße

- Alle Längen sind in cm. Das Spielfeld ist 120 × 60 cm groß; der Ursprung (0, 0) liegt links oben.
- Die y-Achse zeigt nach unten. 0 Grad bedeutet nach rechts, positive Winkel drehen im Uhrzeigersinn.
- Die Tore liegen mittig an den kurzen Seiten. Sobald der Ball komplett hinter der Torlinie ist,
  erscheint „TOR!“ und die Simulation endet.
- Der Roboter bleibt stehen, wenn er an eine Wand stößt. Beim Ball fährt er weiter.
- Die Werte aus `scan()` sind im Moment exakt. Später können sie ungenau sein.
