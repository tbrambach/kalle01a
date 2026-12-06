package de.kalle.robotlink;

/**
 * Die Steuerung für jede {@link RobotHardware}: reiht Befehle ein und wartet, bis sie fertig sind.
 * Der Zwilling und der echte Roboter unterscheiden sich nur in der Hardware, die hier übergeben
 * wird.
 */
public class HardwareSteuerung implements Robotersteuerung {

  private final RobotHardware hardware;

  /**
   * Erzeugt die Steuerung.
   *
   * @param hardware die Hardware, die die Befehle ausführt
   */
  public HardwareSteuerung(RobotHardware hardware) {
    this.hardware = hardware;
  }

  @Override
  public void drehe(Direction richtung, double grad) {
    SwingHilfe.imSwingThread(() -> hardware.turn(richtung, grad));
    warteBisFertig();
  }

  @Override
  public void fahre(double geschwindigkeit, double strecke) {
    SwingHilfe.imSwingThread(() -> hardware.move(geschwindigkeit, strecke));
    warteBisFertig();
  }

  @Override
  public ScanErgebnis scan() {
    SwingHilfe.imSwingThread(() -> hardware.scan());
    warteBisFertig();
    ScanErgebnis[] ergebnis = new ScanErgebnis[1];
    SwingHilfe.imSwingThread(() -> ergebnis[0] = hardware.getLastScan());
    return ergebnis[0];
  }

  @Override
  public void stopp() {
    SwingHilfe.imSwingThread(() -> hardware.stop());
  }

  private void warteBisFertig() {
    SwingHilfe.warteBisFertig(() -> hardware.isBusy());
  }
}
