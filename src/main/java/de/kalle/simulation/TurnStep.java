package de.kalle.simulation;

import de.kalle.model.RobotBody;

/** Drehen auf der Stelle. */
class TurnStep implements MotionStep {

  private static final double TOLERANCE = 1e-9;

  private final RobotBody robot;
  private final Body body;
  private final double sign;
  private final double degreesPerSecond;
  private double remainingDegrees;

  TurnStep(RobotBody robot, Body body, double sign, double degrees, double degreesPerSecond) {
    this.robot = robot;
    this.body = body;
    this.sign = sign;
    this.remainingDegrees = degrees;
    this.degreesPerSecond = degreesPerSecond;
  }

  @Override
  public void advance(double seconds) {
    double degrees = Math.min(degreesPerSecond * seconds, remainingDegrees);
    robot.setOrientationDegrees(robot.getOrientationDegrees() + sign * degrees);
    remainingDegrees -= degrees;
    body.setVelocity(0, 0);
  }

  @Override
  public boolean isFinished() {
    return remainingDegrees < TOLERANCE;
  }
}
