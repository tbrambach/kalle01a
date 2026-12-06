package de.kalle.simulation;

import de.kalle.model.GameField;
import de.kalle.model.RobotBody;
import de.kalle.robotlink.Direction;
import de.kalle.robotlink.RobotHardware;
import de.kalle.robotlink.ScanErgebnis;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Die simulierte Hardware des digitalen Zwillings: nimmt Befehle in eine Warteschlange auf und
 * führt sie Zeitschritt für Zeitschritt nacheinander aus.
 *
 * <p>Stößt der Roboter irgendwo an, bricht er den laufenden Befehl ab und verwirft die
 * Warteschlange.
 */
class SimulatedRobotHardware implements RobotHardware {

  private static final double MAX_SPEED = 30;
  private static final double TURN_SPEED_DEGREES_PER_SECOND = 90;

  private final RobotBody robot;
  private final Body body;
  private final GameField field;
  private final Deque<MotionStep> queue = new ArrayDeque<>();
  private MotionStep current;
  private ScanErgebnis lastScan;

  SimulatedRobotHardware(RobotBody robot, Body body, GameField field) {
    this.robot = robot;
    this.body = body;
    this.field = field;
  }

  @Override
  public void turn(Direction direction, double degrees) {
    double sign = direction == Direction.RIGHT ? 1 : -1;
    queue.add(new TurnStep(robot, body, sign, degrees, TURN_SPEED_DEGREES_PER_SECOND));
  }

  @Override
  public void move(double velocity, double distance) {
    double speed = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, velocity));
    queue.add(new DriveStep(robot, body, speed, distance));
  }

  @Override
  public void scan() {
    queue.add(new ScanStep(robot, body, field, TURN_SPEED_DEGREES_PER_SECOND,
        result -> lastScan = result));
  }

  @Override
  public void stop() {
    queue.clear();
    current = null;
    body.setVelocity(0, 0);
  }

  @Override
  public ScanErgebnis getLastScan() {
    return lastScan;
  }

  @Override
  public boolean isBusy() {
    return current != null || !queue.isEmpty();
  }

  /** Arbeitet die Warteschlange für die angegebene Zeit ab; wird von der Physik aufgerufen. */
  void update(double seconds) {
    if (current == null) {
      current = queue.poll();
    }
    if (current == null) {
      body.setVelocity(0, 0);
      return;
    }
    current.advance(seconds);
    if (current.isFinished()) {
      current = null;
    }
  }

  /** Wird von der Physik aufgerufen, wenn der Roboter irgendwo angestoßen ist. */
  void onContact() {
    stop();
  }
}
