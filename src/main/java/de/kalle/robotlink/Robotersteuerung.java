package de.kalle.robotlink;

/**
 * Die Befehle der Roboter-Hardware – egal ob digitaler Zwilling oder echter Roboter.
 *
 * <p>Alle Methoden kehren erst zurück, wenn der Befehl ausgeführt ist.
 */
public interface Robotersteuerung {

  /** Dreht den Roboter auf der Stelle um den Winkel in Grad (größer als 0). */
  void drehe(Direction richtung, double grad);

  /**
   * Fährt geradeaus.
   *
   * @param geschwindigkeit in cm/s; negative Werte bedeuten rückwärts
   * @param strecke in cm (größer als 0)
   */
  void fahre(double geschwindigkeit, double strecke);

  /** Der Roboter dreht sich einmal um 360 Grad und meldet, wo er und der Ball sind. */
  ScanErgebnis scan();

  /** Hält den Roboter an. */
  void stopp();
}
