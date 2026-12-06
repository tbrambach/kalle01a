package de.kalle.robotlink;

/** Hält das Roboterprogramm an, zum Beispiel wenn die Simulation beendet ist. */
public final class ProgrammStopp {

  private static volatile boolean angehalten;

  private ProgrammStopp() {}

  /** Ab jetzt brechen alle Roboterbefehle mit einer {@link ProgrammAngehalten} ab. */
  public static void anhalten() {
    angehalten = true;
  }

  /** Wirft {@link ProgrammAngehalten}, wenn das Programm angehalten wurde. */
  static void pruefe() {
    if (angehalten) {
      throw new ProgrammAngehalten();
    }
  }

  /** Meldet, dass das Roboterprogramm angehalten wurde. */
  public static class ProgrammAngehalten extends RuntimeException {
    private static final long serialVersionUID = 1L;

    ProgrammAngehalten() {
      super("Das Programm wurde angehalten.");
    }
  }
}
