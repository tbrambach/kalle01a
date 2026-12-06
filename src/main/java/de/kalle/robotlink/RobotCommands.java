package de.kalle.robotlink;

/**
 * Der Befehlssatz des Roboters.
 *
 * <p>Alle Befehle kommen in eine Warteschlange und werden nacheinander ausgeführt; ein Aufruf
 * kehrt sofort zurück. Ob der Roboter noch arbeitet, zeigt {@link RobotSensors#isBusy()}.
 *
 * <p>Sowohl der digitale Zwilling als auch später der echte Roboter setzen dieses
 * Interface um. Dadurch lässt sich jedes Programm ohne Änderung an beiden Enden testen.
 */
public interface RobotCommands {

  /**
   * Dreht den Roboter auf der Stelle.
   *
   * @param direction Drehrichtung
   * @param degrees Drehwinkel in Grad (größer als 0)
   */
  void turn(Direction direction, double degrees);

  /**
   * Fährt geradeaus.
   *
   * @param velocity Geschwindigkeit in cm/s; negative Werte bedeuten rückwärts
   * @param distance Strecke in cm (größer als 0)
   */
  void move(double velocity, double distance);

  /**
   * Dreht sich einmal um 360 Grad und scannt dabei das Spielfeld. Das Ergebnis liefert
   * {@link RobotSensors#getLastScan()}.
   */
  void scan();

  /** Bricht den laufenden Befehl ab, verwirft die Warteschlange und hält den Roboter an. */
  void stop();
}
