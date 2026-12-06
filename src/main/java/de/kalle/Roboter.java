package de.kalle;

import de.kalle.robotlink.Direction;
import de.kalle.robotlink.Robotersteuerung;
import de.kalle.robotlink.ScanErgebnis;

/**
 * Euer Roboter! Beim Programmstart steht er in der Mitte des Spielfelds.
 *
 * <p>AUFGABE: Schreibt die Methoden {@code fahre}, {@code drehe} und {@code scan} selbst. Dafür
 * habt ihr die {@code steuerung}. Sie kann:
 *
 * <ul>
 *   <li>{@code steuerung.fahre(geschwindigkeit, strecke)}: die Strecke in cm fahren; die
 *       Geschwindigkeit ist in cm/s, negativ heißt rückwärts
 *   <li>{@code steuerung.drehe(richtung, grad)}: auf der Stelle drehen; die Richtung ist
 *       {@code Direction.RIGHT} oder {@code Direction.LEFT}, der Winkel ist größer als 0
 *   <li>{@code steuerung.scan()}: dreht sich einmal um 360 Grad und liefert ein
 *       {@link ScanErgebnis} mit den Positionen von Roboter und Ball
 *   <li>{@code steuerung.stopp()}: anhalten
 * </ul>
 *
 * <p>Jeder Befehl kehrt erst zurück, wenn der Roboter damit fertig ist.
 */
public class Roboter {

  private final Robotersteuerung steuerung;

  /** Erzeugt den Roboter mit seiner Steuerung; das Spielfeld setzt ihn in die Mitte. */
  public Roboter(Robotersteuerung steuerung) {
    this.steuerung = steuerung;
  }

  // AUFGABE 1: public void fahre(double strecke)
  //   Fährt die Strecke in cm geradeaus. Negative Werte bedeuten rückwärts.

  // AUFGABE 2: public void drehe(double grad)
  //   Dreht den Roboter auf der Stelle. Positive Winkel nach rechts, negative nach links.

  // AUFGABE 3: public ScanErgebnis scan()
  //   Scannt das Spielfeld und gibt das Ergebnis zurück.
}
