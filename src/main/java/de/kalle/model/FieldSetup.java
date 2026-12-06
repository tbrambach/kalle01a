package de.kalle.model;

/** Baut das Spielfeld auf, mit dem das Programm startet. */
public final class FieldSetup {

  private static final double FIELD_WIDTH = 120;
  private static final double FIELD_HEIGHT = 60;

  private FieldSetup() {}

  /** Erzeugt das Startspielfeld mit dem Roboter in der Mitte und einem Ball. */
  public static GameField createInitialField(Physics physics) {
    GameField field = new GameField(FIELD_WIDTH, FIELD_HEIGHT, physics);
    field.addAtFreeSpot(new RobotBody());
    // Ball vor dem rechten Tor, aus Sicht des Tors leicht nach links (oben) versetzt.
    field.add(new Ball(108, 26));
    return field;
  }
}
