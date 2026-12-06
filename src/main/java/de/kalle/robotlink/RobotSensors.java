package de.kalle.robotlink;

/** Was der Roboter über sich und seine Umgebung melden kann. */
public interface RobotSensors {

  /** Das Ergebnis des letzten vollständigen Scans oder null, wenn es noch keinen gibt. */
  ScanErgebnis getLastScan();

  /** Gibt an, ob der Roboter noch einen Befehl ausführt oder weitere in der Warteschlange hat. */
  boolean isBusy();
}
