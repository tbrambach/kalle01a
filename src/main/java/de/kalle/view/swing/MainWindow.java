package de.kalle.view.swing;

import java.awt.BorderLayout;
import javax.swing.JFrame;

/** Das Hauptfenster: zeigt nur das Spielfeld. */
public class MainWindow extends JFrame {

  private static final long serialVersionUID = 1L;

  private static final int WIDTH = 1000;
  private static final int HEIGHT = 600;

  /** Baut das Fenster um die Spielfeld-Ansicht. */
  public MainWindow(SwingFieldView fieldView) {
    super("KALL-E");
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(fieldView, BorderLayout.CENTER);
    setSize(WIDTH, HEIGHT);
    setLocationRelativeTo(null);
  }
}
