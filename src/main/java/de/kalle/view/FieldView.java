package de.kalle.view;

/** Die Ansicht des Spielfelds. Wie sie gezeichnet wird, entscheidet die Implementierung. */
public interface FieldView {

  /** Zeichnet das Spielfeld neu. */
  void refresh();

  /** Blendet eine große Meldung über dem Spielfeld ein. */
  void showMessage(String message);
}
