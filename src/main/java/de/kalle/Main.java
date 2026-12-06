package de.kalle;

import de.kalle.controller.SimulationController;
import de.kalle.model.FieldSetup;
import de.kalle.model.GameField;
import de.kalle.robotlink.ProgrammStopp.ProgrammAngehalten;
import de.kalle.robotlink.Robotersteuerung;
import de.kalle.robotlink.ScanErgebnis;
import de.kalle.simulation.PhysicsEngine;
import de.kalle.view.swing.MainWindow;
import de.kalle.view.swing.SwingFieldView;
import javax.swing.SwingUtilities;

/** Startpunkt des Programms. Der Ablauf des Roboters steht in {@link #programm(Robotersteuerung)}. */
public final class Main {

  private Main() {}

  /** Startet die Simulation und danach das Roboterprogramm. */
  public static void main(String[] args) throws Exception {
    GameField[] spielfeld = new GameField[1];
    SwingUtilities.invokeAndWait(() -> spielfeld[0] = startSimulation());
    try {
      programm(spielfeld[0].getRobots().get(0).getSteuerung());
    } catch (ProgrammAngehalten e) {
      // Die Simulation ist beendet (Tor gefallen); das Programm endet hier.
    }
  }

  /** Hier baut ihr den Ablauf für den Roboter. */
  private static void programm(Robotersteuerung steuerung) {
    Roboter roboter = new Roboter(steuerung);

    // Beispiel (sobald ihr die Methoden in der Klasse Roboter geschrieben habt):
    // roboter.drehe(90);
    // roboter.fahre(10);
    // ScanErgebnis scan = roboter.scan();
  }

  private static GameField startSimulation() {
    GameField field = FieldSetup.createInitialField(new PhysicsEngine());

    SwingFieldView fieldView = new SwingFieldView(field);
    new MainWindow(fieldView).setVisible(true);
    new SimulationController(field, fieldView).start();
    return field;
  }
}
