package de.kalle.model;

/**
 * Abstrakte Mutterklasse aller Dinge, die auf dem Spielfeld liegen können.
 *
 * <p>Ein GameObject beschreibt nur, <b>was es ist</b>: ein Kreis mit Mittelpunkt (x, y), Radius
 * und Ausrichtung sowie einigen physikalischen Eigenschaften (Masse, Elastizität, Reibung). Es
 * handelt nicht selbst. Wie es sich bewegt und stößt, rechnet die Physik des Spielfelds.
 *
 * <p>Alle Längen sind in cm angegeben. Die y-Achse zeigt nach unten; eine Ausrichtung von 0 Grad
 * zeigt nach rechts, positive Winkel drehen im Uhrzeigersinn.
 */
public abstract class GameObject {

  private static int nextId = 1;

  private final int id;
  private double x;
  private double y;
  private double radius;
  private double orientationDegrees;

  /**
   * Erzeugt ein GameObject.
   *
   * @param x x-Position des Mittelpunkts in cm
   * @param y y-Position des Mittelpunkts in cm
   * @param radius Radius in cm (größer als 0)
   */
  protected GameObject(double x, double y, double radius) {
    this.id = nextId++;
    this.x = x;
    this.y = y;
    setRadius(radius);
  }

  /** Name der Objektart, zum Beispiel "Ball". */
  public abstract String getTypeName();

  /** Masse; bestimmt, wie stark das Objekt bei Stößen beschleunigt wird. */
  public abstract double getMass();

  /** Gibt an, ob das Objekt verschoben werden kann (false: steht fest wie ein Pfosten). */
  public boolean isMovable() {
    return true;
  }

  /** Elastizität bei Stößen: 0 = kein Abprallen, 1 = voll elastisch. */
  public double getBounciness() {
    return 0;
  }

  /** Reibung: Anteil der Geschwindigkeit, der pro Sekunde verloren geht (0 = keine Reibung). */
  public double getFriction() {
    return 0;
  }

  /** Prüft, ob sich die Kreise zweier Objekte überlappen. */
  public boolean overlaps(GameObject other) {
    double distance = Math.hypot(other.x - x, other.y - y);
    return distance < radius + other.radius;
  }

  /** Prüft, ob der Punkt (pointX, pointY) im Kreis dieses Objekts liegt. */
  public boolean contains(double pointX, double pointY) {
    return Math.hypot(pointX - x, pointY - y) <= radius;
  }

  /** Eindeutige Nummer des Objekts. */
  public int getId() {
    return id;
  }

  /** Name für Listen, zum Beispiel "Ball 3". */
  public String getDisplayName() {
    return getTypeName() + " " + id;
  }

  public double getX() {
    return x;
  }

  public void setX(double x) {
    this.x = x;
  }

  public double getY() {
    return y;
  }

  public void setY(double y) {
    this.y = y;
  }

  public double getRadius() {
    return radius;
  }

  /** Setzt den Radius. */
  public void setRadius(double radius) {
    if (radius <= 0) {
      throw new IllegalArgumentException("Der Radius muss größer als 0 sein.");
    }
    this.radius = radius;
  }

  public double getOrientationDegrees() {
    return orientationDegrees;
  }

  /** Setzt die Ausrichtung; der Wert wird auf den Bereich 0 bis 360 Grad umgerechnet. */
  public void setOrientationDegrees(double degrees) {
    this.orientationDegrees = ((degrees % 360) + 360) % 360;
  }
}
