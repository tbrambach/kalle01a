package de.kalle.view.swing;

import de.kalle.model.Ball;
import de.kalle.model.GameObject;
import de.kalle.model.RobotBody;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Zeichnet GameObjects in Spielfeld-Koordinaten (cm).
 *
 * <p>Für eine neue Art von GameObject genügt ein weiterer Zweig in {@link #paint}. Ohne eigenen
 * Zweig wird das Objekt als grauer Kreis gezeichnet.
 */
class GameObjectPainter {

  // Alle simulierten Objekte sind blau.
  private static final Color ROBOT_BODY = new Color(20, 60, 150);
  private static final Color ROBOT_WHEEL = new Color(10, 25, 60);
  private static final Color BALL_COLOR = new Color(190, 215, 255);
  private static final Color OUTLINE = new Color(10, 25, 70);

  /** Zeichnet das Objekt. */
  void paint(Graphics2D g, GameObject object) {
    if (object instanceof RobotBody) {
      paintRobot(g, object);
    } else if (object instanceof Ball) {
      paintBall(g, object);
    } else {
      paintDefault(g, object);
    }
  }

  private void paintRobot(Graphics2D g, GameObject robot) {
    double r = robot.getRadius();
    AffineTransform saved = g.getTransform();
    g.translate(robot.getX(), robot.getY());
    g.rotate(Math.toRadians(robot.getOrientationDegrees()));

    g.setColor(ROBOT_WHEEL);
    g.fill(new Rectangle2D.Double(-r * 0.5, -r * 1.1, r, r * 0.35));
    g.fill(new Rectangle2D.Double(-r * 0.5, r * 0.75, r, r * 0.35));

    g.setColor(ROBOT_BODY);
    g.fill(new Ellipse2D.Double(-r, -r, 2 * r, 2 * r));
    g.setColor(OUTLINE);
    g.setStroke(new BasicStroke(0.5f));
    g.draw(new Ellipse2D.Double(-r, -r, 2 * r, 2 * r));

    // Weißes Dreieck zeigt nach vorn.
    Path2D arrow = new Path2D.Double();
    arrow.moveTo(r * 0.7, 0);
    arrow.lineTo(-r * 0.3, -r * 0.45);
    arrow.lineTo(-r * 0.3, r * 0.45);
    arrow.closePath();
    g.setColor(Color.WHITE);
    g.fill(arrow);

    g.setTransform(saved);
  }

  private void paintBall(Graphics2D g, GameObject ball) {
    double r = ball.getRadius();
    Ellipse2D shape = new Ellipse2D.Double(ball.getX() - r, ball.getY() - r, 2 * r, 2 * r);
    g.setColor(BALL_COLOR);
    g.fill(shape);
    double spot = r * 0.45;
    g.setColor(OUTLINE);
    g.fill(new Ellipse2D.Double(ball.getX() - spot, ball.getY() - spot, 2 * spot, 2 * spot));
    g.setStroke(new BasicStroke(0.5f));
    g.draw(shape);
  }

  private void paintDefault(Graphics2D g, GameObject object) {
    double r = object.getRadius();
    Ellipse2D shape = new Ellipse2D.Double(object.getX() - r, object.getY() - r, 2 * r, 2 * r);
    g.setColor(Color.GRAY);
    g.fill(shape);
    g.setColor(OUTLINE);
    g.setStroke(new BasicStroke(0.5f));
    g.draw(shape);
  }
}
