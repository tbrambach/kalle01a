package de.kalle.simulation;

/** Der Bewegungszustand eines GameObjects in der Simulation: seine Geschwindigkeit in cm/s. */
class Body {

  private double velocityX;
  private double velocityY;

  double getVelocityX() {
    return velocityX;
  }

  double getVelocityY() {
    return velocityY;
  }

  void setVelocity(double velocityX, double velocityY) {
    this.velocityX = velocityX;
    this.velocityY = velocityY;
  }
}
