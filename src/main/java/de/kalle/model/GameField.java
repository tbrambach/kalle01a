package de.kalle.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Das Spielfeld: enthält eine endliche Zahl von GameObjects und kennt den Roboter.
 *
 * <p>Die Physik-Ebene ist Teil des Spielfelds. Der Ursprung (0, 0) liegt in der linken oberen Ecke;
 * alle Längen sind in cm. Das Spielfeld hat eine Bande, nur an den beiden Toren ist ein Loch.
 */
public class GameField {

  /** Höchstzahl der Objekte (einschließlich Roboter) auf dem Spielfeld. */
  public static final int MAX_OBJECTS = 20;

  private static final int FREE_SPOT_ATTEMPTS = 200;
  private static final double GOAL_WIDTH_RATIO = 0.4;

  /** Tiefe des Tors hinter der Torlinie in cm. */
  public static final double GOAL_DEPTH = 8;

  private final double width;
  private final double height;
  private final List<GameObject> objects = new ArrayList<>();
  private final Physics physics;
  private final Random random = new Random();
  private final List<RobotBody> robots = new ArrayList<>();
  private final List<Wall> walls = new ArrayList<>();

  /**
   * Erzeugt ein leeres Spielfeld.
   *
   * @param width Breite in cm
   * @param height Höhe in cm
   * @param physics die Physik-Ebene dieses Spielfelds
   */
  public GameField(double width, double height, Physics physics) {
    this.width = width;
    this.height = height;
    this.physics = physics;
    buildWalls();
    physics.attach(this);
  }

  /**
   * Legt ein Objekt auf das Spielfeld.
   *
   * @return true, wenn das Objekt hinzugefügt wurde; false, wenn es nicht passt (Spielfeld voll,
   *     Objekt schon vorhanden, außerhalb des Felds oder überlappend)
   */
  public boolean add(GameObject object) {
    if (!isAllowed(object) || !canPlace(object)) {
      return false;
    }
    objects.add(object);
    if (object instanceof RobotBody) {
      robots.add((RobotBody) object);
    }
    physics.objectAdded(object);
    return true;
  }

  /**
   * Legt ein Objekt auf einen freien Platz (zuerst die Mitte, dann zufällige Plätze).
   *
   * @return true, wenn ein freier Platz gefunden wurde
   */
  public boolean addAtFreeSpot(GameObject object) {
    if (!isAllowed(object)) {
      return false;
    }
    object.setX(width / 2);
    object.setY(height / 2);
    for (int attempt = 0; attempt < FREE_SPOT_ATTEMPTS; attempt++) {
      if (add(object)) {
        return true;
      }
      double margin = object.getRadius();
      object.setX(margin + random.nextDouble() * (width - 2 * margin));
      object.setY(margin + random.nextDouble() * (height - 2 * margin));
    }
    return false;
  }

  /** Nimmt ein Objekt vom Spielfeld. */
  public void remove(GameObject object) {
    if (objects.remove(object)) {
      physics.objectRemoved(object);
    }
    robots.remove(object);
  }

  /** Prüft, ob das Objekt vollständig im Spielfeld liegt und kein anderes Objekt überlappt. */
  public boolean canPlace(GameObject candidate) {
    double radius = candidate.getRadius();
    boolean inside = candidate.getX() - radius >= 0 && candidate.getX() + radius <= width
        && candidate.getY() - radius >= 0 && candidate.getY() + radius <= height;
    if (!inside) {
      return false;
    }
    for (GameObject other : objects) {
      if (other != candidate && other.overlaps(candidate)) {
        return false;
      }
    }
    return true;
  }

  /** Liefert das oberste Objekt an der Stelle (x, y) oder null, wenn dort keines liegt. */
  public GameObject findObjectAt(double x, double y) {
    for (int i = objects.size() - 1; i >= 0; i--) {
      if (objects.get(i).contains(x, y)) {
        return objects.get(i);
      }
    }
    return null;
  }

  /** Lässt die Zeit voranschreiten; die Physik bewegt die Objekte und prüft Kollisionen. */
  public void update(double seconds) {
    physics.step(seconds);
  }

  public boolean isFull() {
    return objects.size() >= MAX_OBJECTS;
  }

  /** Der Ball auf dem Spielfeld oder null, wenn keiner da ist. */
  public Ball getBall() {
    for (GameObject object : objects) {
      if (object instanceof Ball) {
        return (Ball) object;
      }
    }
    return null;
  }

  /** Nur lesbare Sicht auf alle Roboter auf dem Spielfeld, in der Reihenfolge des Hinzufügens. */
  public List<RobotBody> getRobots() {
    return Collections.unmodifiableList(robots);
  }

  /** Nur lesbare Sicht auf alle Objekte. */
  public List<GameObject> getObjects() {
    return Collections.unmodifiableList(objects);
  }

  /** Alle Wände: Bande mit Lücken an den Toren, dazu Pfosten, Rückwand und Seitennetz je Tor. */
  public List<Wall> getWalls() {
    return Collections.unmodifiableList(walls);
  }

  /**
   * Prüft, ob ein Ball komplett hinter einer Torlinie liegt, also ein Tor gefallen ist.
   *
   * @return true, wenn ein Tor gefallen ist
   */
  public boolean isGoalScored() {
    for (GameObject object : objects) {
      if (object instanceof Ball) {
        double x = object.getX();
        double radius = object.getRadius();
        if (x + radius < 0 || x - radius > width) {
          return true;
        }
      }
    }
    return false;
  }

  private void buildWalls() {
    double goalTop = (height - getGoalWidth()) / 2;
    double goalBottom = (height + getGoalWidth()) / 2;
    walls.add(new Wall(0, 0, width, 0));
    walls.add(new Wall(0, height, width, height));
    for (boolean left : new boolean[] {true, false}) {
      double line = left ? 0 : width;
      double back = left ? -GOAL_DEPTH : width + GOAL_DEPTH;
      walls.add(new Wall(line, 0, line, goalTop));
      walls.add(new Wall(line, goalBottom, line, height));
      walls.add(new Wall(line, goalTop, back, goalTop));
      walls.add(new Wall(line, goalBottom, back, goalBottom));
      walls.add(new Wall(back, goalTop, back, goalBottom));
    }
  }

  /** Breite der Toröffnung in der Bande (cm); die Tore liegen mittig an den kurzen Seiten. */
  public double getGoalWidth() {
    return height * GOAL_WIDTH_RATIO;
  }

  public double getWidth() {
    return width;
  }

  public double getHeight() {
    return height;
  }

  private boolean isAllowed(GameObject object) {
    return object != null && !objects.contains(object) && !isFull();
  }
}
