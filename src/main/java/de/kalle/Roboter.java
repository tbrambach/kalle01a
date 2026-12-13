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

  private Robotersteuerung steuerung;
  private double geschwindigkeit = 10;

  /** Erzeugt den Roboter mit seiner Steuerung; das Spielfeld setzt ihn in die Mitte. */
  public Roboter(Robotersteuerung steuerung) {
    this.steuerung = steuerung;
  }

  public void fahre(double strecke) {
    this.steuerung.fahre(geschwindigkeit, strecke);
  }

  public void drehe(double grad) {
    Direction richtung;
    
    if (grad < 0) {
      richtung = Direction.RIGHT;
      grad = -grad;
    }
    else {
      richtung = Direction.LEFT;
    }
    if (grad > 180) {
      grad = 180.;
    }

    steuerung.drehe(richtung, grad);
  }

  public void test1() {
    this.fahre(20.);
    this.drehe(-90.);
    this.drehe(90.);
    this.drehe(270.);
    this.drehe(-270.);
    this.drehe(180.);
    this.fahre(20.);
    this.drehe(180.);
  }

  public void kreis(double radius) {
    this.fahre(radius);
    this.drehe(90.);
        
    int schritte = 360;
    double delta_winkel = 360 / schritte;
    double winkel = 0 / schritte;
    double schrittweite = radius * 2 * 3.1415 / schritte;
    
    while (winkel < 360) {
      this.fahre(schrittweite);
      this.drehe(delta_winkel);
      winkel = winkel + delta_winkel;
    }
    this.drehe(90);
    this.fahre(radius);
    this.drehe(180);
  }

  public void quadrat(double breite) {
    this.fahre(breite/2);
    this.drehe(90);
    this.fahre(breite/2);
    for (int i = 0; i < 3; i++) {
      this.drehe(90);
      this.fahre(breite);
    }
    this.drehe(90);
    this.fahre(breite/2);
    this.drehe(90);
    this.fahre(breite/2);
    this.drehe(180);
  }

  public void torschuss() {
    this.drehe(20);
    this.fahre(30);
    this.drehe(-40);
    this.fahre(20);
  }

  
}
