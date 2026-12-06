package de.kalle.view.swing;

import de.kalle.model.GameField;
import de.kalle.model.GameObject;
import de.kalle.view.FieldView;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import javax.swing.JPanel;

/** Zeigt das Spielfeld als Fußballplatz von oben mit allen GameObjects. */
public class SwingFieldView extends JPanel implements FieldView {

  private static final long serialVersionUID = 1L;

  private static final int MARGIN_PIXELS = 40;
  private static final float LINE_PIXELS = 2.5f;
  private static final int STRIPE_COUNT = 12;
  private static final double GOAL_DEPTH = GameField.GOAL_DEPTH;
  private static final Color SURROUNDING = new Color(30, 80, 30);
  private static final Color LIGHT_GRASS = new Color(78, 157, 70);
  private static final Color DARK_GRASS = new Color(68, 143, 62);

  private final transient GameField field;
  private final transient GameObjectPainter painter = new GameObjectPainter();

  private transient String message;
  private double scale = 1;
  private double offsetX;
  private double offsetY;

  /** Erzeugt die Ansicht für das angegebene Spielfeld. */
  public SwingFieldView(GameField field) {
    this.field = field;
    setBackground(SURROUNDING);
  }

  @Override
  public void showMessage(String message) {
    this.message = message;
    repaint();
  }

  @Override
  public void refresh() {
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    updateTransform();
    g.translate(offsetX, offsetY);
    g.scale(scale, scale);

    drawPitch(g);
    for (GameObject object : field.getObjects()) {
      painter.paint(g, object);
    }
    g.dispose();
    drawMessage(graphics);
  }

  /** Schreibt die Meldung groß in die Mitte des Fensters. */
  private void drawMessage(Graphics graphics) {
    if (message == null) {
      return;
    }
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setFont(g.getFont().deriveFont(java.awt.Font.BOLD, getHeight() / 4f));
    int textWidth = g.getFontMetrics().stringWidth(message);
    int x = (getWidth() - textWidth) / 2;
    int y = getHeight() / 2 + g.getFontMetrics().getAscent() / 3;
    g.setColor(new Color(0, 0, 0, 160));
    g.drawString(message, x + 4, y + 4);
    g.setColor(Color.WHITE);
    g.drawString(message, x, y);
    g.dispose();
  }

  /** Berechnet, wie das Spielfeld (cm) in die Fensterfläche (Pixel) passt. */
  private void updateTransform() {
    double availableWidth = getWidth() - 2.0 * MARGIN_PIXELS;
    double availableHeight = getHeight() - 2.0 * MARGIN_PIXELS;
    scale = Math.max(0.1,
        Math.min(availableWidth / field.getWidth(), availableHeight / field.getHeight()));
    offsetX = (getWidth() - field.getWidth() * scale) / 2;
    offsetY = (getHeight() - field.getHeight() * scale) / 2;
  }

  private void drawPitch(Graphics2D g) {
    double w = field.getWidth();
    double h = field.getHeight();
    drawStripes(g, w, h);

    g.setColor(Color.WHITE);
    g.setStroke(new BasicStroke((float) (LINE_PIXELS / scale)));
    g.draw(new Rectangle2D.Double(0, 0, w, h));
    g.draw(new Line2D.Double(w / 2, 0, w / 2, h));
    double centerRadius = h * 0.135;
    g.draw(new Ellipse2D.Double(w / 2 - centerRadius, h / 2 - centerRadius,
        2 * centerRadius, 2 * centerRadius));
    fillSpot(g, w / 2, h / 2);

    drawGoalSide(g, w, h, true);
    drawGoalSide(g, w, h, false);
  }

  private void drawStripes(Graphics2D g, double w, double h) {
    double stripeWidth = w / STRIPE_COUNT;
    for (int i = 0; i < STRIPE_COUNT; i++) {
      g.setColor(i % 2 == 0 ? LIGHT_GRASS : DARK_GRASS);
      g.fill(new Rectangle2D.Double(i * stripeWidth, 0, stripeWidth + 0.5, h));
    }
  }

  /** Zeichnet Strafraum, Torraum, Elfmeterpunkt, Tor und Eckbogen einer Seite. */
  private void drawGoalSide(Graphics2D g, double w, double h, boolean left) {
    AffineTransform saved = g.getTransform();
    if (!left) {
      // Die rechte Seite ist die gespiegelte linke Seite.
      g.translate(w, 0);
      g.scale(-1, 1);
    }

    double penaltyDepth = w * 0.157;
    double penaltyWidth = h * 0.593;
    double goalAreaDepth = w * 0.052;
    double goalAreaWidth = h * 0.27;
    double penaltySpot = w * 0.105;
    double goalWidth = field.getGoalWidth();
    double arcRadius = h * 0.135;
    double cornerRadius = 4;

    g.setColor(Color.WHITE);
    g.draw(new Rectangle2D.Double(0, (h - penaltyWidth) / 2, penaltyDepth, penaltyWidth));
    g.draw(new Rectangle2D.Double(0, (h - goalAreaWidth) / 2, goalAreaDepth, goalAreaWidth));
    fillSpot(g, penaltySpot, h / 2);

    double halfAngle = Math.toDegrees(Math.acos((penaltyDepth - penaltySpot) / arcRadius));
    g.draw(new Arc2D.Double(penaltySpot - arcRadius, h / 2 - arcRadius, 2 * arcRadius,
        2 * arcRadius, -halfAngle, 2 * halfAngle, Arc2D.OPEN));

    g.draw(new Arc2D.Double(-cornerRadius, -cornerRadius, 2 * cornerRadius, 2 * cornerRadius,
        0, -90, Arc2D.OPEN));
    g.draw(new Arc2D.Double(-cornerRadius, h - cornerRadius, 2 * cornerRadius,
        2 * cornerRadius, 0, 90, Arc2D.OPEN));

    Rectangle2D goal = new Rectangle2D.Double(-GOAL_DEPTH, (h - goalWidth) / 2, GOAL_DEPTH,
        goalWidth);
    g.setColor(new Color(255, 255, 255, 70));
    g.fill(goal);
    g.setColor(Color.WHITE);
    g.draw(goal);

    g.setTransform(saved);
  }

  private void fillSpot(Graphics2D g, double x, double y) {
    double radius = 1;
    g.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
  }
}
