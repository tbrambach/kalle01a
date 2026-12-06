package de.kalle.simulation;

import de.kalle.model.Ball;
import de.kalle.model.GameField;
import de.kalle.model.RobotBody;
import de.kalle.robotlink.ScanErgebnis;
import java.util.function.Consumer;

/**
 * Scan: eine volle Drehung im Uhrzeigersinn. Am Ende liefert der Scan die exakten Positionen von
 * Roboter und Ball (später kann man hier Messungenauigkeit einbauen).
 */
class ScanStep implements MotionStep {

  private static final double FULL_TURN = 360;
  private static final double TOLERANCE = 1e-9;

  private final RobotBody robot;
  private final Body body;
  private final GameField field;
  private final double degreesPerSecond;
  private final Consumer<ScanErgebnis> onFinished;

  private boolean started;
  private boolean reported;
  private double startHeading;
  private double rotatedDegrees;

  ScanStep(RobotBody robot, Body body, GameField field, double degreesPerSecond,
      Consumer<ScanErgebnis> onFinished) {
    this.robot = robot;
    this.body = body;
    this.field = field;
    this.degreesPerSecond = degreesPerSecond;
    this.onFinished = onFinished;
  }

  @Override
  public void advance(double seconds) {
    if (!started) {
      startHeading = robot.getOrientationDegrees();
      started = true;
    }
    body.setVelocity(0, 0);
    rotatedDegrees += Math.min(degreesPerSecond * seconds, FULL_TURN - rotatedDegrees);
    robot.setOrientationDegrees(startHeading + rotatedDegrees);

    if (isFinished() && !reported) {
      reported = true;
      Ball ball = field.getBall();
      onFinished.accept(new ScanErgebnis(robot.getX(), robot.getY(), robot.getOrientationDegrees(),
          ball != null,
          ball == null ? 0 : ball.getX(), ball == null ? 0 : ball.getY()));
    }
  }

  @Override
  public boolean isFinished() {
    return rotatedDegrees >= FULL_TURN - TOLERANCE;
  }
}
