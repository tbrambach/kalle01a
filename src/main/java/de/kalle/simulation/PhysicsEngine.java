package de.kalle.simulation;

import de.kalle.model.Ball;
import de.kalle.model.GameField;
import de.kalle.model.GameObject;
import de.kalle.model.Wall;
import de.kalle.model.Physics;
import de.kalle.model.RobotBody;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Die Physik-Ebene des Spielfelds: bewegt die Objekte und prüft Kollisionen mit dem Spielfeldrand
 * und untereinander.
 *
 * <p>Ablauf eines Zeitschritts: (1) die Hardware des Roboters arbeitet ihre Befehle ab, die übrigen
 * Objekte verlieren durch Reibung Geschwindigkeit, (2) alle beweglichen Objekte rücken ein Stück
 * weiter, (3) Kollisionen mit dem Rand, (4) Kollisionen zwischen Objekten.
 */
public class PhysicsEngine implements Physics {

  /** Jeder Zeitschritt wird in so viele Teilschritte zerlegt, damit nichts durch Wände "tunnelt". */
  private static final int SUB_STEPS = 4;
  /** Unterhalb dieser Geschwindigkeit (cm/s) bleibt ein Objekt mit Reibung liegen. */
  private static final double MIN_SPEED = 1;

  private final Map<GameObject, Body> bodies = new HashMap<>();
  private final Map<GameObject, SimulatedRobotHardware> hardware = new HashMap<>();
  private GameField field;

  @Override
  public void attach(GameField field) {
    this.field = field;
  }

  @Override
  public void objectAdded(GameObject object) {
    Body body = new Body();
    bodies.put(object, body);
    if (object instanceof RobotBody) {
      SimulatedRobotHardware robotHardware =
          new SimulatedRobotHardware((RobotBody) object, body, field);
      hardware.put(object, robotHardware);
      ((RobotBody) object).attachHardware(robotHardware);
    }
  }

  @Override
  public void objectRemoved(GameObject object) {
    bodies.remove(object);
    hardware.remove(object);
    if (object instanceof RobotBody) {
      ((RobotBody) object).attachHardware(null);
    }
  }

  @Override
  public void step(double seconds) {
    double subStepSeconds = seconds / SUB_STEPS;
    for (int i = 0; i < SUB_STEPS; i++) {
      simulateSubStep(subStepSeconds);
    }
  }

  private void simulateSubStep(double seconds) {
    List<GameObject> objects = field.getObjects();
    for (GameObject object : objects) {
      SimulatedRobotHardware robotHardware = hardware.get(object);
      if (robotHardware != null) {
        robotHardware.update(seconds);
      } else {
        applyFriction(object, seconds);
      }
    }
    for (GameObject object : objects) {
      move(object, seconds);
    }
    for (GameObject object : objects) {
      handleWallCollision(object);
    }
    for (int first = 0; first < objects.size(); first++) {
      for (int second = first + 1; second < objects.size(); second++) {
        handleObjectCollision(objects.get(first), objects.get(second));
      }
    }
  }

  private void applyFriction(GameObject object, double seconds) {
    if (object.getFriction() == 0) {
      return;
    }
    Body body = bodies.get(object);
    double speed = Math.hypot(body.getVelocityX(), body.getVelocityY());
    if (speed < MIN_SPEED) {
      body.setVelocity(0, 0);
      return;
    }
    double factor = Math.max(0, 1 - object.getFriction() * seconds);
    body.setVelocity(body.getVelocityX() * factor, body.getVelocityY() * factor);
  }

  private void move(GameObject object, double seconds) {
    if (!object.isMovable()) {
      return;
    }
    Body body = bodies.get(object);
    object.setX(object.getX() + body.getVelocityX() * seconds);
    object.setY(object.getY() + body.getVelocityY() * seconds);
  }

