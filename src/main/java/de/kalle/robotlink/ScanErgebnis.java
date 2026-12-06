package de.kalle.robotlink;

/**
 * Das Ergebnis eines Scans: wo der Roboter und der Ball auf dem Spielfeld sind (Koordinaten in
 * cm, Ursprung links oben).
 *
 * <p>Im Moment sind die Werte exakt. Später können sie ungenau sein; deshalb solltet ihr sie als
 * Schätzung behandeln.
 */
public final class ScanErgebnis {

  private final double roboterX;
  private final double roboterY;
  private final double blickrichtung;
  private final boolean ballGefunden;
  private final double ballX;
  private final double ballY;

  /** Erzeugt ein Ergebnis; ballGefunden ist false, wenn kein Ball erkannt wurde. */
  public ScanErgebnis(double roboterX, double roboterY, double blickrichtung,
      boolean ballGefunden, double ballX, double ballY) {
    this.roboterX = roboterX;
    this.roboterY = roboterY;
    this.blickrichtung = blickrichtung;
    this.ballGefunden = ballGefunden;
    this.ballX = ballX;
    this.ballY = ballY;
  }

  public double getRoboterX() {
    return roboterX;
  }

  public double getRoboterY() {
    return roboterY;
  }

  /** Blickrichtung des Roboters in Grad (0 = nach rechts, positive Winkel im Uhrzeigersinn). */
  public double getBlickrichtung() {
    return blickrichtung;
  }

  /** Gibt an, ob der Scan einen Ball erkannt hat. */
  public boolean istBallGefunden() {
    return ballGefunden;
  }

  public double getBallX() {
    return ballX;
  }

  public double getBallY() {
    return ballY;
  }

  /** Entfernung vom Roboter zum Ball in cm. */
  public double getBallEntfernung() {
    pruefeBall();
    return Math.hypot(ballX - roboterX, ballY - roboterY);
  }

  /**
   * Richtung zum Ball relativ zur Blickrichtung des Roboters, zwischen -180 und 180 Grad.
   * Positive Werte liegen rechts vom Roboter; so viel müsste er sich drehen, um zum Ball zu
   * schauen.
   */
  public double getBallRichtung() {
    pruefeBall();
    double absolut = Math.toDegrees(Math.atan2(ballY - roboterY, ballX - roboterX));
    double relativ = (absolut - blickrichtung) % 360;
    if (relativ > 180) {
      relativ -= 360;
    }
    if (relativ < -180) {
      relativ += 360;
    }
    return relativ;
  }

  private void pruefeBall() {
    if (!ballGefunden) {
      throw new IllegalStateException("Der Scan hat keinen Ball gefunden.");
    }
  }
}
