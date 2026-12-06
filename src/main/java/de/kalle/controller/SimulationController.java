package de.kalle.controller;

import de.kalle.model.GameField;
import de.kalle.robotlink.ProgrammStopp;
import de.kalle.view.FieldView;
import javax.swing.Timer;

/** Lässt die Zeit in der Simulation ablaufen und zeichnet das Spielfeld danach neu. */
public class SimulationController {

  private static final int TICK_MILLIS = 20;

  private final GameField field;
  private final FieldView fieldView;
  private final Timer timer;

  /** Erzeugt den Controller für ein Spielfeld und dessen Ansicht. */
  public SimulationController(GameField field, FieldView fieldView) {
    this.field = field;
    this.fieldView = fieldView;
    this.timer = new Timer(TICK_MILLIS, event -> tick());
  }

  public void start() {
    timer.start();
  }

  private void tick() {
    field.update(TICK_MILLIS / 1000.0);
    fieldView.refresh();
    if (field.isGoalScored()) {
      timer.stop();
      ProgrammStopp.anhalten();
      fieldView.showMessage("TOR!");
    }
  }
}
