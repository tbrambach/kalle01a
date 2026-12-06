package de.kalle.simulation;

import de.kalle.model.RobotBody;

/** Geradeausfahrt über eine bestimmte Strecke. */
class DriveStep implements MotionStep {

  private static final double TOLERANCE = 1e-9;

  private final RobotBody robot;
  private final Body body;
  private final double speed;
  private double remainingDistance;

  DriveStep(RobotBody robot, Body body, double speed, double distance) {
    this.robot = robot;
    this.body = body;
    this.speed = speed;
    this.remainingDistance = distance;
  }

  @Override
  public void advance(double seconds) {
    double distance = Math.min(Math.abs(speed) * seconds, remainingDistance);
    double effectiveSpeed = Math.signum(speed) * distance / seconds;
    double angle = Math.toRadians(robot.getOrientationDegrees());
    body.setVelocity(effectiveSpeed * Math.cos(angle), effectiveSpeed * Math.sin(angle));
    remainingDistance -= distance;
  }

  @Override
  public boolean isFinished() {
    return remainingDistance < TOLERANCE;
  }
}
