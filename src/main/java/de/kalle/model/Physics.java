package de.kalle.model;

/**
 * Die Schnittstelle des Spielfelds zu seiner Physik-Ebene.
 *
 * <p>Das Spielfeld sagt der Physik, welche Objekte da sind und wie viel Zeit vergeht. Wie die
 * Physik rechnet, steht im Paket simulation.
 */
public interface Physics {

  /** Verbindet die Physik mit ihrem Spielfeld; wird vom Spielfeld beim Erzeugen aufgerufen. */
  void attach(GameField field);

  /** Ein Objekt wurde auf das Spielfeld gelegt. */
  void objectAdded(GameObject object);

  /** Ein Objekt wurde vom Spielfeld genommen. */
  void objectRemoved(GameObject object);

  /** Lässt die angegebene Zeit vergehen. */
  void step(double seconds);
}
