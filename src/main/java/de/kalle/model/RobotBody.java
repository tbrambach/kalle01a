package de.kalle.model;

import de.kalle.robotlink.Direction;
import de.kalle.robotlink.HardwareSteuerung;
import de.kalle.robotlink.RobotHardware;
import de.kalle.robotlink.Robotersteuerung;
import de.kalle.robotlink.ScanErgebnis;

/**
 * Der digitale Zwilling des zweirädrigen Roboters.
 *
 * <p>Der Roboter bietet Fähigkeiten an (drehen, fahren, scannen), entscheidet aber nicht, wann er
 * sie nutzt. Er prüft, ob ein Befehl sinnvoll ist, und reicht ihn an seine Hardware weiter. Im
 * Zwilling ist diese Hardware eine Simulation, die das Spielfeld beim Hinzufügen anschließt.
 *
 * <p>Der Roboter kennt seine Position auf dem Spielfeld nicht und liest weder x noch y. Seine
 * Umgebung nimmt er nur über Sensoren wahr.
 */
public class RobotBody extends GameObject implements RobotHardware {

  private static final double RADIUS = 7.5;
  private static final double MASS = 5;

  private RobotHardware hardware;
  private Robotersteuerung steuerung;

  /** Erzeugt einen Roboter bei (0, 0). */
  public RobotBody() {
    this(0, 0);
  }

  /** Erzeugt einen Roboter an der Position (x, y) in cm. */
  public RobotBody(double x, double y) {
    super(x, y, RADIUS);
  }

  /**
   * Die Steuerung dieses Roboters: einfache Befehle, die erst zurückkehren, wenn sie ausgeführt
   * sind. Damit steuert das Roboterprogramm diesen Körper.
   */
  public Robotersteuerung getSteuerung() {
    if (steuerung == null) {
      steuerung = new HardwareSteuerung(this);
    }
    return steuerung;
  }

  /** Schließt die Hardware an; wird vom Spielfeld aufgerufen, nicht von Programmen. */
  public void attachHardware(RobotHardware hardware) {
    this.hardware = hardware;
  }

  @Override
  public void turn(Direction direction, double degrees) {
    if (degrees <= 0) {
      throw new IllegalArgumentException("Der Drehwinkel muss größer als 0 sein.");
    }
    connectedHardware().turn(direction, degrees);
  }

  @Override
  public void move(double velocity, double distance) {
    if (distance <= 0) {
      throw new IllegalArgumentException("Die Strecke muss größer als 0 sein.");
    }
    if (velocity == 0) {
      throw new IllegalArgumentException("Die Geschwindigkeit darf nicht 0 sein.");
    }
    connectedHardware().move(velocity, distance);
  }

  @Override
  public void scan() {
    connectedHardware().scan();
  }

  @Override
  public void stop() {
    connectedHardware().stop();
  }

  @Override
  public ScanErgebnis getLastScan() {
    return hardware == null ? null : hardware.getLastScan();
  }

  @Override
  public boolean isBusy() {
    return hardware != null && hardware.isBusy();
  }

  @Override
  public String getTypeName() {
    return "Roboter";
  }

  @Override
  public double getMass() {
    return MASS;
  }

  private RobotHardware connectedHardware() {
    if (hardware == null) {
      throw new IllegalStateException("Der Roboter liegt noch nicht auf einem Spielfeld.");
    }
    return hardware;
  }
}
