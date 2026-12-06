package de.kalle.model;

/**
 * Ein Ball. Er ist "dumm": Er hat keine eigenen Fähigkeiten, sondern reagiert nur auf Stöße. Dass
 * er rollt, abprallt und langsam zur Ruhe kommt, folgt aus seinen Eigenschaften.
 */
public class Ball extends GameObject {

  private static final double DEFAULT_RADIUS = 3.5;
  private static final double MASS = 0.4;
  private static final double BOUNCINESS = 0.8;
  private static final double FRICTION = 0.225;

  /** Erzeugt einen Ball bei (0, 0); das Bedienfeld setzt ihn anschließend auf einen freien Platz. */
  public Ball() {
    this(0, 0);
  }

  /** Erzeugt einen Ball an der Position (x, y) in cm. */
  public Ball(double x, double y) {
    super(x, y, DEFAULT_RADIUS);
  }

  @Override
  public String getTypeName() {
    return "Ball";
  }

  @Override
  public double getMass() {
    return MASS;
  }

  @Override
  public double getBounciness() {
    return BOUNCINESS;
  }

  @Override
  public double getFriction() {
    return FRICTION;
  }
}
