package de.kalle.simulation;

/** Ein einzelner Befehl in der Warteschlange der simulierten Hardware. */
interface MotionStep {

  /** Führt den Befehl für die angegebene Zeit (in Sekunden) weiter aus. */
  void advance(double seconds);

  /** Gibt an, ob der Befehl vollständig ausgeführt ist. */
  boolean isFinished();
}