  private void handleWallCollision(GameObject object) {
    Body body = bodies.get(object);
    double radius = object.getRadius();
    boolean hit = false;
    for (Wall wall : field.getWalls()) {
      // Nächster Punkt der Wand zum Mittelpunkt des Objekts.
      double wx = wall.x2() - wall.x1();
      double wy = wall.y2() - wall.y1();
      double t = ((object.getX() - wall.x1()) * wx + (object.getY() - wall.y1()) * wy)
          / (wx * wx + wy * wy);
      t = Math.max(0, Math.min(1, t));
      double dx = object.getX() - (wall.x1() + t * wx);
      double dy = object.getY() - (wall.y1() + t * wy);
      double distance = Math.hypot(dx, dy);
      if (distance >= radius || distance == 0) {
        continue;
      }
      double normalX = dx / distance;
      double normalY = dy / distance;
      object.setX(object.getX() + normalX * (radius - distance));
      object.setY(object.getY() + normalY * (radius - distance));
      double normalSpeed = body.getVelocityX() * normalX + body.getVelocityY() * normalY;
      if (normalSpeed < 0) {
        double factor = (1 + object.getBounciness()) * normalSpeed;
        body.setVelocity(body.getVelocityX() - factor * normalX,
            body.getVelocityY() - factor * normalY);
      }
      hit = true;
    }
    if (hit) {
      notifyContact(object);
    }
  }

  private void handleObjectCollision(GameObject a, GameObject b) {
    if (!a.overlaps(b)) {
      return;
    }
    double inverseMassA = inverseMass(a);
    double inverseMassB = inverseMass(b);
    double inverseMassSum = inverseMassA + inverseMassB;
    if (inverseMassSum == 0) {
      return;
    }
    Body bodyA = bodies.get(a);
    Body bodyB = bodies.get(b);

    // Normale: Einheitsvektor von a nach b.
    double dx = b.getX() - a.getX();
    double dy = b.getY() - a.getY();
    double distance = Math.hypot(dx, dy);
    if (distance == 0) {
      dx = 1;
      dy = 0;
      distance = 1;
    }
    double normalX = dx / distance;
    double normalY = dy / distance;

    // Überlappung auflösen: Bewegliche Objekte weichen im Verhältnis ihrer Masse aus.
    double overlap = a.getRadius() + b.getRadius() - distance;
    a.setX(a.getX() - normalX * overlap * inverseMassA / inverseMassSum);
    a.setY(a.getY() - normalY * overlap * inverseMassA / inverseMassSum);
    b.setX(b.getX() + normalX * overlap * inverseMassB / inverseMassSum);
    b.setY(b.getY() + normalY * overlap * inverseMassB / inverseMassSum);

    // Stoß: Impuls nur austauschen, wenn sich die Objekte aufeinander zu bewegen.
    double approachSpeed = (bodyB.getVelocityX() - bodyA.getVelocityX()) * normalX
        + (bodyB.getVelocityY() - bodyA.getVelocityY()) * normalY;
    if (approachSpeed < 0) {
      double bounce = Math.min(a.getBounciness(), b.getBounciness());
      double impulse = -(1 + bounce) * approachSpeed / inverseMassSum;
      bodyA.setVelocity(bodyA.getVelocityX() - impulse * inverseMassA * normalX,
          bodyA.getVelocityY() - impulse * inverseMassA * normalY);
      bodyB.setVelocity(bodyB.getVelocityX() + impulse * inverseMassB * normalX,
          bodyB.getVelocityY() + impulse * inverseMassB * normalY);
    }

    // Ein Roboter fährt beim Ball einfach weiter; an allem anderen bleibt er stehen.
    if (!(b instanceof Ball)) {
      notifyContact(a);
    }
    if (!(a instanceof Ball)) {
      notifyContact(b);
    }
  }

  /** Kehrwert der Masse; 0 bedeutet "unendlich schwer", das Objekt bewegt sich nicht. */
  private double inverseMass(GameObject object) {
    return object.isMovable() ? 1 / object.getMass() : 0;
  }

  /** Ein Roboter, der irgendwo anstößt, bricht seine Befehle ab. */
  private void notifyContact(GameObject object) {
    SimulatedRobotHardware robotHardware = hardware.get(object);
    if (robotHardware != null) {
      robotHardware.onContact();
    }
  }
}
